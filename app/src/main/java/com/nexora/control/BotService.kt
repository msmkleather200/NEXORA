package com.nexora.control

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

/**
 * NEXORA foreground-service foundation.
 * This manages lifecycle and diagnostics only; no bot/runtime is bundled yet.
 */
class BotService : Service() {
    companion object {
        const val ACTION_START = "com.nexora.control.action.START"
        const val ACTION_STOP = "com.nexora.control.action.STOP"
        const val ACTION_LOG = "com.nexora.control.action.LOG"
        const val ACTION_STATUS = "com.nexora.control.action.STATUS"
        const val EXTRA_CLAN_ID = "clan_id"
        const val EXTRA_REGION = "region"
        private const val CHANNEL_ID = "nexora_engine"
        private const val NOTIFICATION_ID = 4101
        private const val PREFS = "nexora_control"
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private var started = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        appendLog("NEXORA service process created.")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                emitStatus("STOPPED")
                appendLog("Stop requested by user.")
                stopEngine()
            }
            ACTION_START -> {
                val clan = intent.getStringExtra(EXTRA_CLAN_ID)?.trim().orEmpty()
                val region = intent.getStringExtra(EXTRA_REGION)?.trim().orEmpty()
                if (clan.isEmpty() || !clan.all(Char::isDigit)) {
                    appendLog("START rejected: Clan ID must contain digits only.")
                    emitStatus("INVALID INPUT")
                    stopSelfResult(startId)
                    return START_NOT_STICKY
                }
                if (!started) startEngine(clan, region, startId)
            }
            else -> {
                appendLog("Service received no valid action; not restarting.")
                stopSelfResult(startId)
            }
        }
        return START_NOT_STICKY
    }

    private fun startEngine(clan: String, region: String, startId: Int) {
        try {
            startForeground(NOTIFICATION_ID, buildNotification("Service ready — engine not connected"))
            started = true
            acquireWakeLock()
            appendLog("Service started for Clan ID $clan, region $region.")
            if (!Python.isStarted()) {
                Python.start(AndroidPlatform(this))
            }
            val runtime = Python.getInstance().getModule("nexora_runtime")
                .callAttr("runtime_status")
            val pythonVersion = runtime.callAttr("get", "python_version").toString()
            val engineState = runtime.callAttr("get", "engine").toString()
            appendLog("Embedded Python runtime ready: Python $pythonVersion.")
            appendLog("Bot engine state: $engineState.")
            emitStatus("PYTHON READY • BOT ENGINE NOT CONNECTED")
            // Python runtime is initialized; the legacy bot payload/bridge is not connected.
        } catch (error: Throwable) {
            started = false
            appendLog("SERVICE START ERROR: ${error.javaClass.simpleName}: ${error.message}")
            emitStatus("SERVICE ERROR")
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelfResult(startId)
        }
    }

    private fun stopEngine() {
        started = false
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun acquireWakeLock() {
        try {
            val power = getSystemService(POWER_SERVICE) as PowerManager
            if (wakeLock == null) {
                wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:nexora-engine")
                    .apply { setReferenceCounted(false) }
            }
            if (wakeLock?.isHeld != true) wakeLock?.acquire(6L * 60L * 60L * 1000L)
            appendLog("Partial CPU WakeLock acquired (maximum 6 hours).")
        } catch (error: Throwable) {
            appendLog("WakeLock unavailable: ${error.javaClass.simpleName}")
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Throwable) {
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        appendLog("App removed from Recent Apps; stopping service as configured.")
        emitStatus("STOPPED")
        stopEngine()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        releaseWakeLock()
        appendLog("NEXORA service destroyed.")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "NEXORA engine service", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(message: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("NEXORA CONTROL")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .build()
    }

    private fun appendLog(line: String) {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val old = prefs.getString("engine_logs", "").orEmpty()
        val updated = (old + if (old.isEmpty()) line else "\n$line").takeLast(24000)
        prefs.edit().putString("engine_logs", updated).apply()
        val event = Intent(ACTION_LOG).setPackage(packageName).putExtra("line", line)
        sendBroadcast(event)
    }

    private fun emitStatus(status: String) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("engine_status", status).apply()
        sendBroadcast(Intent(ACTION_STATUS).setPackage(packageName).putExtra("status", status))
    }
}
