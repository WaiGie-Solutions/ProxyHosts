package com.waigiesolutions.proxyhosts.presentation.hostlist

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AddEditHostDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dialogShowsAndCallsOnSave() {
        var savedEntry: HostEntry? = null
        
        composeTestRule.setContent {
            AddEditHostDialog(
                onDismiss = {},
                onSave = { savedEntry = it }
            )
        }

        composeTestRule.onNodeWithText("Hostname").performTextInput("example.com")
        composeTestRule.onNodeWithText("IP Address").performTextInput("1.2.3.4")
        composeTestRule.onNodeWithText("Description").performTextInput("Test")
        
        composeTestRule.onNodeWithText("Save").performClick()
        
        assertEquals("example.com", savedEntry?.host)
        assertEquals("1.2.3.4", savedEntry?.ip)
        assertEquals("Test", savedEntry?.description)
    }

    @Test
    fun dialogShowsExistingDataAndCallsOnSave() {
        var savedEntry: HostEntry? = null
        val existingEntry = HostEntry(1, "old.com", "1.1.1.1", "Old", true)
        
        composeTestRule.setContent {
            AddEditHostDialog(
                onDismiss = {},
                onSave = { savedEntry = it },
                entry = existingEntry
            )
        }

        composeTestRule.onNodeWithText("old.com").assertExists()
        composeTestRule.onNodeWithText("1.1.1.1").assertExists()
        
        composeTestRule.onNodeWithText("Save").performClick()
        
        assertEquals(existingEntry.id, savedEntry?.id)
        assertEquals(existingEntry.host, savedEntry?.host)
    }

    @Test
    fun dialogCallsOnDismiss() {
        var dismissed = false
        
        composeTestRule.setContent {
            AddEditHostDialog(
                onDismiss = { dismissed = true },
                onSave = {}
            )
        }

        composeTestRule.onNodeWithText("Cancel").performClick()
        
        assertEquals(true, dismissed)
    }

    @Test
    fun dialogSavesWithMinimalData() {
        var savedEntry: HostEntry? = null
        
        composeTestRule.setContent {
            AddEditHostDialog(
                onDismiss = {},
                onSave = { savedEntry = it }
            )
        }

        composeTestRule.onNodeWithText("Hostname").performTextInput("example.com")
        composeTestRule.onNodeWithText("IP Address").performTextInput("1.2.3.4")
        
        composeTestRule.onNodeWithText("Save").performClick()
        
        assertEquals("example.com", savedEntry?.host)
        assertEquals("1.2.3.4", savedEntry?.ip)
    }

    @Test
    fun dialogPreservesIdOnEdit() {
        var savedEntry: HostEntry? = null
        val existingEntry = HostEntry(42, "old.com", "1.1.1.1", "Old", true)
        
        composeTestRule.setContent {
            AddEditHostDialog(
                onDismiss = {},
                onSave = { savedEntry = it },
                entry = existingEntry
            )
        }

        composeTestRule.onNodeWithText("Save").performClick()
        
        assertEquals(42, savedEntry?.id)
    }
}
