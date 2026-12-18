package com.ms.agismesh.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent

import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ms.agismesh.data.ble.BleServerManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint // Allows Hilt to inject dependencies into this Service
class BleForegroundService : Service() {

    @Inject
    lateinit var bleServerManager: BleServerManager

    private val CHANNEL_ID = "BleMeshServiceChannel"
    private val NOTIFICATION_ID = 1

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AegisMesh Active")
            .setContentText("Maintaining off-grid mesh network connection...")
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        // Binds the service to the notification, preventing OS termination
        startForeground(NOTIFICATION_ID, notification)

        // Ignite the radio server
        bleServerManager.startServer()

        return START_STICKY // Restarts the service automatically if killed by extreme memory pressure
    }

    override fun onDestroy() {
        super.onDestroy()
        bleServerManager.stopServer()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // We are using a started service, not a bound service
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Mesh Network Service",
            NotificationManager.IMPORTANCE_LOW // Prevents sound/vibration on startup
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(serviceChannel)
    }
}