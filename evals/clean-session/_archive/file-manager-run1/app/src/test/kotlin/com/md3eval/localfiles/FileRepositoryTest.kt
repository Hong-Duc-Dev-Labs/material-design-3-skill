package com.md3eval.localfiles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileRepositoryTest {

    @Test
    fun documentsFolderMatchesBriefData() {
        val repository = FileRepository()
        val items = repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME)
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
            items.map { it.name },
        )
        assertEquals(
            "12 items · Modified Dec 12",
            items.first { it.name == "Projects" }.metadataLine,
        )
        assertEquals(
            "2.4 MB · Modified Dec 08",
            items.first { it.name == "rental-agreement.pdf" }.metadataLine,
        )
    }

    @Test
    fun sortByDateAndSizeChangesFileOrder() {
        val repository = FileRepository()

        val byDate = repository.itemsAt(DOCUMENTS_PATH, SortOrder.DATE_MODIFIED)
        assertEquals(
            listOf("Projects", "Receipts", "Travel"),
            byDate.filter { it.isFolder }.map { it.name },
        )
        assertEquals(
            listOf("notes.txt", "budget-2026.xlsx", "design-spec.pdf", "rental-agreement.pdf"),
            byDate.filterNot { it.isFolder }.map { it.name },
        )

        val bySize = repository.itemsAt(DOCUMENTS_PATH, SortOrder.SIZE)
        assertEquals(
            listOf("design-spec.pdf", "rental-agreement.pdf", "budget-2026.xlsx", "notes.txt"),
            bySize.filterNot { it.isFolder }.map { it.name },
        )
    }

    @Test
    fun deleteAndUndoRestoreItemsInPlaceIncludingFolderContents() {
        val repository = FileRepository()
        val before = repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME)
        val batch = repository.delete(DOCUMENTS_PATH, setOf("doc-projects", "doc-notes"))

        val afterDelete = repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME)
        assertFalse(afterDelete.any { it.id == "doc-projects" })
        assertFalse(afterDelete.any { it.id == "doc-notes" })
        assertTrue(repository.itemsAt("$DOCUMENTS_PATH/Projects", SortOrder.NAME).isEmpty())

        repository.undo(batch)

        val restored = repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME)
        assertEquals(before.map { it.name }, restored.map { it.name })
        assertEquals(12, repository.itemsAt("$DOCUMENTS_PATH/Projects", SortOrder.NAME).size)
    }

    @Test
    fun createFolderValidatesEmptyAndDuplicateNames() {
        val repository = FileRepository()
        val initialCount = repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME).size

        val empty = repository.createFolder(DOCUMENTS_PATH, "   ")
        assertTrue(empty is CreateFolderResult.Invalid)
        assertEquals("Folder name can't be empty", (empty as CreateFolderResult.Invalid).message)

        val duplicateFolder = repository.createFolder(DOCUMENTS_PATH, "projects")
        assertTrue(duplicateFolder is CreateFolderResult.Invalid)
        assertTrue((duplicateFolder as CreateFolderResult.Invalid).message.contains("already exists"))

        val duplicateFile = repository.createFolder(DOCUMENTS_PATH, "notes.txt")
        assertTrue(duplicateFile is CreateFolderResult.Invalid)

        assertEquals(initialCount, repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME).size)

        val created = repository.createFolder(DOCUMENTS_PATH, "  Archive  ")
        assertTrue(created is CreateFolderResult.Created)
        assertEquals("Archive", (created as CreateFolderResult.Created).item.name)
        assertEquals(initialCount + 1, repository.itemsAt(DOCUMENTS_PATH, SortOrder.NAME).size)
        assertTrue(repository.itemsAt("$DOCUMENTS_PATH/Archive", SortOrder.NAME).isEmpty())
    }

    @Test
    fun breadcrumbAndParentPathsTrackNestedFolders() {
        val nested = "$DOCUMENTS_PATH/Projects"
        assertEquals(listOf("Internal storage", "Documents", "Projects"), breadcrumbFor(nested).map { it.label })
        assertEquals(DOCUMENTS_PATH, breadcrumbFor(nested)[1].path)
        assertEquals(DOCUMENTS_PATH, parentPath(nested))
        assertEquals(ROOT_PATH, parentPath(DOCUMENTS_PATH))
        assertNull(parentPath(ROOT_PATH))
        assertNotNull(breadcrumbFor(ROOT_PATH).firstOrNull())
        assertTrue(isLocationSelected(nested, DOCUMENTS_PATH))
        assertFalse(isLocationSelected(DOCUMENTS_PATH, ROOT_PATH))
        assertTrue(isLocationSelected(ROOT_PATH, ROOT_PATH))
    }
}
