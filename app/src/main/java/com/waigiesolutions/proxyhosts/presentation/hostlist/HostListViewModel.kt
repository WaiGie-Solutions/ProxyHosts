package com.waigiesolutions.proxyhosts.presentation.hostlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.usecase.DeleteHostEntryUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.GetHostEntriesUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.SaveHostEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HostListViewModel @Inject constructor(
    private val getHostEntriesUseCase: GetHostEntriesUseCase,
    private val saveHostEntryUseCase: SaveHostEntryUseCase,
    private val deleteHostEntryUseCase: DeleteHostEntryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HostListState())
    val state: StateFlow<HostListState> = _state.asStateFlow()

    init {
        loadHostEntries()
    }

    private fun loadHostEntries() {
        _state.update { it.copy(isLoading = true) }
        getHostEntriesUseCase()
            .onEach { entries ->
                _state.update { it.copy(entries = entries, isLoading = false) }
            }
            .launchIn(viewModelScope)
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
}
