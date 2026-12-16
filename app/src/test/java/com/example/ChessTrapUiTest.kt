package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChessTrapUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `home shows categories language toggle switches to persian and activation unlocks premium`() {
        // Wait for Room seeding and Home list
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("home_screen_list").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Home displays ChessTrap and Open Games category (scroll LazyColumn if below fold)
        composeRule.onAllNodesWithText("ChessTrap")[0].assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("category_card_open_games"))
        composeRule.onNodeWithTag("category_card_open_games").assertIsDisplayed()

        // Scroll back up to top bar for language toggle
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("language_toggle_button"))
        composeRule.onNodeWithTag("language_toggle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("چس‌ترپ").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("چس‌ترپ")[0].assertIsDisplayed()

        // Toggle back to English
        composeRule.onNodeWithTag("language_toggle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("ChessTrap").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("ChessTrap")[0].assertIsDisplayed()

        // Navigate Home -> Activation screen -> test invalid code -> test valid code ("880")
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("home_activate_button"))
        composeRule.onNodeWithTag("home_activate_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("activation_code_input").performTextInput("999")
        composeRule.onNodeWithTag("activation_submit_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("activation_error_banner").assertIsDisplayed()

        // Go back and re-enter Activation with valid numerical code
        composeRule.onNodeWithTag("top_bar_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_activate_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("activation_code_input").performTextInput(BuildConfig.PREMIUM_ACTIVATION_CODE)
        composeRule.onNodeWithTag("activation_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("activation_success_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("activation_success_card").assertIsDisplayed()

        // Return Home and verify premium active banner
        composeRule.onNodeWithTag("top_bar_back_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("home_premium_active_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_premium_active_banner").assertIsDisplayed()

        // Drill down: Category -> Opening -> Trap -> Interactive Chessboard
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasTestTag("category_card_open_games"))
        composeRule.onNodeWithTag("category_card_open_games").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("category_openings_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("category_openings_list")
            .performScrollToNode(hasTestTag("opening_card_italian_game"))
        composeRule.onNodeWithTag("opening_card_italian_game").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("opening_detail_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("opening_detail_list")
            .performScrollToNode(hasTestTag("opening_interactive_chessboard"))
        composeRule.onNodeWithTag("opening_interactive_chessboard").assertIsDisplayed()
        composeRule.onNodeWithTag("opening_board_next_button").performScrollTo().performClick()

        composeRule.onNodeWithTag("opening_detail_list")
            .performScrollToNode(hasTestTag("trap_card_trap_open_blackburne_shilling"))
        composeRule.onNodeWithTag("trap_card_trap_open_blackburne_shilling").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("interactive_chessboard").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("interactive_chessboard").assertIsDisplayed()
        composeRule.onNodeWithTag("board_next_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("study_mode_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_mode_button").assertIsDisplayed()
    }
}
