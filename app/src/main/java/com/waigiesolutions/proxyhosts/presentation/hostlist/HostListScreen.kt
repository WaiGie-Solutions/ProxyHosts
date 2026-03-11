package com.waigiesolutions.proxyhosts.presentation.hostlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waigiesolutions.proxyhosts.domain.model.HostEntry

@Suppress("FunctionNaming")
@Composable
fun HostListScreen(
    viewModel: HostListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<HostEntry?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingEntry = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Host Entry")
            }
        }
    ) { padding ->
        if (showDialog) {
            AddEditHostDialog(
                entry = editingEntry,
                onDismiss = { showDialog = false },
                onSave = { entry ->
                    viewModel.saveHostEntry(entry)
                    showDialog = false
                }
            )
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(state.entries, key = { it.id }) { entry ->
                HostEntryItem(
                    entry = entry,
                    onToggle = { viewModel.toggleHostEntry(entry) },
                    onDelete = { viewModel.deleteHostEntry(entry) },
                    onClick = {
                        editingEntry = entry
                        showDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}

@Suppress("FunctionNaming")
@Composable
fun HostEntryItem(
    entry: HostEntry,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.host, style = MaterialTheme.typography.titleMedium)
                Text(text = entry.ip, style = MaterialTheme.typography.bodyMedium)
                if (entry.description.isNotBlank()) {
                    Text(text = entry.description, style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = entry.enabled, onCheckedChange = { onToggle() })
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}
