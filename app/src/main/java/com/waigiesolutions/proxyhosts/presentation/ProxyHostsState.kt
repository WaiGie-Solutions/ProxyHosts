package com.waigiesolutions.proxyhosts.presentation

import android.content.Intent
import com.waigiesolutions.proxyhosts.domain.model.HostEntry

data class ProxyHostsState(
    val entries: List<HostEntry> = emptyList(),
    val isLoading: Boolean = false,
    val showDialog: Boolean = false,
    val editingEntry: HostEntry? = null,
    val isVpnEnabled: Boolean = false,
    val permissionIntent: Intent? = null
)
