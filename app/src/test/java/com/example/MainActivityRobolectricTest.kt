package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MainActivityRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainScreenRendersOutfitSlotsAndCheckButton() {
        composeTestRule.onNodeWithTag("garment_slot_top").assertIsDisplayed()
        composeTestRule.onNodeWithTag("garment_slot_bottom").assertIsDisplayed()
        composeTestRule.onNodeWithTag("garment_slot_shoes").assertIsDisplayed()
        composeTestRule.onNodeWithTag("check_style_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun clickingGarmentSlotOpensColorPicker() {
        composeTestRule.onNodeWithTag("garment_slot_top").performClick()
        composeTestRule.onNodeWithTag("confirm_color_button").assertIsDisplayed()
    }
}
