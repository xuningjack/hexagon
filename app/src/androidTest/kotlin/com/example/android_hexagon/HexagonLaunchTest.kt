package com.example.android_hexagon

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class HexagonLaunchTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun centerCellTogglesTheOriginalMessage() {
        rule.onNodeWithText("婚礼0").assertIsDisplayed().performClick()
        rule.onNodeWithText("婚礼0true").assertIsDisplayed()
        rule.onNodeWithText("婚礼0").performClick()
        rule.onNodeWithText("婚礼0false").assertIsDisplayed()
    }
}
