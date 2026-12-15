package com.md3eval.localfiles

import java.util.Locale
import kotlin.math.roundToInt

const val ROOT_PATH = "/Internal storage"
const val DOCUMENTS_PATH = "$ROOT_PATH/Documents"
const val DOWNLOADS_PATH = "$ROOT_PATH/Downloads"
const val PICTURES_PATH = "$ROOT_PATH/Pictures"
const val STORAGE_SUMMARY = "42.6 GB used of 128 GB"
const val STORAGE_USED_FRACTION = 42.6f / 128f

enum class SortOrder(val label: String) {
    NAME("Name"),
    DATE_MODIFIED("Date modified"),
    SIZE("Size"),
}

enum class FileKind(val typeLabel: String) {
    PDF("PDF document"),
    SPREADSHEET("Spreadsheet"),
    TEXT("Text file"),
    IMAGE("Image"),
    ARCHIVE("Archive"),
    OTHER("File"),
}

data class FileItem(
    val id: String,
    val name: String,
    val isFolder: Boolean,
    val sizeBytes: Long = 0L,
    val modifiedDay: Int,
    val modifiedLabel: String,
    val itemCount: Int = 0,
    val kind: FileKind = FileKind.OTHER,
) {
    val metadataLine: String
        get() = if (isFolder) {
            val countLabel = if (itemCount == 1) "1 item" else "$itemCount items"
            "$countLabel · Modified $modifiedLabel"
        } else {
            "${formatSize(sizeBytes)} · Modified $modifiedLabel"
        }
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> "${(bytes / 1024.0).roundToInt()} KB"
    else -> "$bytes B"
}

data class Breadcrumb(val label: String, val path: String)

data class LocationShortcut(val label: String, val path: String)

val NAV_LOCATIONS = listOf(
    LocationShortcut("Documents", DOCUMENTS_PATH),
    LocationShortcut("Downloads", DOWNLOADS_PATH),
    LocationShortcut("Pictures", PICTURES_PATH),
)

val RAIL_LOCATIONS = listOf(
    LocationShortcut("Storage", ROOT_PATH),
    LocationShortcut("Documents", DOCUMENTS_PATH),
    LocationShortcut("Downloads", DOWNLOADS_PATH),
    LocationShortcut("Pictures", PICTURES_PATH),
)

fun childPath(parent: String, name: String): String =
    if (parent == "/") "/$name" else "$parent/$name"

fun parentPath(path: String): String? {
    if (path == ROOT_PATH) return null
    val index = path.lastIndexOf('/')
    return if (index <= 0) null else path.substring(0, index)
}

fun folderTitle(path: String): String =
    path.substringAfterLast('/').ifEmpty { "Internal storage" }

fun breadcrumbFor(path: String): List<Breadcrumb> {
    val parts = path.split('/').filter { it.isNotEmpty() }
    if (parts.isEmpty()) return emptyList()
    val result = mutableListOf<Breadcrumb>()
    var current = ""
    for (part in parts) {
        current = if (current.isEmpty()) "/$part" else "$current/$part"
        result += Breadcrumb(part, current)
    }
    return result
}

fun isLocationSelected(currentPath: String, locationPath: String): Boolean =
    if (locationPath == ROOT_PATH) {
        currentPath == ROOT_PATH
    } else {
        currentPath == locationPath || currentPath.startsWith("$locationPath/")
    }

sealed interface CreateFolderResult {
    data class Created(val item: FileItem) : CreateFolderResult
    data class Invalid(val message: String) : CreateFolderResult
}

data class DeletedBatch(
    val folderPath: String,
    val entries: List<IndexedValue<FileItem>>,
    val removedSubtrees: Map<String, List<FileItem>>,
)

private const val TODAY_DAY = 9_999_999

class FileRepository {

    private val folders: MutableMap<String, MutableList<FileItem>> = createInitialFolders()
    private var newFolderCounter = 0

    fun itemsAt(path: String, order: SortOrder): List<FileItem> =
        sortItems(folders[path].orEmpty(), order)

    fun rawItemsAt(path: String): List<FileItem> = folders[path].orEmpty().toList()

    fun delete(path: String, ids: Set<String>): DeletedBatch {
        val list = folders.getOrPut(path) { mutableListOf() }
        val removed = list.mapIndexedNotNull { index, item ->
            if (item.id in ids) IndexedValue(index, item) else null
        }
        val removedSubtrees = linkedMapOf<String, List<FileItem>>()
        for ((_, item) in removed) {
            if (item.isFolder) {
                val folderPath = childPath(path, item.name)
                val keys = folders.keys.filter { it == folderPath || it.startsWith("$folderPath/") }
                for (key in keys) {
                    folders[key]?.let { removedSubtrees[key] = it.toList() }
                    folders.remove(key)
                }
            }
        }
        val removedIds = removed.map { it.value.id }.toSet()
        list.removeAll { it.id in removedIds }
        return DeletedBatch(path, removed, removedSubtrees)
    }

