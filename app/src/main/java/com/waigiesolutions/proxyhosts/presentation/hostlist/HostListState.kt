package com.waigiesolutions.proxyhosts.presentation.hostlist

import com.waigiesolutions.proxyhosts.domain.model.HostEntry

data class HostListState(
    val entries: List<HostEntry> = emptyList(),
    val isLoading: Boolean = false,
    val showDialog: Boolean = false,
    val editingEntry: HostEntry? = null
)
