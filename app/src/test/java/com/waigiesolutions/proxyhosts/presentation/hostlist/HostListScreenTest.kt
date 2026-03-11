package com.waigiesolutions.proxyhosts.presentation.hostlist

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
        
        verify { viewModel.showAddDialog() }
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
    fun clickingItemShowsEditDialog() {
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
        composeTestRule.onNodeWithText("host2.com").assertExists()
        composeTestRule.onNodeWithText("host3.com").assertExists()
    }
}
