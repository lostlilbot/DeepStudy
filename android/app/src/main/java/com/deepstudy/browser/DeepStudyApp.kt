package com.deepstudy.browser

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.deepstudy.browser.data.local.AppDatabase
import com.deepstudy.browser.util.PreferencesManager

class DeepStudyApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var preferencesManager: PreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize database
        database = AppDatabase.getInstance(this)

        // Initialize preferences
        preferencesManager = PreferencesManager(this)

        // Create notification channel for Tor service
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TOR_CHANNEL_ID,
                getString(R.string.tor_notification_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for Tor service status"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val TOR_CHANNEL_ID = "tor_service_channel"

        @Volatile
        private var instance: DeepStudyApp? = null

        fun getInstance(): DeepStudyApp {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }
}
