package com.waigiesolutions.proxyhosts.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxyHostsScreen(
    viewModel: ProxyHostsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showImportExportMenu by remember { mutableStateOf(false) }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onPermissionResult(result.resultCode)
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val content = inputStream?.bufferedReader()?.use { reader ->
                    reader.readText()
                } ?: ""
                viewModel.processImportFile(content)
            } catch (e: Exception) {
                viewModel.processImportFile("")
            }
        }
    }

    val shareLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onShareHandled()
    }

    LaunchedEffect(state.permissionIntent) {
        state.permissionIntent?.let {
            vpnPermissionLauncher.launch(it)
        }
    }

    LaunchedEffect(state.shareIntent) {
        state.shareIntent?.let {
            shareLauncher.launch(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ProxyHosts") },
                actions = {
                    IconButton(onClick = { viewModel.showAddDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Host Entry")
                    }
                    IconButton(onClick = { showImportExportMenu = true }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Import/Export")
                    }
                    DropdownMenu(
                        expanded = showImportExportMenu,
                        onDismissRequest = { showImportExportMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Import Hosts") },
                            leadingIcon = {
                                Icon(Icons.Default.FileDownload, contentDescription = null)
                            },
                            onClick = {
                                showImportExportMenu = false
                                filePickerLauncher.launch(arrayOf("text/*", "*/*"))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export Hosts") },
                            leadingIcon = {
                                Icon(Icons.Default.FileUpload, contentDescription = null)
                            },
                            onClick = {
                                showImportExportMenu = false
                                viewModel.exportHosts()
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.showDialog) {
            AddEditHostDialog(
                entry = state.editingEntry,
                onDismiss = { viewModel.dismissDialog() },
                onSave = { entry -> viewModel.saveHostEntry(entry) }
            )
        }

        if (state.showMergeOverwriteDialog) {
            MergeOverwriteDialog(
                entryCount = state.pendingImportEntries.size,
                onMerge = { viewModel.onMergeOverwriteDecision(merge = true) },
                onOverwrite = { viewModel.onMergeOverwriteDecision(merge = false) },
                onDismiss = { viewModel.dismissMergeOverwriteDialog() }
            )
        }

        state.errorMessage?.let { errorMessage ->
            ErrorDialog(
                message = errorMessage,
                onDismiss = { viewModel.dismissError() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            VpnControlCard(
                isEnabled = state.isVpnEnabled,
                onToggle = { viewModel.toggleVpn(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = "Host Entries",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(state.entries, key = { it.id }) { entry ->
                    HostEntryItem(
                        entry = entry,
                        onToggle = { viewModel.toggleHostEntry(entry) },
                        onDelete = { viewModel.deleteHostEntry(entry) },
                        onClick = { viewModel.showEditDialog(entry) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                item {
                    Button(
                        onClick = { viewModel.showAddDialog() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("Add Host Entry")
                    }
                }
            }
        }
    }
}

@Composable
fun MergeOverwriteDialog(
    entryCount: Int,
    onMerge: () -> Unit,
    onOverwrite: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Hosts") },
        text = {
            Column {
                Text("Found $entryCount host entries to import.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your current configuration is not empty. How would you like to proceed?")
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                TextButton(onClick = onMerge) {
                    Text("Merge")
                }
                TextButton(onClick = onOverwrite) {
                    Text("Overwrite")
                }
            }
        },
        dismissButton = {}
    )
}

@Composable
fun ErrorDialog(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Error") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

@Composable
fun VpnControlCard(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .toggleable(
                    value = isEnabled,
                    onValueChange = onToggle
                )
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnabled) "VPN is Active" else "VPN is Stopped",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = if (isEnabled) "Host overrides are being applied" else "System DNS is being used",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Switch(
                checked = isEnabled,
                onCheckedChange = null
            )
        }
    }
}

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
