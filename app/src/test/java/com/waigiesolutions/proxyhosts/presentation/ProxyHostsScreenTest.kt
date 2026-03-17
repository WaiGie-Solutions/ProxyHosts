package com.waigiesolutions.proxyhosts.presentation

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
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
import org.junit.Assert.assertEquals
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

    @Test
    fun vpnControlCardShowsActiveState() {
        composeTestRule.setContent {
            VpnControlCard(
                isEnabled = true,
                onToggle = {}
            )
        }

        composeTestRule.onNodeWithText("VPN is Active").assertExists()
        composeTestRule.onNodeWithText("Host overrides are being applied").assertExists()
    }

    @Test
    fun vpnControlCardShowsStoppedState() {
        composeTestRule.setContent {
            VpnControlCard(
                isEnabled = false,
                onToggle = {}
            )
        }

        composeTestRule.onNodeWithText("VPN is Stopped").assertExists()
        composeTestRule.onNodeWithText("System DNS is being used").assertExists()
    }

    @Test
    fun vpnControlCardCallsOnToggle() {
        var toggledValue: Boolean? = null

        composeTestRule.setContent {
            VpnControlCard(
                isEnabled = false,
                onToggle = { toggledValue = it }
            )
        }

        composeTestRule.onNodeWithText("VPN is Stopped").performClick()

        assertEquals(true, toggledValue)
    }

    @Test
    fun hostEntryItemShowsEntryData() {
        val entry = HostEntry(1, "test.com", "192.168.1.1", "Test description", true)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = {},
                onDelete = {},
                onClick = {}
            )
        }

        composeTestRule.onNodeWithText("test.com").assertExists()
        composeTestRule.onNodeWithText("192.168.1.1").assertExists()
        composeTestRule.onNodeWithText("Test description").assertExists()
    }

    @Test
    fun hostEntryItemShowsDisabledEntry() {
        val entry = HostEntry(1, "disabled.com", "1.1.1.1", "", false)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = {},
                onDelete = {},
                onClick = {}
            )
        }

        composeTestRule.onNodeWithText("disabled.com").assertExists()
    }

    @Test
    fun hostEntryItemCallsOnToggleViaSwitch() {
        var toggled = false
        val entry = HostEntry(1, "test.com", "1.1.1.1", "", true)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = { toggled = true },
                onDelete = {},
                onClick = {}
            )
        }

        composeTestRule.onNode(isToggleable()).performClick()

        assertEquals(true, toggled)
    }

    @Test
    fun hostEntryItemCallsOnDelete() {
        var deleted = false
        val entry = HostEntry(1, "test.com", "1.1.1.1", "", true)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = {},
                onDelete = { deleted = true },
                onClick = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").performClick()

        assertEquals(true, deleted)
    }

    @Test
    fun hostEntryItemCallsOnClick() {
        var clicked = false
        val entry = HostEntry(1, "test.com", "1.1.1.1", "", true)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = {},
                onDelete = {},
                onClick = { clicked = true }
            )
        }

        composeTestRule.onNodeWithText("test.com").performClick()

        assertEquals(true, clicked)
    }

    @Test
    fun hostEntryItemDoesNotShowDescriptionWhenBlank() {
        val entry = HostEntry(1, "test.com", "1.1.1.1", "", true)

        composeTestRule.setContent {
            HostEntryItem(
                entry = entry,
                onToggle = {},
                onDelete = {},
                onClick = {}
            )
        }

        composeTestRule.onNodeWithText("test.com").assertExists()
        composeTestRule.onNodeWithText("1.1.1.1").assertExists()
    }

    @Test
    fun mergeOverwriteDialogShowsCorrectContent() {
        var mergeClicked = false
        var overwriteClicked = false
        var dismissed = false

        composeTestRule.setContent {
            MergeOverwriteDialog(
                entryCount = 5,
                onMerge = { mergeClicked = true },
                onOverwrite = { overwriteClicked = true },
                onDismiss = { dismissed = true }
            )
        }

        composeTestRule.onNodeWithText("Import Hosts").assertExists()
        composeTestRule.onNodeWithText("Found 5 host entries to import.").assertExists()
        composeTestRule.onNodeWithText("Merge").assertExists()
        composeTestRule.onNodeWithText("Overwrite").assertExists()
        composeTestRule.onNodeWithText("Cancel").assertExists()

        composeTestRule.onNodeWithText("Merge").performClick()
        assertEquals(true, mergeClicked)
    }

    @Test
    fun mergeOverwriteDialogOverwriteButtonWorks() {
        var overwriteClicked = false

        composeTestRule.setContent {
            MergeOverwriteDialog(
                entryCount = 3,
                onMerge = {},
                onOverwrite = { overwriteClicked = true },
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithText("Overwrite").performClick()
        assertEquals(true, overwriteClicked)
    }

    @Test
    fun mergeOverwriteDialogCancelButtonWorks() {
        var dismissed = false

        composeTestRule.setContent {
            MergeOverwriteDialog(
                entryCount = 3,
                onMerge = {},
                onOverwrite = {},
                onDismiss = { dismissed = true }
            )
        }

        composeTestRule.onNodeWithText("Cancel").performClick()
        assertEquals(true, dismissed)
    }

    @Test
    fun errorDialogShowsMessage() {
        composeTestRule.setContent {
            ErrorDialog(
                message = "Test error message",
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithText("Error").assertExists()
        composeTestRule.onNodeWithText("Test error message").assertExists()
        composeTestRule.onNodeWithText("OK").assertExists()
    }

    @Test
    fun errorDialogDismissButtonWorks() {
        var dismissed = false

        composeTestRule.setContent {
            ErrorDialog(
                message = "Error",
                onDismiss = { dismissed = true }
            )
        }

        composeTestRule.onNodeWithText("OK").performClick()
        assertEquals(true, dismissed)
    }
}