    fun undo(batch: DeletedBatch) {
        val list = folders.getOrPut(batch.folderPath) { mutableListOf() }
        for ((index, item) in batch.entries.sortedBy { it.index }) {
            if (list.none { it.id == item.id }) {
                list.add(index.coerceIn(0, list.size), item)
            }
        }
        for ((key, value) in batch.removedSubtrees) {
            if (!folders.containsKey(key)) {
                folders[key] = value.toMutableList()
            }
        }
    }

    fun createFolder(path: String, rawName: String): CreateFolderResult {
        val name = rawName.trim()
        if (name.isEmpty()) return CreateFolderResult.Invalid("Folder name can't be empty")
        if (name.contains('/')) {
            return CreateFolderResult.Invalid("Folder name can't contain \"/\"")
        }
        val existing = folders[path].orEmpty()
        if (existing.any { it.name.equals(name, ignoreCase = true) }) {
            return CreateFolderResult.Invalid("An item named \"$name\" already exists here")
        }
        val item = FileItem(
            id = "created-folder-${newFolderCounter++}",
            name = name,
            isFolder = true,
            modifiedDay = TODAY_DAY,
            modifiedLabel = "Today",
            itemCount = 0,
        )
        folders.getOrPut(path) { mutableListOf() }.add(item)
        folders[childPath(path, name)] = mutableListOf()
        return CreateFolderResult.Created(item)
    }
}

fun sortItems(items: List<FileItem>, order: SortOrder): List<FileItem> {
    val folders = items.filter { it.isFolder }
    val files = items.filterNot { it.isFolder }
    val byName = compareBy<FileItem> { it.name.lowercase(Locale.US) }
    val byDate = compareByDescending<FileItem> { it.modifiedDay }.then(byName)
    val bySize = compareByDescending<FileItem> { it.sizeBytes }.then(byName)

    val sortedFolders = when (order) {
        SortOrder.NAME, SortOrder.SIZE -> folders.sortedWith(byName)
        SortOrder.DATE_MODIFIED -> folders.sortedWith(byDate)
    }
    val sortedFiles = when (order) {
        SortOrder.NAME -> files.sortedWith(byName)
        SortOrder.DATE_MODIFIED -> files.sortedWith(byDate)
        SortOrder.SIZE -> files.sortedWith(bySize)
    }
    return sortedFolders + sortedFiles
}

private fun kb(value: Int): Long = value * 1024L

private fun mb(value: Double): Long = (value * 1024.0 * 1024.0).toLong()

private fun folder(id: String, name: String, count: Int, day: Int, modified: String): FileItem =
    FileItem(
        id = id,
        name = name,
        isFolder = true,
        modifiedDay = day,
        modifiedLabel = modified,
        itemCount = count,
    )

private fun file(
    id: String,
    name: String,
    kind: FileKind,
    sizeBytes: Long,
    day: Int,
    modified: String,
): FileItem = FileItem(
    id = id,
    name = name,
    isFolder = false,
    sizeBytes = sizeBytes,
    modifiedDay = day,
    modifiedLabel = modified,
    kind = kind,
)

