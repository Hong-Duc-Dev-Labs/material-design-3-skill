package com.md3eval

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.espresso.Espresso
import com.md3eval.app.BranchInfo
import com.md3eval.app.BuildConfig
import com.md3eval.app.ui.EvalApp
import com.md3eval.app.ui.EvalScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReferenceScreensTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun assertTouchTarget(tag: String, minimum: Dp = 48.dp) {
        val interaction = rule.onNodeWithTag(tag)
        interaction.assertExists()
        val node = interaction.fetchSemanticsNode()
        val density = rule.density
        val widthDp = with(density) { node.touchBoundsInRoot.width.toDp() }
        val heightDp = with(density) { node.touchBoundsInRoot.height.toDp() }
        assertTrue("$tag touch width $widthDp < $minimum", widthDp >= minimum)
        assertTrue("$tag touch height $heightDp < $minimum", heightDp >= minimum)
    }

    private fun DpRect.disjointFrom(other: DpRect): Boolean =
        right <= other.left || other.right <= left || bottom <= other.top || other.bottom <= top

    /**
     * Sends back; a focused text field may consume the first back to hide the
     * IME, so retry once and wait for [tag] to leave the tree.
     */
    private fun dismissWithBack(tag: String) {
        repeat(2) {
            Espresso.pressBack()
            rule.waitForIdle()
            val gone = runCatching {
                rule.waitUntil(1000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty() }
            }.isSuccess
            if (gone) return
        }
        error("Back did not dismiss $tag")
    }

    private fun waitForFocusedTag(tag: String, timeoutMs: Long = 5000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().any { node ->
                runCatching { node.config[SemanticsProperties.Focused] }.getOrNull() == true
            }
        }
    }

    @Test
    fun saveBranch_executesSaveMenuBackAndFocusOnCompiledBranch() {
        rule.setContent { EvalApp(initialScreen = EvalScreen.Settings) }

        rule.onNodeWithTag("save_branch_label")
            .assertIsDisplayed()
            .assertTextEquals("Save branch: ${BranchInfo.SAVE_LABEL}")
        rule.onNodeWithTag("save_primary").assertIsDisplayed()
        rule.onNodeWithText("Save").assertIsDisplayed()
        rule.onNodeWithTag("save_menu_trigger")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("More save options")

        if (BuildConfig.FLAVOR == "expressive") {
            // Proves the expressive variant is using the real SplitButton composable.
            rule.onNodeWithTag("split_button").assertExists()
        } else {
            // Baseline 1.3.1 must not emit the Expressive-only SplitButton symbol.
            rule.onNodeWithTag("split_button").assertDoesNotExist()
        }

        assertTouchTarget("save_primary")
        assertTouchTarget("save_menu_trigger")
        val primaryBounds = rule.onNodeWithTag("save_primary").getUnclippedBoundsInRoot()
        val triggerBounds = rule.onNodeWithTag("save_menu_trigger").getUnclippedBoundsInRoot()
        assertTrue("Save button and menu trigger must not overlap", primaryBounds.disjointFrom(triggerBounds))

        rule.onNodeWithTag("save_primary").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Settings saved").assertIsDisplayed()

        rule.onNodeWithTag("save_menu_trigger").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Save as copy").assertIsDisplayed()
        rule.onNodeWithText("Export JSON").assertIsDisplayed()
        rule.onNodeWithText("Save as copy").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Settings saved as copy").assertIsDisplayed()

        rule.onNodeWithTag("save_menu_trigger").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Export JSON").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Exported settings JSON").assertIsDisplayed()

        // Back closes the menu without losing the primary button.
        rule.onNodeWithTag("save_menu_trigger").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Save as copy").assertIsDisplayed()
        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("Save as copy").assertDoesNotExist()
        rule.onNodeWithTag("save_primary").assertIsDisplayed()

        // Profile dialog focuses its first field, back dismisses, focus returns to trigger.
        rule.onNodeWithTag("edit_profile_button").performClick()
        waitForFocusedTag("profile_name_field")
        dismissWithBack("profile_name_field")
        waitForFocusedTag("edit_profile_button")
        rule.onNodeWithTag("edit_profile_button").assertIsFocused()
    }

    @Test
    fun musicScreen_primaryActionSeekQueueAndSemantics() {
        rule.setContent { EvalApp(initialScreen = EvalScreen.Music) }

        rule.onNodeWithTag("music_title").assertTextEquals("Midnight Drive")
        rule.onNodeWithTag("music_playback_state").assertTextEquals("Paused")
        rule.onNodeWithTag("music_play_pause").assertContentDescriptionEquals("Play")

        assertTouchTarget("music_play_pause")
        assertTouchTarget("music_prev")
        assertTouchTarget("music_next")
        val prevBounds = rule.onNodeWithTag("music_prev").getUnclippedBoundsInRoot()
        val playBounds = rule.onNodeWithTag("music_play_pause").getUnclippedBoundsInRoot()
        val nextBounds = rule.onNodeWithTag("music_next").getUnclippedBoundsInRoot()
        assertTrue(prevBounds.disjointFrom(playBounds))
        assertTrue(playBounds.disjointFrom(nextBounds))

        rule.onNodeWithTag("music_play_pause").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_playback_state").assertTextEquals("Playing")
        rule.onNodeWithTag("music_play_pause").assertContentDescriptionEquals("Pause")

        rule.onNodeWithTag("music_next").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_title").assertTextEquals("Paper Moon")
        rule.onNodeWithTag("music_prev").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_title").assertTextEquals("Midnight Drive")

        rule.onNodeWithTag("music_progress_slider")
            .assertExists()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(100f) }
        rule.waitForIdle()
        rule.onNodeWithTag("music_position").assertTextEquals("1:40")

        rule.onNodeWithTag("music_like").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_like").assertContentDescriptionEquals("Like")

        rule.onNodeWithTag("music_open_queue").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("queue_item_2").assertIsDisplayed()
        rule.onNodeWithTag("queue_item_2").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("queue_item_2").assertDoesNotExist()
        rule.onNodeWithTag("music_title").assertTextEquals("Glass Cities")
    }

    @Test
    fun clockScreen_primaryActionPresetsAlarmsAndStopwatch() {
        rule.setContent { EvalApp(initialScreen = EvalScreen.Clock) }

        rule.onNodeWithTag("clock_time").assertTextEquals("09:41")
        rule.onNodeWithTag("clock_timer_remaining").assertTextEquals("05:32")
        rule.onNodeWithTag("clock_timer_status").assertTextEquals("Running")
        assertTouchTarget("timer_primary")
        assertTouchTarget("timer_plus")
        assertTouchTarget("timer_reset")
        val primary = rule.onNodeWithTag("timer_primary").getUnclippedBoundsInRoot()
        val plus = rule.onNodeWithTag("timer_plus").getUnclippedBoundsInRoot()
        assertTrue(primary.disjointFrom(plus))

        rule.onNodeWithTag("timer_primary").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("clock_timer_status").assertTextEquals("Paused")
        rule.onNodeWithText("Start").assertIsDisplayed()
        rule.onNodeWithTag("timer_primary").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("clock_timer_status").assertTextEquals("Running")

        rule.onNodeWithTag("timer_plus").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("clock_timer_remaining").assertTextEquals("06:32")
        rule.onNodeWithTag("timer_reset").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("clock_timer_remaining").assertTextEquals("08:00")
        rule.onNodeWithTag("preset_5_min").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("clock_timer_remaining").assertTextEquals("05:00")

        rule.onNodeWithTag("alarm_switch_wake").performScrollTo().assertIsOn()
        rule.onNodeWithTag("alarm_switch_wake").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("alarm_switch_wake").assertIsOff()
        rule.onNodeWithTag("alarm_switch_weekend").assertIsOff()

        val lapsBefore = rule.onAllNodesWithTag("lap_row").fetchSemanticsNodes().size
        rule.onNodeWithTag("stopwatch_lap").performScrollTo().performClick()
        rule.waitForIdle()
        val lapsAfter = rule.onAllNodesWithTag("lap_row").fetchSemanticsNodes().size
        assertTrue(lapsAfter == lapsBefore + 1)
        rule.onNodeWithTag("stopwatch_toggle").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("stopwatch_status").assertTextEquals("Stopped")

        rule.onNodeWithTag("clock_add_timer").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("New timer").assertIsDisplayed()
        rule.onNodeWithTag("create_preset_25").assertIsDisplayed()
        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("New timer").assertDoesNotExist()
    }

    @Test
    fun fileScreen_navigationSelectionDeleteUndoCreateAndSort() {
        rule.setContent { EvalApp(initialScreen = EvalScreen.Files) }

        rule.onNodeWithTag("file_path").assertTextEquals("/Internal storage/Documents")
        assertTouchTarget("file_up")
        assertTouchTarget("file_new_folder")

        rule.onNodeWithText("Projects").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("file_path").assertTextEquals("/Internal storage/Documents/Projects")
        rule.onNodeWithText("roadmap.md").assertIsDisplayed()
        rule.onNodeWithTag("file_up").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("file_path").assertTextEquals("/Internal storage/Documents")

        rule.onNodeWithText("Receipts").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("file_empty").assertIsDisplayed()
        rule.onNodeWithTag("file_up").performClick()
        rule.waitForIdle()

        rule.onNodeWithContentDescription("Select notes.txt").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("file_selection_bar").assertIsDisplayed()
        rule.onNodeWithText("1 selected").assertIsDisplayed()
        rule.onNodeWithTag("file_delete").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Delete items?").assertIsDisplayed()
        rule.onNodeWithTag("confirm_delete").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("notes.txt").assertDoesNotExist()
        rule.onNodeWithText("Deleted 1 item(s)").assertIsDisplayed()
        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("notes.txt").assertIsDisplayed()

        rule.onNodeWithTag("file_new_folder").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("New folder").assertIsDisplayed()
        rule.onNodeWithTag("file_create_confirm").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Folder name is required").assertIsDisplayed()
        rule.onNodeWithTag("file_create_field").performTextInput("Projects")
        rule.onNodeWithTag("file_create_confirm").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("A folder with this name already exists").assertIsDisplayed()
        rule.onNodeWithTag("file_create_field").performTextClearance()
        rule.onNodeWithTag("file_create_field").performTextInput("Archive")
        rule.onNodeWithTag("file_create_confirm").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("New folder").assertDoesNotExist()
        rule.onNodeWithText("Archive").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("file_sort_button").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("sort_option_size").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Sort: Size").assertIsDisplayed()
    }

    @Test
    fun weatherScreen_citySwitchRefreshCitiesAndDayDetail() {
        rule.setContent { EvalApp(initialScreen = EvalScreen.Weather) }

        rule.onNodeWithTag("weather_temp").assertTextEquals("24°C")
        rule.onNodeWithTag("weather_condition").assertTextEquals("⛅ Partly cloudy")
        rule.onNodeWithTag("weather_updated").assertTextEquals("Updated 2 min ago")
        assertTouchTarget("weather_refresh")

        rule.onNodeWithTag("weather_city_button").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Cities").assertIsDisplayed()
        rule.onNodeWithTag("city_row_Da Nang").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_temp").assertTextEquals("29°C")
        rule.onNodeWithTag("weather_condition").assertTextEquals("☀ Sunny")

        rule.onNodeWithTag("weather_refresh").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_updated").assertTextEquals("Updated just now")

        rule.onNodeWithTag("day_row_Tue").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("High 31° / Low 24°", substring = true).assertIsDisplayed()
        // Dismiss via the dialog action: Espresso.pressBack can pick the unfocused
        // activity root while a dialog window is focused; back dismissal is covered
        // by the Settings profile-dialog test.
        rule.onNodeWithText("Close").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("High 31° / Low 24°", substring = true).assertDoesNotExist()

        // Pointer clicks immediately after performScrollTo can land on stale bounds
        // under Material3 1.5.0; use the button's OnClick semantics action for the
        // post-scroll dialog actions (pointer clicks are covered elsewhere).
        rule.onNodeWithTag("weather_city_button").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_city_button").performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
        rule.onNodeWithTag("weather_add_city").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_add_city").performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
        rule.onNodeWithTag("city_row_Seoul").assertExists()
        rule.onNodeWithTag("city_remove_Seoul").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithTag("city_remove_Seoul").performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
        rule.onNodeWithTag("confirm_remove_city").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Removed Seoul").assertIsDisplayed()
        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_city_button").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_city_button").performSemanticsAction(SemanticsActions.OnClick)
        rule.waitForIdle()
        rule.onNodeWithTag("city_row_Seoul").assertExists()
    }

    @Test
    fun compactLargeFont_primaryControlsRemainReachable() {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                EvalApp(initialScreen = EvalScreen.Settings)
            }
        }
        rule.onNodeWithTag("save_branch_label").assertIsDisplayed()
        rule.onNodeWithTag("save_primary").assertIsDisplayed()

        rule.onNodeWithTag("nav_music").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_play_pause").performScrollTo().assertIsDisplayed()
        assertTouchTarget("music_play_pause")

        rule.onNodeWithTag("nav_clock").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("timer_primary").performScrollTo().assertIsDisplayed()
        assertTouchTarget("timer_primary")

        rule.onNodeWithTag("nav_files").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("file_new_folder").assertIsDisplayed()
        assertTouchTarget("file_new_folder")

        rule.onNodeWithTag("nav_weather").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_refresh").performScrollTo().assertIsDisplayed()
        assertTouchTarget("weather_refresh")
    }

    @Test
    fun wideWindow_usesRailTwoPaneAndConstrainedContent() {
        rule.setContent {
            Box(Modifier.requiredSize(1280.dp, 800.dp)) {
                EvalApp(initialScreen = EvalScreen.Settings)
            }
        }
        val settingsBounds = rule.onNodeWithTag("settings_content").getUnclippedBoundsInRoot()
        val settingsWidth = settingsBounds.right - settingsBounds.left
        assertTrue("Settings content must be constrained to <= 720dp but was $settingsWidth", settingsWidth <= 720.dp)

        rule.onNodeWithTag("nav_music").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("queue_item_0").assertExists()

        rule.onNodeWithTag("nav_clock").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Stopwatch").assertExists()
        rule.onNodeWithText("Alarms").assertExists()

        rule.onNodeWithTag("nav_weather").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("city_row_Hanoi").assertExists()

        rule.onNodeWithTag("nav_files").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Storage").assertExists()
    }

    @Test
    fun reducedMotion_primaryActionsSettleImmediately() {
        rule.setContent {
            EvalApp(initialScreen = EvalScreen.Music, reducedMotionOverride = true)
        }
        rule.onNodeWithTag("music_play_pause").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("music_playback_state").assertTextEquals("Playing")
        rule.onNodeWithTag("music_play_pause").assertContentDescriptionEquals("Pause")

        rule.onNodeWithTag("nav_weather").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_city_button").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("city_row_Da Nang").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("weather_temp").assertTextEquals("29°C")

        rule.onNodeWithTag("nav_settings").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("save_primary").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Settings saved").assertIsDisplayed()
    }
}
