package com.research.agent

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

/**
 * RemoteAgentService: The heart of the agent.
 * Must be a Foreground Service to ensure user visibility at all times.
 */
class RemoteAgentService : Service() {

    private val CHANNEL_ID = "ResearchAgentChannel"
    private val NOTIFICATION_ID = 1337

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        
        if (action == "STOP_AGENT") {
            stopSelf()
            return START_NOT_STICKY
        }

        // Initialize as Foreground immediately
        val notification = buildNotification("Agent Active: Waiting for tasks...")
        startForeground(NOTIFICATION_ID, notification)

        Log.d("ResearchAgent", "Service started and visible as foreground.")
        
        // TODO: Initialize WebSocket connection to Control Server
        
        return START_STICKY
    }

    private fun buildNotification(status: String): Notification {
        val stopIntent = Intent(this, RemoteAgentService::class.java).apply {
            action = "STOP_AGENT"
        }
        val stopPendingIntent = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Remote Security Research Active")
            .setContentText(status)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "STOP & DISCONNECT", stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Research Agent Service Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d("ResearchAgent", "Service destroyed. All diagnostic operations stopped.")
        super.onDestroy()
    }
}
