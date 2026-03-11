package com.waigiesolutions.proxyhosts.domain.service

import android.content.Intent
import kotlinx.coroutines.flow.StateFlow

interface VpnManager {
    val isVpnActive: StateFlow<Boolean>
    fun startVpn()
    fun stopVpn()
    fun getPrepareIntent(): Intent?
}
