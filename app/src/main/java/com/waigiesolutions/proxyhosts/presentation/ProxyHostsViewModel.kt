package com.waigiesolutions.proxyhosts.presentation

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import com.waigiesolutions.proxyhosts.domain.usecase.DeleteHostEntryUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.GetHostEntriesUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.ImportHostsUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.SaveHostEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProxyHostsViewModel @Inject constructor(
    private val getHostEntriesUseCase: GetHostEntriesUseCase,
    private val saveHostEntryUseCase: SaveHostEntryUseCase,
    private val deleteHostEntryUseCase: DeleteHostEntryUseCase,
    private val importHostsUseCase: ImportHostsUseCase,
    private val hostEntryRepository: HostEntryRepository,
    private val vpnManager: VpnManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ProxyHostsState())
    val state: StateFlow<ProxyHostsState> = _state.asStateFlow()

    init {
        loadHostEntries()
        observeVpnStatus()
    }

    private fun loadHostEntries() {
        _state.update { it.copy(isLoading = true) }
        getHostEntriesUseCase()
            .onEach { entries ->
                _state.update { it.copy(entries = entries, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeVpnStatus() {
        vpnManager.isVpnActive
            .onEach { isActive ->
                _state.update { it.copy(isVpnEnabled = isActive) }
            }
            .launchIn(viewModelScope)
    }

    fun toggleVpn(enabled: Boolean) {
        if (enabled) {
            val intent = vpnManager.getPrepareIntent()
            if (intent != null) {
                _state.update { it.copy(permissionIntent = intent) }
            } else {
                vpnManager.startVpn()
            }
        } else {
            vpnManager.stopVpn()
        }
    }

    fun onPermissionResult(resultCode: Int) {
        if (resultCode == android.app.Activity.RESULT_OK) {
            vpnManager.startVpn()
        }
        onPermissionHandled()
    }

    fun onPermissionHandled() {
        _state.update { it.copy(permissionIntent = null) }
    }

    fun showAddDialog() {
        _state.update { it.copy(showDialog = true, editingEntry = null) }
    }

    fun showEditDialog(entry: HostEntry) {
        _state.update { it.copy(showDialog = true, editingEntry = entry) }
    }

    fun dismissDialog() {
        _state.update { it.copy(showDialog = false, editingEntry = null) }
    }

    fun toggleHostEntry(entry: HostEntry) {
        viewModelScope.launch {
            saveHostEntryUseCase(entry.copy(enabled = !entry.enabled))
        }
    }

    fun saveHostEntry(entry: HostEntry) {
        viewModelScope.launch {
            saveHostEntryUseCase(entry)
            dismissDialog()
        }
    }

    fun deleteHostEntry(entry: HostEntry) {
        viewModelScope.launch {
            deleteHostEntryUseCase(entry)
        }
    }

    fun processImportFile(content: String) {
        when (val result = importHostsUseCase(content)) {
            is ImportHostsUseCase.ImportResult.Success -> {
                val entries = result.entries
                if (_state.value.entries.isNotEmpty()) {
                    _state.update {
                        it.copy(
                            showMergeOverwriteDialog = true,
                            pendingImportEntries = entries
                        )
                    }
                } else {
                    executeImport(entries, overwrite = true)
                }
            }
            is ImportHostsUseCase.ImportResult.Error -> {
                _state.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun onMergeOverwriteDecision(merge: Boolean) {
        val entries = _state.value.pendingImportEntries
        executeImport(entries, overwrite = !merge)
        _state.update {
            it.copy(
                showMergeOverwriteDialog = false,
                pendingImportEntries = emptyList()
            )
        }
    }

    private fun executeImport(entries: List<HostEntry>, overwrite: Boolean) {
        viewModelScope.launch {
            if (overwrite) {
                hostEntryRepository.deleteAllHostEntries()
            }
            entries.forEach { entry ->
                saveHostEntryUseCase(entry)
            }
        }
    }

    fun dismissMergeOverwriteDialog() {
        _state.update {
            it.copy(
                showMergeOverwriteDialog = false,
                pendingImportEntries = emptyList()
            )
        }
    }

    fun exportHosts() {
        val entries = _state.value.entries
        if (entries.isEmpty()) {
            _state.update { it.copy(errorMessage = "No entries to export") }
            return
        }

        val content = buildString {
            appendLine("# Hosts file exported from ProxyHosts")
            appendLine("# Format: IP_ADDRESS HOSTNAME [ALIASES]")
            appendLine()
            entries.forEach { entry ->
                val line = buildString {
                    append(entry.ip)
                    append("\t")
                    append(entry.host)
                    if (entry.description.isNotBlank()) {
                        append("\t")
                        append(entry.description)
                    }
                }
                appendLine(line)
            }
        }

        try {
            val fileName = "hosts_${System.currentTimeMillis()}.txt"
            val file = File(context.cacheDir, fileName)
            file.writeText(content)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Exported Hosts")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            _state.update {
                it.copy(shareIntent = Intent.createChooser(shareIntent, "Share Hosts File"))
            }
        } catch (e: Exception) {
            _state.update { it.copy(errorMessage = "Failed to export: ${e.message}") }
        }
    }

    fun onShareHandled() {
        _state.update { it.copy(shareIntent = null) }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
