package com.tasbihpro.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun focusAndNavigation() {
        compose.waitUntil(10000) { compose.onAllNodesWithText("Focus").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Focus").performClick()
        compose.onNodeWithText("Exit focus").assertExists()
        compose.onNodeWithText("Library").assertDoesNotExist()
        compose.onNodeWithText("Exit focus").performClick()
        compose.onNodeWithText("Library").performClick()
        compose.onNodeWithText("Add dhikr").assertExists()
        compose.onNodeWithText("Activity").performClick()
        compose.onNodeWithText("Monthly").performClick()
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Keep screen awake").assertExists()
    }
}
