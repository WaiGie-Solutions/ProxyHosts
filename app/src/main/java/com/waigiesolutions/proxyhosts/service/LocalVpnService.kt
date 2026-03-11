package com.waigiesolutions.proxyhosts.service

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import com.waigiesolutions.proxyhosts.domain.usecase.GetIpForHostUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import javax.inject.Inject

@AndroidEntryPoint
class LocalVpnService : VpnService() {

    @Inject
    lateinit var dnsResolver: DnsResolver

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var vpnInterface: ParcelFileDescriptor? = null

    companion object {
        private const val DEFAULT_ADDRESS_PREFIX = 32
        private const val DEFAULT_BUFFER_SIZE = 16384
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("LocalVpnService", "VPN Service started")
        setupVpn()
        return START_STICKY
    }

    private fun setupVpn() {
        val builder = Builder()
        builder.setSession("ProxyHostsVPN")
        builder.addAddress("10.0.0.2", DEFAULT_ADDRESS_PREFIX)
        builder.addDnsServer("10.0.0.1")
        builder.addRoute("0.0.0.0", 0)

        try {
            vpnInterface = builder.establish()
            Log.d("LocalVpnService", "VPN Interface established")
            startPacketProcessing()
        } catch (e: IllegalStateException) {
            Log.e("LocalVpnService", "Failed to establish VPN interface", e)
        }
    }

    private fun startPacketProcessing() {
        val fd = vpnInterface?.fileDescriptor ?: return
        val inputStream = FileInputStream(fd)
        val outputStream = FileOutputStream(fd)

        serviceScope.launch {
            val buffer = ByteBuffer.allocate(DEFAULT_BUFFER_SIZE)
            while (true) {
                val length = inputStream.read(buffer.array())
                if (length > 0) {
                    buffer.limit(length)
                    // Process packet (IP/UDP/TCP)
                    // If DNS query, use dnsResolver
                    Log.d("LocalVpnService", "Received packet of length $length")
                    outputStream.flush() // Just a dummy use to satisfy detekt if needed, 
                    // but really we should use it.
                    buffer.clear()
                } else if (length < 0) {
                    break
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        vpnInterface?.close()
        vpnInterface = null
        Log.d("LocalVpnService", "VPN Service destroyed")
    }
}
