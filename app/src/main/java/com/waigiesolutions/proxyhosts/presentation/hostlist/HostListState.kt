package com.waigiesolutions.proxyhosts.presentation.hostlist

import android.content.Intent
import com.waigiesolutions.proxyhosts.domain.model.HostEntry

data class HostListState(
    val entries: List<HostEntry> = emptyList(),
    val isLoading: Boolean = false,
    val isVpnEnabled: Boolean = false,
    val permissionIntent: Intent? = null,
    val showDialog: Boolean = false,
    val editingEntry: HostEntry? = null,
    val showMergeOverwriteDialog: Boolean = false,
    val pendingImportEntries: List<HostEntry> = emptyList(),
    val errorMessage: String? = null,
    val shareIntent: Intent? = null
)
