package com.waigiesolutions.proxyhosts

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.waigiesolutions.proxyhosts.ui.theme.ProxyHostsTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MainActivityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appNavigatesBetweenTabs() {
        composeTestRule.setContent {
            ProxyHostsTheme {
                ProxyHostsApp(
                    hostListScreen = { Text("Mock Host List") },
                    settingsScreen = { Text("Mock Settings") }
                )
            }
        }

        // Initially on Hosts tab
        composeTestRule.onNodeWithText("Mock Host List").assertExists()
        
        // Navigate to Settings
        composeTestRule.onNodeWithContentDescription("SettingsTab", useUnmergedTree = true).performClick()
        
        // Now on Settings tab
        composeTestRule.onNodeWithText("Mock Settings").assertExists()
        
        // Navigate back to Hosts
        composeTestRule.onNodeWithContentDescription("HostsTab", useUnmergedTree = true).performClick()
        
        // Now back on Hosts tab
        composeTestRule.onNodeWithText("Mock Host List").assertExists()
    }
}
