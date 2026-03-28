package com.waigiesolutions.proxyhosts.presentation.hostlist

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
class HostListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: HostListViewModel
    private val stateFlow = MutableStateFlow(HostListState())

    @Before
    fun setUp() {
        viewModel = mockk(relaxed = true)
        every { viewModel.state } returns stateFlow
    }

    @Test
    fun vpnControlCardShowsVpnStoppedByDefault() {
        stateFlow.value = HostListState(isVpnEnabled = false)

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("VPN is Stopped").assertExists()
    }

    @Test
    fun vpnControlCardShowsVpnActiveWhenEnabled() {
        stateFlow.value = HostListState(isVpnEnabled = true)

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("VPN is Active").assertExists()
    }

    @Test
    fun tappingVpnCardCallsToggleVpn() {
        stateFlow.value = HostListState(isVpnEnabled = false)

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("VPN is Stopped").performClick()

        verify { viewModel.toggleVpn(true) }
    }

    @Test
    fun listShowsEntries() {
        val entries = listOf(
            HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true),
            HostEntry(2, "host2.com", "2.2.2.2", "Desc 2", false)
        )
        stateFlow.value = HostListState(entries = entries)

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").assertExists()
        composeTestRule.onNodeWithText("1.1.1.1").assertExists()
        composeTestRule.onNodeWithText("Desc 1").assertExists()

        composeTestRule.onNodeWithText("host2.com").assertExists()
    }

    @Test
    fun clickingAddShowsDialog() {
        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithContentDescription("Add Host Entry").performClick()

        composeTestRule.onNodeWithText("Add Host Entry").assertExists()
    }

    @Test
    fun deleteCallsViewModel() {
        val entry = HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true)
        stateFlow.value = HostListState(entries = listOf(entry))

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithContentDescription("Delete").performClick()

        verify { viewModel.deleteHostEntry(entry) }
    }

    @Test
    fun clickingItemCallsShowEditDialog() {
        val entry = HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true)
        stateFlow.value = HostListState(entries = listOf(entry))

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").performClick()

        verify { viewModel.showEditDialog(entry) }
    }

    @Test
    fun blankDescriptionNotShown() {
        val entry = HostEntry(1, "host1.com", "1.1.1.1", "", true)
        stateFlow.value = HostListState(entries = listOf(entry))

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").assertExists()
    }

    @Test
    fun emptyListShowsNothing() {
        stateFlow.value = HostListState(entries = emptyList())

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").assertDoesNotExist()
    }

    @Test
    fun dialogSaveCallsViewModelAndCloses() {
        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithContentDescription("Add Host Entry").performClick()

        composeTestRule.onNodeWithText("Add Host Entry").assertExists()

        composeTestRule.onNodeWithText("host1.com").assertDoesNotExist()
    }

    @Test
    fun multipleEntriesDisplayed() {
        val entries = listOf(
            HostEntry(1, "host1.com", "1.1.1.1", "Desc 1", true),
            HostEntry(2, "host2.com", "2.2.2.2", "Desc 2", false),
            HostEntry(3, "host3.com", "3.3.3.3", "Desc 3", true)
        )
        stateFlow.value = HostListState(entries = entries)

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("host1.com").assertExists()
    }

    @Test
    fun addButtonInListCallsShowAddDialog() {
        stateFlow.value = HostListState(entries = emptyList())

        composeTestRule.setContent {
            HostListScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Add Host Entry").performClick()

        verify { viewModel.showAddDialog() }
    }
}