private fun createInitialFolders(): MutableMap<String, MutableList<FileItem>> {
    val map = linkedMapOf<String, MutableList<FileItem>>()

    map[ROOT_PATH] = mutableListOf(
        folder("root-documents", "Documents", 7, 20261215, "Dec 15"),
        folder("root-downloads", "Downloads", 3, 20261212, "Dec 12"),
        folder("root-pictures", "Pictures", 4, 20261214, "Dec 14"),
    )

    map[DOCUMENTS_PATH] = mutableListOf(
        folder("doc-projects", "Projects", 12, 20261212, "Dec 12"),
        folder("doc-receipts", "Receipts", 8, 20261210, "Dec 10"),
        folder("doc-travel", "Travel", 24, 20261128, "Nov 28"),
        file("doc-budget", "budget-2026.xlsx", FileKind.SPREADSHEET, kb(124), 20261214, "Dec 14"),
        file("doc-rental", "rental-agreement.pdf", FileKind.PDF, mb(2.4), 20261208, "Dec 08"),
        file("doc-notes", "notes.txt", FileKind.TEXT, kb(18), 20261215, "Dec 15"),
        file("doc-spec", "design-spec.pdf", FileKind.PDF, mb(5.1), 20261211, "Dec 11"),
    )

    map["$DOCUMENTS_PATH/Projects"] = mutableListOf(
        file("proj-roadmap", "project-roadmap.pdf", FileKind.PDF, mb(1.2), 20261212, "Dec 12"),
        file("proj-budget", "budget-draft.xlsx", FileKind.SPREADSHEET, kb(96), 20261206, "Dec 06"),
        file("proj-notes", "meeting-notes.txt", FileKind.TEXT, kb(12), 20261211, "Dec 11"),
        file("proj-assets", "brand-assets.zip", FileKind.ARCHIVE, mb(18.6), 20261204, "Dec 04"),
        file("proj-launch", "launch-plan.pdf", FileKind.PDF, kb(860), 20261209, "Dec 09"),
        file("proj-metrics", "metrics.xlsx", FileKind.SPREADSHEET, kb(240), 20261207, "Dec 07"),
        file("proj-feedback", "feedback.txt", FileKind.TEXT, kb(8), 20261210, "Dec 10"),
        file("proj-brief", "client-brief.pdf", FileKind.PDF, mb(3.4), 20261129, "Nov 29"),
        file("proj-timeline", "timeline.xlsx", FileKind.SPREADSHEET, kb(72), 20261202, "Dec 02"),
        file("proj-changelog", "changelog.txt", FileKind.TEXT, kb(5), 20261213, "Dec 13"),
        file("proj-wireframe", "site-wireframe.png", FileKind.IMAGE, mb(2.1), 20261208, "Dec 08"),
        file("proj-logo", "logo-variants.png", FileKind.IMAGE, kb(640), 20261203, "Dec 03"),
    )

    map["$DOCUMENTS_PATH/Receipts"] = mutableListOf(
        file("rec-01", "receipt-dec-01.pdf", FileKind.PDF, kb(64), 20261201, "Dec 01"),
        file("rec-04", "receipt-dec-04.pdf", FileKind.PDF, kb(52), 20261204, "Dec 04"),
        file("rec-07", "receipt-dec-07.pdf", FileKind.PDF, kb(78), 20261207, "Dec 07"),
        file("rec-10", "receipt-dec-10.pdf", FileKind.PDF, kb(44), 20261210, "Dec 10"),
        file("rec-12", "receipt-dec-12.pdf", FileKind.PDF, kb(70), 20261212, "Dec 12"),
        file("rec-summary", "summary-2026.xlsx", FileKind.SPREADSHEET, kb(128), 20261213, "Dec 13"),
        file("rec-warranty", "warranty.txt", FileKind.TEXT, kb(6), 20261120, "Nov 20"),
        file("rec-prev", "receipt-nov-28.pdf", FileKind.PDF, kb(58), 20261128, "Nov 28"),
    )

    map["$DOCUMENTS_PATH/Travel"] = mutableListOf(
        file("trav-flight", "flight-booking.pdf", FileKind.PDF, kb(320), 20261118, "Nov 18"),
        file("trav-hotel", "hotel-confirmation.pdf", FileKind.PDF, kb(210), 20261118, "Nov 18"),
        file("trav-packing", "packing-list.txt", FileKind.TEXT, kb(4), 20261124, "Nov 24"),
        file("trav-itinerary", "itinerary.pdf", FileKind.PDF, mb(1.1), 20261126, "Nov 26"),
        file("trav-insurance", "travel-insurance.pdf", FileKind.PDF, kb(480), 20261105, "Nov 05"),
    ).apply {
        for (i in 1..10) {
            val number = i.toString().padStart(2, '0')
            add(
                file(
                    id = "trav-kyoto-$number",
                    name = "kyoto-$number.jpg",
                    kind = FileKind.IMAGE,
                    sizeBytes = mb(2.0 + (i % 5) * 0.3),
                    day = 20261110 + i,
                    modified = "Nov ${10 + i}",
                )
            )
        }
        for (i in 1..9) {
            val number = i.toString().padStart(2, '0')
            add(
                file(
                    id = "trav-reykjavik-$number",
                    name = "reykjavik-$number.jpg",
                    kind = FileKind.IMAGE,
                    sizeBytes = mb(2.4 + (i % 4) * 0.4),
                    day = 20261112 + i,
                    modified = "Nov ${12 + i}",
                )
            )
        }
    }

    map[DOWNLOADS_PATH] = mutableListOf(
        file("dl-invoice", "invoice-2214.pdf", FileKind.PDF, kb(88), 20261209, "Dec 09"),
        file("dl-itinerary", "trip-itinerary.pdf", FileKind.PDF, kb(640), 20261202, "Dec 02"),
        file("dl-wallpaper", "wallpaper-pack.zip", FileKind.ARCHIVE, mb(14.2), 20261205, "Dec 05"),
    )

    map[PICTURES_PATH] = mutableListOf(
        file("pic-profile", "profile-photo.jpg", FileKind.IMAGE, mb(1.8), 20261130, "Nov 30"),
        file("pic-whiteboard", "whiteboard.png", FileKind.IMAGE, kb(412), 20261207, "Dec 07"),
        file("pic-holiday-1", "holiday-01.jpg", FileKind.IMAGE, mb(3.2), 20261126, "Nov 26"),
        file("pic-holiday-2", "holiday-02.jpg", FileKind.IMAGE, mb(2.9), 20261126, "Nov 26"),
    )

    return map
}
