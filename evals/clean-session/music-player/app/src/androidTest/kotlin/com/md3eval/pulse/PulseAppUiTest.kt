package com.md3eval.pulse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PulseAppUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setApp(
        darkTheme: Boolean = false,
        fontScale: Float = 1f,
        reducedMotion: Boolean = true,
        wide: Boolean = false,
    ) {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                PulseTheme(darkTheme = darkTheme, dynamicColor = false) {
                    Surface {
                        Box(
                            modifier = if (wide) {
                                Modifier.requiredSize(1280.dp, 800.dp)
                            } else {
                                Modifier
                            },
                        ) {
                            PulseApp(
                                reducedMotionOverride = reducedMotion,
                                simulateProgress = false,
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun playPauseAndNextUpdateVisibleState() {
        setApp()
        composeRule.onNodeWithText("Paused").assertIsDisplayed()
        composeRule.onNodeWithText("Midnight Drive").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Play").performClick()
        composeRule.onNodeWithText("Playing").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Pause")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Playing"))

        composeRule.onNodeWithContentDescription("Next track").performClick()
        composeRule.onNodeWithText("Paper Moon").assertIsDisplayed()
    }

    @Test
    fun sliderAndLikeExposeAccessibleState() {
        setApp()
        composeRule.onNodeWithContentDescription("Playback position")
            .assertRangeInfoEquals(ProgressBarRangeInfo(78f, 0f..222f, 0))
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    "1:18 of 3:42",
                ),
            )

        composeRule.onNodeWithContentDescription("Like Midnight Drive")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Liked"))
            .performClick()
        composeRule.onNodeWithContentDescription("Like Midnight Drive")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Not liked"))
    }

    @Test
    fun queueSelectionReturnsToNowPlayingWithSelectedTrack() {
        setApp()
        composeRule.onNodeWithContentDescription("Open queue and library").performClick()
        composeRule.onNodeWithText("Queue & library").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Glass Cities by Kairo, 3:28")
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "In queue"),
            )
            .performClick()
        composeRule.onNodeWithText("Glass Cities").assertIsDisplayed()
        composeRule.onNodeWithText("Kairo · Refractions").assertIsDisplayed()
    }

    @Test
    fun transportTargetsAreAtLeast48dpAndDoNotOverlapAt200PercentText() {
        setApp(darkTheme = true, fontScale = 2f)
        val descriptions = listOf(
            "Shuffle",
            "Previous track",
            "Play",
            "Next track",
            "Repeat mode",
        )
        var previousEnd = -1f
        for (description in descriptions) {
            val bounds = composeRule.onNodeWithContentDescription(description).getUnclippedBoundsInRoot()
            assertTrue("$description width ${bounds.right - bounds.left}", bounds.right - bounds.left >= 48.dp)
            assertTrue("$description height ${bounds.bottom - bounds.top}", bounds.bottom - bounds.top >= 48.dp)
            val start = bounds.left.value
            val end = bounds.right.value
            assertTrue("$description overlaps previous control", start >= previousEnd - 0.5f)
            previousEnd = end
        }
        composeRule.onNodeWithText("Midnight Drive").assertExists()
        composeRule.onNodeWithText("Nova Lane · Neon Hours").assertExists()
    }

    @Test
    fun wideWindowShowsNowPlayingAndQueueSideBySide() {
        setApp(wide = true)
        composeRule.onNodeWithText("Pulse").assertExists()
        composeRule.onNodeWithText("Queue & library").assertExists()
        composeRule.onNodeWithText("Paper Moon").assertExists()
        composeRule.onNodeWithContentDescription("Play").assertExists()
    }
}
