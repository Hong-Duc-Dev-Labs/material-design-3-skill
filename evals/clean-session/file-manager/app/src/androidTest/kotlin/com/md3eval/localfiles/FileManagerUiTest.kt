package com.md3eval.localfiles

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FileManagerUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setApp(
        fontScale: Float = 1f,
        wide: Boolean = false,
        reducedMotion: Boolean = false,
    ) {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = fontScale),
                LocalReducedMotion provides reducedMotion,
            ) {
                LocalFilesTheme(darkTheme = false, dynamicColor = false) {
                    Box(modifier = if (wide) Modifier.requiredSize(1280.dp, 800.dp) else Modifier.fillMaxSize()) {
                        FileManagerApp()
                    }
                }
            }
        }
    }

    @Test
    fun browserShowsBriefDataAndNavigatesIntoProjectsAndBack() {
        setApp()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Documents")
        composeRule.onNodeWithText("42.6 GB used of 128 GB", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("row_Projects").assertExists()
        composeRule.onNodeWithText("12 items · Modified Dec 12").assertExists()

        composeRule.onNodeWithTag("row_Projects").performClick()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Projects")
        composeRule.onNodeWithTag("crumb_${MockFiles.DOCUMENTS_ID}").assertHasClickAction().performClick()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Documents")

        composeRule.onNodeWithTag("row_Projects").performClick()
        composeRule.onNodeWithTag("up_button").performClick()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Documents")
    }

    @Test
    fun primaryFabExposesLabelAndCreateFolderValidates() {
        setApp()
        composeRule.onNodeWithTag("fab_new_folder").assertHasClickAction()
        composeRule.onNodeWithContentDescription("New folder").assertExists()

        composeRule.onNodeWithTag("fab_new_folder").performClick()
        composeRule.onNodeWithTag("new_folder_dialog").assertExists()
        composeRule.onNodeWithText("Folder name", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("folder_name_field").assert(hasSetTextAction())

        composeRule.onNodeWithTag("confirm_create_folder").performClick()
        composeRule.onNodeWithTag("folder_name_error", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("Enter a folder name", useUnmergedTree = true).assertExists()

        composeRule.onNodeWithTag("folder_name_field").performTextReplacement("projects")
        composeRule.onNodeWithTag("confirm_create_folder").performClick()
        composeRule.onNodeWithText("A folder named \"projects\" already exists", useUnmergedTree = true)
            .assertExists()
        composeRule.onNodeWithTag("new_folder_dialog").assertExists()

        composeRule.onNodeWithTag("folder_name_field").performTextReplacement("Invoices")
        composeRule.onNodeWithTag("confirm_create_folder").performClick()
        composeRule.onNodeWithTag("new_folder_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("row_Invoices").assertExists()
    }

    @Test
    fun deleteRequiresConfirmationAndUndoRestoresRows() {
        setApp()
        composeRule.onNodeWithContentDescription("Select notes.txt").performClick()
        composeRule.onNodeWithContentDescription("Select budget-2026.xlsx").performClick()
        composeRule.onNodeWithTag("selection_count").assertTextEquals("2 selected")

        composeRule.onNodeWithContentDescription("Delete selected").assertHasClickAction().performClick()
        composeRule.onNodeWithTag("delete_dialog").assertExists()
        composeRule.onNodeWithText("Delete 2 items?").assertExists()
        composeRule.onNodeWithTag("row_notes.txt").assertExists()

        composeRule.onNodeWithTag("confirm_delete").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTextSafe("Deleted 2 items")
        }
        composeRule.onNodeWithTag("row_notes.txt").assertDoesNotExist()
        composeRule.onNodeWithTag("row_budget-2026.xlsx").assertDoesNotExist()

        composeRule.onNodeWithText("Undo").performClick()
        composeRule.onNodeWithTag("row_notes.txt").assertExists()
        composeRule.onNodeWithTag("row_budget-2026.xlsx").assertExists()
    }

    @Test
    fun sortMenuReordersRows() {
        setApp()
        val budgetTop = composeRule.onNodeWithTag("row_budget-2026.xlsx").getUnclippedBoundsInRoot().top
        val notesTop = composeRule.onNodeWithTag("row_notes.txt").getUnclippedBoundsInRoot().top
        assertTrue(notesTop > budgetTop)

        composeRule.onNodeWithTag("sort_button").performClick()
        composeRule.onNodeWithTag("sort_option_date_modified").performClick()
        composeRule.waitForIdle()
        val notesTopDate = composeRule.onNodeWithTag("row_notes.txt").getUnclippedBoundsInRoot().top
        val budgetTopDate = composeRule.onNodeWithTag("row_budget-2026.xlsx").getUnclippedBoundsInRoot().top
        assertTrue(notesTopDate < budgetTopDate)

        composeRule.onNodeWithTag("sort_button").performClick()
        composeRule.onNodeWithTag("sort_option_size").performClick()
        composeRule.waitForIdle()
        val designTopSize = composeRule.onNodeWithTag("row_design-spec.pdf").getUnclippedBoundsInRoot().top
        val budgetTopSize = composeRule.onNodeWithTag("row_budget-2026.xlsx").getUnclippedBoundsInRoot().top
        assertTrue(designTopSize < budgetTopSize)
    }

    @Test
    fun fontScale200KeepsRowsTappableAndFabVisible() {
        setApp(fontScale = 2f)
        val fabBounds = composeRule.onNodeWithTag("fab_new_folder").assertExists().getUnclippedBoundsInRoot()
        assertTrue(fabBounds.right - fabBounds.left >= 48.dp)
        assertTrue(fabBounds.bottom - fabBounds.top >= 48.dp)

        composeRule.onNodeWithTag("file_list").performScrollToNode(hasTestTag("row_notes.txt"))
        val rowBounds = composeRule.onNodeWithTag("row_notes.txt").assertExists().getUnclippedBoundsInRoot()
        assertTrue(rowBounds.bottom - rowBounds.top >= 48.dp)
        composeRule.onNodeWithText("18 KB · Dec 15", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("sort_button").assertHasClickAction()
    }

    @Test
    fun wideWindowUsesNavigationRailAndConstrainedPane() {
        setApp(wide = true)
        composeRule.onNodeWithTag("navigation_rail").assertExists()
        composeRule.onNodeWithTag("rail_${MockFiles.DOCUMENTS_ID}").assertExists()
        val pane = composeRule.onNodeWithTag("file_pane").assertExists().getUnclippedBoundsInRoot()
        assertTrue(pane.right - pane.left <= 840.dp)

        composeRule.onNodeWithTag("rail_${MockFiles.DOWNLOADS_ID}").performClick()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Downloads")
        composeRule.onNodeWithTag("empty_state").assertExists()
        composeRule.onNodeWithTag("rail_${MockFiles.DOCUMENTS_ID}").performClick()
        composeRule.onNodeWithTag("screen_title").assertTextEquals("Documents")
    }

    @Test
    fun compactWindowDoesNotShowNavigationRail() {
        setApp(wide = false)
        composeRule.onNodeWithTag("navigation_rail").assertDoesNotExist()
    }

    @Test
    fun reducedMotionKeepsSelectionAndUndoStateVisible() {
        setApp(reducedMotion = true)
        composeRule.onNodeWithContentDescription("Select notes.txt").performClick()
        composeRule.onNodeWithTag("selection_count").assertTextEquals("1 selected")
        composeRule.onNodeWithContentDescription("Delete selected").performClick()
        composeRule.onNodeWithTag("confirm_delete").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTextSafe("Deleted 1 item")
        }
        composeRule.onNodeWithTag("row_notes.txt").assertDoesNotExist()
        composeRule.onNodeWithText("Undo").performClick()
        composeRule.onNodeWithTag("row_notes.txt").assertExists()
    }

    private fun ComposeContentTestRule.onAllNodesWithTextSafe(text: String): Boolean =
        onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
}
