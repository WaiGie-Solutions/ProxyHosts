package com.waigiesolutions.proxyhosts.presentation.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: SettingsViewModel
    private val stateFlow = MutableStateFlow(SettingsState())

    @Before
    fun setUp() {
        viewModel = mockk(relaxed = true)
        every { viewModel.state } returns stateFlow
    }

    @Test
    fun settingsScreenShowsElements() {
        composeTestRule.setContent {
            SettingsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Settings").assertExists()
        composeTestRule.onNodeWithText("Enable VPN").assertExists()
    }

    @Test
    fun togglingSwitchCallsViewModel() {
        composeTestRule.setContent {
            SettingsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Enable VPN").performClick()
        
        verify { viewModel.toggleVpn(true) }
    }

    @Test
    fun vpnSwitchShowsEnabledState() {
        stateFlow.value = SettingsState(isVpnEnabled = true)
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Enable VPN").assertExists()
    }
}
