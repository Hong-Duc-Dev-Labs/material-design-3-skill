package com.md3eval.localfiles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileModelTest {
    private val documents = MockFiles.contents.getValue(MockFiles.DOCUMENTS_ID)

    @Test
    fun nameSortGroupsFoldersFirstThenAlphabeticalFiles() {
        val names = sortEntries(documents, SortOption.NAME).map { it.name }
        assertEquals(
            listOf(
                "Projects",
                "Receipts",
                "Travel",
                "budget-2026.xlsx",
                "design-spec.pdf",
                "notes.txt",
                "rental-agreement.pdf",
            ),
            names,
        )
    }

    @Test
    fun dateModifiedSortPutsNewestFirstWithinFoldersAndFiles() {
        val names = sortEntries(documents, SortOption.DATE_MODIFIED).map { it.name }
        assertEquals(
            listOf(
                "Projects",
                "Receipts",
                "Travel",
                "notes.txt",
                "budget-2026.xlsx",
                "design-spec.pdf",
                "rental-agreement.pdf",
            ),
            names,
        )
    }

    @Test
    fun sizeSortPutsLargestFilesFirstAndFoldersFirst() {
        val names = sortEntries(documents, SortOption.SIZE).map { it.name }
        assertEquals(
            listOf(
                "Projects",
                "Receipts",
                "Travel",
                "design-spec.pdf",
                "rental-agreement.pdf",
                "budget-2026.xlsx",
                "notes.txt",
            ),
            names,
        )
    }

    @Test
    fun folderNameValidationRejectsEmptyAndDuplicatesCaseInsensitively() {
        assertEquals(FolderNameError.EMPTY, validateFolderName("   ", documents.map { it.name }))
        assertEquals(FolderNameError.DUPLICATE, validateFolderName("projects", documents.map { it.name }))
        assertEquals(FolderNameError.DUPLICATE, validateFolderName(" NOTES.TXT ", documents.map { it.name }))
        assertNull(validateFolderName("Invoices", documents.map { it.name }))
    }

    @Test
    fun removeAndRestoreEntriesKeepsOriginalOrder() {
        val removedIds = setOf("folder-projects", "file-notes.txt")
        val (remaining, removed) = removeEntries(documents, removedIds)
        assertEquals(documents.size - removedIds.size, remaining.size)
        assertTrue(remaining.none { it.id in removedIds })
        val restored = restoreEntries(remaining, removed)
        assertEquals(documents.map { it.id }, restored.map { it.id })
    }

    @Test
    fun formatSizeMatchesBriefUnits() {
        assertEquals("124 KB", formatSize(124L * 1024L))
        assertEquals("2.4 MB", formatSize((2.4 * 1024 * 1024).toLong()))
        assertEquals("5.1 MB", formatSize((5.1 * 1024 * 1024).toLong()))
        assertEquals("18 KB", formatSize(18L * 1024L))
    }

    @Test
    fun metadataUsesLiveFolderCountAndFileSize() {
        val projects = documents.first { it.name == "Projects" }
        val notes = documents.first { it.name == "notes.txt" }
        assertEquals("12 items · Modified Dec 12", entryMetadata(projects))
        assertEquals("9 items · Modified Dec 12", entryMetadata(projects, liveItemCount = 9))
        assertEquals("1 item · Modified Dec 12", entryMetadata(projects, liveItemCount = 1))
        assertEquals("18 KB · Dec 15", entryMetadata(notes))
    }

    @Test
    fun subtreeSelectionCoversNestedFolderAndAllMockCountsMatch() {
        assertTrue(isInSubtree(MockFiles.PROJECTS_ID, MockFiles.DOCUMENTS_ID, MockFiles.meta))
        assertTrue(isInSubtree(MockFiles.PROJECT_DESIGN_ID, MockFiles.DOCUMENTS_ID, MockFiles.meta))
        assertTrue(!isInSubtree(MockFiles.PROJECTS_ID, MockFiles.DOWNLOADS_ID, MockFiles.meta))
        assertEquals(12, MockFiles.contents.getValue(MockFiles.PROJECTS_ID).size)
        assertEquals(8, MockFiles.contents.getValue(MockFiles.RECEIPTS_ID).size)
        assertEquals(24, MockFiles.contents.getValue(MockFiles.TRAVEL_ID).size)
    }
}
