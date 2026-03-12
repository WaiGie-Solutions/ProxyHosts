package com.waigiesolutions.proxyhosts.presentation

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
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
class ProxyHostsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: ProxyHostsViewModel
    private val stateFlow = MutableStateFlow(ProxyHostsState())

    @Before
    fun setUp() {
        viewModel = mockk(relaxed = true)
        every { viewModel.state } returns stateFlow
    }

    @Test
    fun showsVpnControlAndHostList() {
        val entries = listOf(
            HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true)
        )
        stateFlow.value = ProxyHostsState(entries = entries, isVpnEnabled = true)

        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("ProxyHosts").assertExists()
        composeTestRule.onNodeWithText("VPN is Active").assertExists()
        composeTestRule.onNodeWithText("host1.com").assertExists()
    }

    @Test
    fun togglingVpnCallsViewModel() {
        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("VPN is Stopped").performClick()
        
        verify { viewModel.toggleVpn(true) }
    }

    @Test
    fun clickingAddShowsDialog() {
        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithContentDescription("Add Host Entry").performClick()
        
        verify { viewModel.showAddDialog() }
    }

    @Test
    fun deleteCallsViewModel() {
        val entry = HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true)
        stateFlow.value = ProxyHostsState(entries = listOf(entry))

        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithContentDescription("Delete").performClick()
        
        verify { viewModel.deleteHostEntry(entry) }
    }

    @Test
    fun clickingItemShowsEditDialog() {
        val entry = HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true)
        stateFlow.value = ProxyHostsState(entries = listOf(entry))

        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").performClick()
        
        verify { viewModel.showEditDialog(entry) }
    }

    @Test
    fun listIsScrollable() {
        val manyEntries = (1..50).map { i ->
            HostEntry(i, "host$i.com", "1.1.1.$i", "Desc $i", true)
        }
        stateFlow.value = ProxyHostsState(entries = manyEntries)

        composeTestRule.setContent {
            ProxyHostsScreen(viewModel = viewModel)
        }

        // Initially host 1 is visible
        composeTestRule.onNodeWithText("host1.com").assertExists()
        
        // Scroll to the bottom entry
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasText("host50.com"))
        
        // Host 50 should now be visible
        composeTestRule.onNodeWithText("host50.com").assertExists()
    }
}
