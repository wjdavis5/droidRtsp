package com.wjdavis5.droidrtsp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat

class RtspService : Service() {
    
    private var wakeLock: PowerManager.WakeLock? = null
    private var rtspServer: RtspServer? = null
    private var port: Int = 8554
    
    enum class Quality {
        LOW, MEDIUM, HIGH
    }
    
    companion object {
        const val ACTION_START = "com.wjdavis5.droidrtsp.START"
        const val ACTION_STOP = "com.wjdavis5.droidrtsp.STOP"
        const val EXTRA_PORT = "port"
        const val EXTRA_CAMERA_ID = "camera_id"
        const val EXTRA_QUALITY = "quality"
        
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "rtsp_service_channel"
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        acquireWakeLock()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                port = intent.getIntExtra(EXTRA_PORT, 8554)
                val cameraId = intent.getStringExtra(EXTRA_CAMERA_ID) ?: "0"
                val qualityOrdinal = intent.getIntExtra(EXTRA_QUALITY, Quality.MEDIUM.ordinal)
                val quality = Quality.values()[qualityOrdinal]
                
                startForeground(NOTIFICATION_ID, createNotification())
                startRtspServer(port, cameraId, quality)
            }
            ACTION_STOP -> {
                stopRtspServer()
                stopForeground(true)
                stopSelf()
            }
        }
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        stopRtspServer()
        releaseWakeLock()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(getString(R.string.service_notification_text, port))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "DroidRtsp::RtspServiceWakeLock"
        )
        wakeLock?.acquire(10*60*60*1000L /*10 hours*/)
    }
    
    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
    }
    
    private fun startRtspServer(port: Int, cameraId: String, quality: Quality) {
        try {
            rtspServer = RtspServer(this, port, cameraId, quality)
            rtspServer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun stopRtspServer() {
        rtspServer?.stop()
        rtspServer = null
    }
}
