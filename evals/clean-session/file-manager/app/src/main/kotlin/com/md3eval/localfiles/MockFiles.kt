package com.md3eval.localfiles

import java.util.Locale

/**
 * Fixed, offline fixture. Documents mirrors the brief verbatim; Projects/Receipts/Travel carry
 * deterministic mock children so every folder can actually be opened.
 */
object MockFiles {
    const val ROOT_ID = "root"
    const val DOCUMENTS_ID = "documents"
    const val DOWNLOADS_ID = "downloads"
    const val PICTURES_ID = "pictures"
    const val PROJECTS_ID = "projects"
    const val RECEIPTS_ID = "receipts"
    const val TRAVEL_ID = "travel"
    const val PROJECT_DESIGN_ID = "project-design"
    const val PROJECT_ARCHIVE_ID = "project-archive"

    const val STORAGE_USED_GB = 42.6f
    const val STORAGE_TOTAL_GB = 128f
    const val STORAGE_SUMMARY = "42.6 GB used of 128 GB"

    private const val KB = 1024L
    private const val MB = 1024L * 1024L

    val rootDestinations: List<String> = listOf(DOCUMENTS_ID, DOWNLOADS_ID, PICTURES_ID)

    val meta: Map<String, FolderMeta> = mapOf(
        ROOT_ID to FolderMeta("Internal storage", null),
        DOCUMENTS_ID to FolderMeta("Documents", ROOT_ID),
        DOWNLOADS_ID to FolderMeta("Downloads", ROOT_ID),
        PICTURES_ID to FolderMeta("Pictures", ROOT_ID),
        PROJECTS_ID to FolderMeta("Projects", DOCUMENTS_ID),
        RECEIPTS_ID to FolderMeta("Receipts", DOCUMENTS_ID),
        TRAVEL_ID to FolderMeta("Travel", DOCUMENTS_ID),
        PROJECT_DESIGN_ID to FolderMeta("Design", PROJECTS_ID),
        PROJECT_ARCHIVE_ID to FolderMeta("Archive", PROJECTS_ID),
    )

    val contents: Map<String, List<FileEntry>> = mapOf(
        ROOT_ID to listOf(
            folder(DOCUMENTS_ID, "Documents", 7, "Dec 15", 20261215),
            folder(DOWNLOADS_ID, "Downloads", 0, "Dec 13", 20261213),
            folder(PICTURES_ID, "Pictures", 0, "Dec 12", 20261212),
        ),
        DOCUMENTS_ID to listOf(
            folder(PROJECTS_ID, "Projects", 12, "Dec 12", 20261212),
            folder(RECEIPTS_ID, "Receipts", 8, "Dec 10", 20261210),
            folder(TRAVEL_ID, "Travel", 24, "Nov 28", 20261128),
            file("budget-2026.xlsx", 124 * KB, "Dec 14", 20261214),
            file("rental-agreement.pdf", (2.4 * MB).toLong(), "Dec 08", 20261208),
            file("notes.txt", 18 * KB, "Dec 15", 20261215),
            file("design-spec.pdf", (5.1 * MB).toLong(), "Dec 11", 20261211),
        ),
        DOWNLOADS_ID to emptyList(),
        PICTURES_ID to emptyList(),
        PROJECTS_ID to listOf(
            folder(PROJECT_DESIGN_ID, "Design", 0, "Dec 09", 20261209),
            folder(PROJECT_ARCHIVE_ID, "Archive", 0, "Nov 20", 20261120),
            file("roadmap.md", 6 * KB, "Dec 12", 20261212),
            file("budget-draft.xlsx", 88 * KB, "Dec 08", 20261208),
            file("client-brief.pdf", (1.2 * MB).toLong(), "Dec 03", 20261203),
            file("wireframes.pdf", (3.4 * MB).toLong(), "Dec 11", 20261211),
            file("launch-checklist.txt", 4 * KB, "Dec 10", 20261210),
            file("assets.zip", (18.5 * MB).toLong(), "Nov 30", 20261130),
            file("meeting-notes.txt", 9 * KB, "Dec 07", 20261207),
            file("contract.pdf", 740 * KB, "Dec 01", 20261201),
            file("screenshots.png", (2.1 * MB).toLong(), "Dec 05", 20261205),
            file("app-icon.png", 46 * KB, "Dec 04", 20261204),
        ),
        PROJECT_DESIGN_ID to emptyList(),
        PROJECT_ARCHIVE_ID to emptyList(),
        RECEIPTS_ID to receipts(),
        TRAVEL_ID to travel(),
    )

    private fun folder(id: String, name: String, count: Int, date: String, sortKey: Int) = FileEntry(
        id = "folder-$id",
        name = name,
        kind = EntryKind.FOLDER,
        itemCount = count,
        modifiedLabel = date,
        modifiedSortKey = sortKey,
        childFolderId = id,
    )

    private fun file(name: String, size: Long, date: String, sortKey: Int) = FileEntry(
        id = "file-$name",
        name = name,
        kind = EntryKind.FILE,
        sizeBytes = size,
        modifiedLabel = date,
        modifiedSortKey = sortKey,
    )

    private fun receipts(): List<FileEntry> {
        val monthDays = listOf(
            "Jan" to "Dec 10",
            "Feb" to "Dec 09",
            "Mar" to "Dec 08",
            "Apr" to "Dec 07",
            "May" to "Dec 05",
            "Jun" to "Dec 03",
            "Jul" to "Nov 30",
            "Aug" to "Nov 28",
        )
        val sizes = listOf(120, 98, 156, 72, 204, 88, 64, 110)
        val sortKeys = listOf(20261210, 20261209, 20261208, 20261207, 20261205, 20261203, 20261130, 20261128)
        return monthDays.indices.map { index ->
            val (month, date) = monthDays[index]
            file("receipt-2026-${month.lowercase(Locale.ROOT)}.pdf", sizes[index] * KB, date, sortKeys[index])
        }
    }

    private fun travel(): List<FileEntry> = buildList {
        val named = listOf(
            Triple("flights-jan.pdf", 210 * KB, "Nov 28"),
            Triple("flights-mar.pdf", 196 * KB, "Nov 26"),
            Triple("hotel-confirmation.pdf", 340 * KB, "Nov 25"),
            Triple("itinerary.docx", 64 * KB, "Nov 24"),
            Triple("travel-insurance.pdf", 890 * KB, "Nov 22"),
            Triple("visa-scan.pdf", (1.4 * MB).toLong(), "Nov 21"),
            Triple("packing-list.txt", 8 * KB, "Nov 20"),
            Triple("trip-budget.xlsx", 92 * KB, "Nov 18"),
        )
        named.forEachIndexed { index, (name, size, date) ->
            add(file(name, size, date, 20261128 - index))
        }
        val photoLabels = listOf("Nov 16", "Nov 14", "Nov 12", "Nov 10")
        for (i in 1..16) {
            add(
                file(
                    name = String.format(Locale.US, "trip-photo-%02d.jpg", i),
                    size = (1500 + i * 90) * KB,
                    date = photoLabels[(i - 1) / 4],
                    sortKey = 20261116 - ((i - 1) / 4) * 2,
                ),
            )
        }
    }
}
