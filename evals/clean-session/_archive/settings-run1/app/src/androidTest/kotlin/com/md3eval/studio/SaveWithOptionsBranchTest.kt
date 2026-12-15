package com.md3eval.studio

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies both Save-with-options branches independently: the Expressive split button and
 * the baseline Button + IconButton + DropdownMenu fallback.
 */
@RunWith(AndroidJUnit4::class)
class SaveWithOptionsBranchTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun expressiveSplitButtonRunsSaveCopyAndExportJson() {
        var saved = 0
        var copied = 0
        var exported = 0
        composeRule.setContent {
            MaterialTheme {
                var expanded by remember { mutableStateOf(false) }
                SaveWithOptionsExpressive(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onSave = { saved++ },
                    onSaveAsCopy = { copied++ },
                    onExportJson = { exported++ },
                )
            }
        }

        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Save as copy").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Export JSON").assertIsDisplayed().performClick()

        composeRule.runOnIdle {
            assertEquals(1, saved)
            assertEquals(1, copied)
            assertEquals(1, exported)
        }
    }

    @Test
    fun fallbackButtonAndMenuRunsSaveCopyAndExportJson() {
        var saved = 0
        var copied = 0
        var exported = 0
        composeRule.setContent {
            MaterialTheme {
                var expanded by remember { mutableStateOf(false) }
                SaveWithOptionsFallback(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onSave = { saved++ },
                    onSaveAsCopy = { copied++ },
                    onExportJson = { exported++ },
                )
            }
        }

        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Save as copy").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Export JSON").assertIsDisplayed().performClick()

        composeRule.runOnIdle {
            assertEquals(1, saved)
            assertEquals(1, copied)
            assertEquals(1, exported)
        }
    }
}
