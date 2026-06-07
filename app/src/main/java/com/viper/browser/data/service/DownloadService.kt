package com.viper.browser.data.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.viper.browser.R

class DownloadService : Service() {

    companion object {
        const val CHANNEL_ID = "viper_download_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.viper.browser.DOWNLOAD_START"
        const val ACTION_PAUSE = "com.viper.browser.DOWNLOAD_PAUSE"
        const val ACTION_CANCEL = "com.viper.browser.DOWNLOAD_CANCEL"
        const val EXTRA_URL = "download_url"
        const val EXTRA_FILENAME = "download_filename"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val url = intent.getStringExtra(EXTRA_URL) ?: return START_NOT_STICKY
                val filename = intent.getStringExtra(EXTRA_FILENAME) ?: "download"
                startForeground(NOTIFICATION_ID, buildNotification(filename, 0))
            }
            ACTION_CANCEL -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(filename: String, progress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Downloading")
            .setContentText(filename)
            .setSmallIcon(R.drawable.ic_download)
            .setProgress(100, progress, progress == 0)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Viper Downloads",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows download progress"
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
