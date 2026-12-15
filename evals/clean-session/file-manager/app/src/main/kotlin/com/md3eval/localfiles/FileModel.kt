package com.md3eval.localfiles

import java.io.Serializable
import java.util.Locale
import kotlin.math.roundToInt

enum class EntryKind { FOLDER, FILE }

enum class SortOption(val label: String) {
    NAME("Name"),
    DATE_MODIFIED("Date modified"),
    SIZE("Size"),
}

data class FileEntry(
    val id: String,
    val name: String,
    val kind: EntryKind,
    val sizeBytes: Long? = null,
    val itemCount: Int? = null,
    val modifiedLabel: String,
    val modifiedSortKey: Int,
    val childFolderId: String? = null,
) : Serializable

data class FolderMeta(
    val name: String,
    val parentId: String?,
) : Serializable

enum class FolderNameError { EMPTY, DUPLICATE }

data class RemovedEntry(
    val index: Int,
    val entry: FileEntry,
)

data class PendingDelete(
    val batchId: Int,
    val folderId: String,
    val removed: List<RemovedEntry>,
)

/**
 * Folder first, then the selected criterion. Ties fall back to a case-insensitive name sort so
 * every sort is deterministic.
 */
fun sortEntries(entries: List<FileEntry>, sort: SortOption): List<FileEntry> {
    val folderFirst = compareBy<FileEntry> { if (it.kind == EntryKind.FOLDER) 0 else 1 }
    val byName = compareBy<FileEntry>({ it.name.lowercase(Locale.ROOT) }, { it.name })
    val comparator = when (sort) {
        SortOption.NAME -> folderFirst.then(byName)
        SortOption.DATE_MODIFIED -> folderFirst
            .thenByDescending { it.modifiedSortKey }
            .then(byName)
        SortOption.SIZE -> folderFirst
            .thenByDescending { it.sizeBytes ?: -1L }
            .then(byName)
    }
    return entries.sortedWith(comparator)
}

fun validateFolderName(rawName: String, existingNames: Collection<String>): FolderNameError? {
    val trimmed = rawName.trim()
    if (trimmed.isEmpty()) return FolderNameError.EMPTY
    if (existingNames.any { it.trim().equals(trimmed, ignoreCase = true) }) {
        return FolderNameError.DUPLICATE
    }
    return null
}

fun removeEntries(entries: List<FileEntry>, ids: Set<String>): Pair<List<FileEntry>, List<RemovedEntry>> {
    val remaining = ArrayList<FileEntry>(entries.size)
    val removed = ArrayList<RemovedEntry>()
    entries.forEachIndexed { index, entry ->
        if (entry.id in ids) removed += RemovedEntry(index, entry) else remaining += entry
    }
    return remaining to removed
}

fun restoreEntries(entries: List<FileEntry>, removed: List<RemovedEntry>): List<FileEntry> {
    val restored = entries.toMutableList()
    removed.sortedBy { it.index }.forEach { item ->
        restored.add(item.index.coerceAtMost(restored.size), item.entry)
    }
    return restored
}

fun buildFolderEntry(id: String, name: String): FileEntry = FileEntry(
    id = id,
    name = name,
    kind = EntryKind.FOLDER,
    itemCount = 0,
    modifiedLabel = "Dec 15",
    modifiedSortKey = 20261215,
    childFolderId = id,
)

fun formatSize(bytes: Long?): String {
    if (bytes == null) return ""
    val kb = 1024L
    val mb = kb * 1024L
    return when {
        bytes < kb -> "$bytes B"
        bytes < mb -> "${(bytes.toDouble() / kb).roundToInt()} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes.toDouble() / mb)
    }
}

fun entryMetadata(entry: FileEntry, liveItemCount: Int? = null): String = when (entry.kind) {
    EntryKind.FOLDER -> {
        val count = liveItemCount ?: entry.itemCount ?: 0
        val unit = if (count == 1) "item" else "items"
        "$count $unit · Modified ${entry.modifiedLabel}"
    }
    EntryKind.FILE -> "${formatSize(entry.sizeBytes)} · ${entry.modifiedLabel}"
}

fun pathIds(folderId: String, meta: Map<String, FolderMeta>): List<String> {
    val chain = ArrayList<String>()
    var cursor: String? = folderId
    while (cursor != null && meta.containsKey(cursor)) {
        chain += cursor
        cursor = meta[cursor]?.parentId
    }
    return chain.reversed()
}

fun isInSubtree(folderId: String, ancestorId: String, meta: Map<String, FolderMeta>): Boolean =
    pathIds(folderId, meta).contains(ancestorId)
