package com.waigiesolutions.proxyhosts.data.service

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import com.waigiesolutions.proxyhosts.domain.service.VpnStatusRepository
import com.waigiesolutions.proxyhosts.service.LocalVpnService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VpnManagerImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val vpnStatusRepository: VpnStatusRepository
) : VpnManager {

    override val isVpnActive: StateFlow<Boolean> = vpnStatusRepository.isVpnActive

    override fun startVpn() {
        val intent = Intent(context, LocalVpnService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    override fun stopVpn() {
        val intent = Intent(context, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    override fun getPrepareIntent(): Intent? {
        return VpnService.prepare(context)
    }
}
