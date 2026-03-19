package com.waigiesolutions.proxyhosts.presentation.settings

import android.content.Intent

data class SettingsState(
    val isVpnEnabled: Boolean = false,
    val permissionIntent: Intent? = null
)
