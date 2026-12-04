package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.ShieldAwayApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object VpnStatusHolder {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _connectedSinceMs = MutableStateFlow(0L)
    val connectedSinceMs: StateFlow<Long> = _connectedSinceMs.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        if (running && _connectedSinceMs.value == 0L) {
            _connectedSinceMs.value = System.currentTimeMillis()
            _lastError.value = null
        } else if (!running) {
            _connectedSinceMs.value = 0L
        }
    }

    fun setError(message: String?) {
        _lastError.value = message
    }
}

class ShieldVpnService : VpnService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tunInterface: ParcelFileDescriptor? = null
    private var packetJob: Job? = null

    @Volatile
    private var upstreamDnsAddress: String = "1.1.1.1"

    @Volatile
    private var useZeroIpResponse: Boolean = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        ensureNotificationChannel()
        val notification = buildNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            VpnStatusHolder.setError(e.message ?: "Unable to start foreground VPN service")
            stopSelf()
            return START_NOT_STICKY
        }

        startVpnTunnel()
        return START_STICKY
    }

    private fun startVpnTunnel() {
        if (packetJob?.isActive == true) return

        val app = application as ShieldAwayApp
        val repository = app.repository
        val preferences = app.preferences

        serviceScope.launch {
            val settings = preferences.settings.first()
            upstreamDnsAddress = settings.upstreamDns.address
            useZeroIpResponse = settings.zeroIpResponse
        }

        serviceScope.launch {
            preferences.settings.collect { settings ->
                upstreamDnsAddress = settings.upstreamDns.address
                useZeroIpResponse = settings.zeroIpResponse
            }
        }

        try {
            val builder = Builder()
                .setSession("ShieldAway DNS Shield")
                .addAddress(VPN_ADDRESS, 24)
                .addDnsServer(VPN_DNS_SERVER)
                .addRoute(VPN_DNS_SERVER, 32)
                .setMtu(1500)

            try {
                builder.addDisallowedApplication(packageName)
            } catch (_: Exception) {
            }

            val pfd = builder.establish()
            if (pfd == null) {
                VpnStatusHolder.setError("VPN permission was not granted.")
                stopVpn()
                return
            }
            tunInterface = pfd
            VpnStatusHolder.setRunning(true)

            packetJob = serviceScope.launch {
                runPacketLoop(pfd, repository)
            }
        } catch (e: Exception) {
            VpnStatusHolder.setError(e.message ?: "Failed to establish local DNS tunnel")
            stopVpn()
        }
    }

    private fun runPacketLoop(
        pfd: ParcelFileDescriptor,
        repository: com.example.data.repository.ShieldRepository,
    ) {
        val input = FileInputStream(pfd.fileDescriptor)
        val output = FileOutputStream(pfd.fileDescriptor)
        val buffer = ByteArray(32767)
        val writeLock = Any()

        while (serviceScope.isActive) {
            val length = try {
                input.read(buffer)
            } catch (_: Exception) {
                break
            }
            if (length <= 0) continue

            val parsed = DnsPacketCodec.parseIpUdpDns(buffer, length) ?: continue
            val startNs = System.nanoTime()
            val evaluation = repository.filterEngine.evaluateDomain(parsed.queryDomain)

            if (evaluation.isBlocked) {
                val responsePacket = DnsPacketCodec.buildBlockedDnsResponse(
                    request = parsed,
                    useZeroIp = useZeroIpResponse,
                )
                synchronized(writeLock) {
                    try {
                        output.write(responsePacket)
                    } catch (_: Exception) {
                    }
                }
                val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                repository.recordDnsQuery(parsed.queryDomain, evaluation, latencyMs)
            } else {
                serviceScope.launch {
                    val upstreamBytes = forwardToUpstreamDns(parsed.dnsPayload, upstreamDnsAddress)
                    if (upstreamBytes != null) {
                        val responsePacket = DnsPacketCodec.wrapDnsInIpUdp(parsed, upstreamBytes)
                        synchronized(writeLock) {
                            try {
                                output.write(responsePacket)
                            } catch (_: Exception) {
                            }
                        }
                    }
                    val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                    repository.recordDnsQuery(parsed.queryDomain, evaluation, latencyMs)
                }
            }
        }
    }

    private fun forwardToUpstreamDns(queryBytes: ByteArray, upstreamIp: String): ByteArray? {
        return try {
            DatagramSocket().use { socket ->
                protect(socket)
                socket.soTimeout = 3000
                val address = InetAddress.getByName(upstreamIp)
                val outPacket = DatagramPacket(queryBytes, queryBytes.size, address, 53)
                socket.send(outPacket)

                val respBuf = ByteArray(4096)
                val inPacket = DatagramPacket(respBuf, respBuf.size)
                socket.receive(inPacket)
                respBuf.copyOfRange(0, inPacket.length)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun stopVpn() {
        VpnStatusHolder.setRunning(false)
        packetJob?.cancel()
        packetJob = null
        try {
            tunInterface?.close()
        } catch (_: Exception) {
        }
        tunInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        VpnStatusHolder.setRunning(false)
        packetJob?.cancel()
        try {
            tunInterface?.close()
        } catch (_: Exception) {
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "ShieldAway Protection",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = getString(R.string.vpn_service_description)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ShieldVpnService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield_notification)
            .setContentTitle("ShieldAway Protection Active")
            .setContentText("Filtering ads & trackers via AdAway rules")
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, "Pause Shield", stopIntent)
            .build()
    }

    companion object {
        const val ACTION_START = "com.example.vpn.START"
        const val ACTION_STOP = "com.example.vpn.STOP"
        private const val CHANNEL_ID = "shieldaway_vpn_channel"
        private const val NOTIFICATION_ID = 1042
        private const val VPN_ADDRESS = "10.111.222.1"
        private const val VPN_DNS_SERVER = "10.111.222.2"
    }
}
