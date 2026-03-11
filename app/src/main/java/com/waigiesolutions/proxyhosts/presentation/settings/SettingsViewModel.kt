package com.waigiesolutions.proxyhosts.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val vpnManager: VpnManager
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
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
}
