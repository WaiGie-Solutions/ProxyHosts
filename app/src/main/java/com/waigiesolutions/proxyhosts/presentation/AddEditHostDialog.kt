package com.waigiesolutions.proxyhosts.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.model.ValidationResult
import com.waigiesolutions.proxyhosts.domain.model.ValidationUtils
import java.util.Locale

@Composable
fun AddEditHostDialog(
    onDismiss: () -> Unit,
    onSave: (HostEntry) -> Unit,
    entry: HostEntry? = null
) {
    var host by remember { mutableStateOf(entry?.host ?: "") }
    var ip by remember { mutableStateOf(entry?.ip ?: "") }
    var description by remember { mutableStateOf(entry?.description ?: "") }
    var hostError by remember { mutableStateOf<String?>(null) }
    var ipError by remember { mutableStateOf<String?>(null) }

    val validateAndSave: () -> Unit = {
        val hostResult = ValidationUtils.validateHostname(host)
        val ipResult = ValidationUtils.validateIp(ip)

        hostError = (hostResult as? ValidationResult.Error)?.message
        ipError = (ipResult as? ValidationResult.Error)?.message

        if (hostError == null && ipError == null) {
            onSave(HostEntry(
                id = entry?.id ?: 0,
                host = host.trim().lowercase(Locale.ROOT),
                ip = ip.trim(),
                description = description.trim()
            ))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (entry == null) "Add Host Entry" else "Edit Host Entry") },
        text = {
            Column {
                OutlinedTextField(
                    value = host,
                    onValueChange = {
                        host = it
                        hostError = null
                    },
                    label = { Text("Hostname") },
                    singleLine = true,
                    isError = hostError != null,
                    supportingText = hostError?.let { { Text(it) } },
                    modifier = Modifier
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = ip,
                    onValueChange = {
                        ip = it
                        ipError = null
                    },
                    label = { Text("IP Address") },
                    singleLine = true,
                    isError = ipError != null,
                    supportingText = ipError?.let { { Text(it) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
            }
        },
        confirmButton = {
            Button(onClick = validateAndSave) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
