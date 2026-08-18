package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.AppLimitItem
import com.example.ui.components.AppLimitCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appCard_screenshot() {
        val sampleApp = AppLimitItem(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 24
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                AppLimitCard(
                    app = sampleApp,
                    onEditThreshold = {},
                    onAddQuickTime = { _, _ -> },
                    onStartSimulation = {},
                    onResetUsage = {}
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
