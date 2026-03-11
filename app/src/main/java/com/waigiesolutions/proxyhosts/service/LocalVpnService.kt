package com.waigiesolutions.proxyhosts.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import com.waigiesolutions.proxyhosts.domain.service.VpnStatusRepository
import com.waigiesolutions.proxyhosts.service.packet.DnsPacketProcessor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import javax.inject.Inject

@SuppressLint("VpnServicePolicy")
@AndroidEntryPoint
class LocalVpnService : VpnService() {

    @Inject
    lateinit var dnsResolver: DnsResolver

    @Inject
    lateinit var vpnStatusRepository: VpnStatusRepository

    @Inject
    lateinit var dnsPacketProcessor: DnsPacketProcessor

    @Inject
    @com.waigiesolutions.proxyhosts.di.IoDispatcher
    lateinit var ioDispatcher: kotlinx.coroutines.CoroutineDispatcher

    private val serviceScope by lazy { CoroutineScope(SupervisorJob() + ioDispatcher) }
    private var vpnInterface: ParcelFileDescriptor? = null

    companion object {
        const val ACTION_STOP = "com.waigiesolutions.proxyhosts.ACTION_STOP"
        private const val INTERFACE_ADDRESS = "10.0.0.2"
        private const val DNS_SERVER_ADDRESS = "10.0.0.1"
        private const val ADDRESS_PREFIX = 32
        private const val DEFAULT_BUFFER_SIZE = 16384
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "ProxyHostsVPN"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }
        
        Log.d("LocalVpnService", "VPN Service started")
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        setupVpn()
        vpnStatusRepository.setVpnActive(true)
        return START_STICKY
    }

    private fun stopVpn() {
        Log.d("LocalVpnService", "Stopping VPN")
        cleanup()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
        stopSelf()
    }

    private fun cleanup() {
        vpnStatusRepository.setVpnActive(false)
        serviceScope.cancel()
        vpnInterface?.close()
        vpnInterface = null
    }

    override fun onRevoke() {
        super.onRevoke()
        Log.d("LocalVpnService", "VPN revoked by system")
        cleanup()
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "ProxyHosts VPN Service"
            val descriptionText = "Ensures local host resolution"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("ProxyHosts VPN")
            .setContentText("VPN service is active")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    private fun setupVpn() {
        val builder = Builder()
        builder.setSession("ProxyHostsVPN")
        try {
            builder.addDisallowedApplication(packageName)
        } catch (e: Exception) {
            Log.e("LocalVpnService", "Failed to disallow application from VPN", e)
        }
        
        builder.addAddress(INTERFACE_ADDRESS, ADDRESS_PREFIX)
        builder.addDnsServer(DNS_SERVER_ADDRESS)
        builder.addRoute(DNS_SERVER_ADDRESS, ADDRESS_PREFIX)

        try {
            vpnInterface = builder.establish()
            if (vpnInterface != null) {
                Log.d("LocalVpnService", "VPN Interface established")
                startPacketProcessing()
            } else {
                Log.e("LocalVpnService", "Failed to establish VPN interface: establish() returned null")
            }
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
            var running = true
            while (isActive && running) {
                try {
                    val length = inputStream.read(buffer.array())
                    if (length > 0) {
                        val packet = buffer.array().copyOf(length)
                        val response = dnsPacketProcessor.process(packet)
                        if (response != null) {
                            outputStream.write(response)
                            Log.d("LocalVpnService", "Sent DNS response")
                        }
                        buffer.clear()
                    } else if (length < 0) {
                        running = false
                    }
                } catch (e: IOException) {
                    Log.e("LocalVpnService", "Error reading/writing from/to TUN", e)
                    running = false
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cleanup()
        Log.d("LocalVpnService", "VPN Service destroyed")
    }
}
