package com.waigiesolutions.proxyhosts

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.waigiesolutions.proxyhosts.presentation.ProxyHostsScreen
import com.waigiesolutions.proxyhosts.presentation.ProxyHostsState
import com.waigiesolutions.proxyhosts.presentation.ProxyHostsViewModel
import com.waigiesolutions.proxyhosts.ui.theme.ProxyHostsTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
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
    fun appLoadsProxyHostsScreen() {
        val viewModel = mockk<ProxyHostsViewModel>(relaxed = true)
        every { viewModel.state } returns MutableStateFlow(ProxyHostsState())
        
        composeTestRule.setContent {
            ProxyHostsTheme {
                ProxyHostsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("ProxyHosts").assertExists()
    }
}
