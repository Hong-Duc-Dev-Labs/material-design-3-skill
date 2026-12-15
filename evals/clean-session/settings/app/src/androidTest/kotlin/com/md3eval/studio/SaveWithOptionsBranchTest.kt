package com.md3eval.studio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SaveWithOptionsBranchTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ComposeContentTestRule.awaitText(text: String) {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun awaitSaveSnackbar(text: String) {
        composeRule.awaitText(text)
        composeRule.onNodeWithText(text).assertIsDisplayed()
    }

    @Test
    fun expressiveSplitButtonExecutesSaveCopyAndExportJson() {
        composeRule.setContent {
            StudioSettingsApp(saveBranch = SaveBranch.Expressive, reducedMotionOverride = true)
        }
        composeRule.onNodeWithText("Save").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SAVED)

        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Save as copy").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SAVED_AS_COPY)

        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Export JSON").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SETTINGS_JSON_EXPORTED)
    }

    @Test
    fun fallbackButtonPlusMenuExecutesSaveCopyAndExportJson() {
        composeRule.setContent {
            StudioSettingsApp(saveBranch = SaveBranch.Fallback, reducedMotionOverride = true)
        }
        composeRule.onNodeWithText("Save").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SAVED)

        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Save as copy").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SAVED_AS_COPY)

        composeRule.onNodeWithContentDescription("More save options").performClick()
        composeRule.onNodeWithText("Export JSON").assertIsDisplayed().performClick()
        awaitSaveSnackbar(SnackbarMessages.SETTINGS_JSON_EXPORTED)
    }

    @Test
    fun profileDialogShowsErrorsAndSavesValidValues() {
        composeRule.setContent {
            StudioSettingsApp(reducedMotionOverride = true)
        }
        composeRule.onNodeWithText("Edit profile").performScrollTo().performClick()

        composeRule.onNodeWithTag("profile_name_field").performTextClearance()
        composeRule.onNodeWithTag("profile_email_field").performTextClearance()
        composeRule.onNodeWithTag("profile_save_button").performClick()
        composeRule.onNodeWithText("Enter a display name").assertIsDisplayed()
        composeRule.onNodeWithText("Enter an email address").assertIsDisplayed()

        composeRule.onNodeWithTag("profile_name_field").performTextInput("Minh Anh")
        composeRule.onNodeWithTag("profile_email_field").performTextInput("minh.example.com")
        composeRule.onNodeWithTag("profile_save_button").performClick()
        composeRule.onNodeWithText("Email must include @").assertIsDisplayed()

        composeRule.onNodeWithTag("profile_email_field").performTextClearance()
        composeRule.onNodeWithTag("profile_email_field").performTextInput("minh@example.com")
        composeRule.onNodeWithTag("profile_save_button").performClick()
        composeRule.onNodeWithTag("profile_name_field").assertDoesNotExist()
        composeRule.awaitText(SnackbarMessages.PROFILE_UPDATED)
        composeRule.onNodeWithText("Minh Anh").assertIsDisplayed()
        composeRule.onNodeWithText("minh@example.com").assertIsDisplayed()
    }

    @Test
    fun clearCacheRequiresConfirmationAndUpdatesValue() {
        composeRule.setContent {
            StudioSettingsApp(reducedMotionOverride = true)
        }
        composeRule.onNodeWithText("Clear cache").performScrollTo().performClick()
        composeRule.onNodeWithText("Clear cache?").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_clear_cache").performClick()
        composeRule.onNodeWithText("84 MB", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithText("Clear cache").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirm_clear_cache").performClick()
        composeRule.awaitText(SnackbarMessages.CACHE_CLEARED)
        composeRule.onNodeWithText("0 MB", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun switchesAndAppearanceUpdateSemanticsAndPreview() {
        composeRule.setContent {
            StudioSettingsApp(reducedMotionOverride = true)
        }
        composeRule.onNodeWithTag("switch_notifications").performScrollTo().assertIsOn().performClick()
        composeRule.onNodeWithTag("switch_notifications").assertIsOff()
        composeRule.onNodeWithTag("switch_practice_reminders").assertIsNotEnabled()

        composeRule.onNodeWithTag("switch_notifications").performScrollTo().performClick()
        composeRule.onNodeWithTag("switch_practice_reminders").assertIsOn()

        composeRule.onNodeWithTag("theme_Dark").performScrollTo().performClick()
        composeRule.onNodeWithTag("font_Larger").performScrollTo().performClick()
        composeRule.onNodeWithTag("switch_dynamic_color").performScrollTo().performClick()
        composeRule.onNodeWithTag("accent_Ocean").performScrollTo().performClick()
        composeRule.onNodeWithText("Dark · Ocean · 150%").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun exportDataRowShowsExportStartedSnackbar() {
        composeRule.setContent {
            StudioSettingsApp(reducedMotionOverride = true)
        }
        composeRule.onNodeWithText("Export data").performScrollTo().performClick()
        awaitSaveSnackbar(SnackbarMessages.EXPORT_STARTED)
    }
}
