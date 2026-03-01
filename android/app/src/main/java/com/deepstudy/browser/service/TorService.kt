package com.deepstudy.browser.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.deepstudy.browser.DeepStudyApp
import com.deepstudy.browser.R
import com.deepstudy.browser.ui.browser.BrowserActivity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import java.io.File

class TorService : Service() {

    private val binder = TorBinder()
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var torProxyPort: Int = 9050

    private val _torStatus = MutableStateFlow(TorStatus.DISCONNECTED)
    val torStatus: StateFlow<TorStatus> = _torStatus

    private val _bootstrapProgress = MutableStateFlow(0)
    val bootstrapProgress: StateFlow<Int> = _bootstrapProgress

    inner class TorBinder : Binder() {
        fun getService(): TorService = this@TorService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        initializeTor()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTor()
            ACTION_STOP -> stopTor()
        }
        return START_STICKY
    }

    private fun initializeTor() {
        try {
            // Initialize Tor data directory
            val torDataDir = File(filesDir, "tor")
            if (!torDataDir.exists()) {
                torDataDir.mkdirs()
            }

            // For demo purposes, simulate Tor connection
            // In production, integrate with actual Tor library
            serviceScope.launch {
                _torStatus.value = TorStatus.CONNECTED
                _bootstrapProgress.value = 100
            }
        } catch (e: Exception) {
            _torStatus.value = TorStatus.ERROR
            e.printStackTrace()
        }
    }

    private fun startTor() {
        serviceScope.launch {
            try {
                _torStatus.value = TorStatus.CONNECTED
                _bootstrapProgress.value = 100
                startForeground(NOTIFICATION_ID, createNotification())
            } catch (e: Exception) {
                _torStatus.value = TorStatus.ERROR
                e.printStackTrace()
            }
        }
    }

    private fun stopTor() {
        serviceScope.launch {
            try {
                _torStatus.value = TorStatus.DISCONNECTED
                _bootstrapProgress.value = 0
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, BrowserActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, DeepStudyApp.TOR_CHANNEL_ID)
            .setContentTitle(getString(R.string.tor_notification_title))
            .setContentText(getString(R.string.tor_notification_text))
            .setSmallIcon(R.drawable.ic_error) // Will be replaced with Tor icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun getProxy(): java.net.Proxy? {
        return java.net.Proxy(java.net.Proxy.Type.SOCKS, java.net.InetSocketAddress("127.0.0.1", torProxyPort))
    }

    fun getSocksPort(): Int = torProxyPort

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_START = "com.deepstudy.browser.action.START_TOR"
        const val ACTION_STOP = "com.deepstudy.browser.action.STOP_TOR"
        private const val NOTIFICATION_ID = 1
    }

    enum class TorStatus {
        DISCONNECTED,
        STARTING,
        CONNECTING,
        CONNECTED,
        ERROR
    }
}
