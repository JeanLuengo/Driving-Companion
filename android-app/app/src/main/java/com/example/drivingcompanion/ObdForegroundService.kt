package com.example.drivingcompanion

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Foreground only while a user-selected Bluetooth OBD connection is being used. */
class ObdForegroundService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val runtime get() = (application as DrivingCompanionApplication).runtime
    private val notificationManager get() = getSystemService(NotificationManager::class.java)
    private var statusJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notificationManager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Conexão OBD", NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                val candidateId = intent.getStringExtra(EXTRA_CANDIDATE_ID)
                if (candidateId.isNullOrBlank() || !hasBluetoothPermission()) {
                    runtime.obdController.refreshPairedDevices()
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                try {
                    val notification = notification("Conectando ao adaptador OBD")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
                    } else {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                } catch (_: RuntimeException) {
                    runtime.obdController.reportStartFailure("Não foi possível manter a conexão OBD em primeiro plano")
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                runtime.startSession()
                // Revalidate the selection after service creation or process recreation.
                runtime.obdController.refreshPairedDevices()
                if (runtime.obdController.state.value.status in setOf(
                        ConnectionStatus.PERMISSION_REQUIRED, ConnectionStatus.LIMITED, ConnectionStatus.UNAVAILABLE
                    )
                ) {
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                runtime.obdController.connect(candidateId)
                statusJob?.cancel()
                statusJob = serviceScope.launch {
                    runtime.obdController.state.collect { state ->
                        when (state.status) {
                            ConnectionStatus.CONNECTING -> updateNotification(state.message.take(160))
                            ConnectionStatus.ACTIVE -> updateNotification("OBD conectado · sessão em andamento")
                            else -> stopSelf()
                        }
                    }
                }
            }
            ACTION_END_SESSION -> {
                runtime.stopSession()
                stopSelf(startId)
            }
            else -> stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        statusJob?.cancel()
        // A service must never leave a live Bluetooth socket behind.
        if (runtime.obdController.state.value.status in setOf(ConnectionStatus.ACTIVE, ConnectionStatus.CONNECTING)) {
            runtime.obdController.disconnect()
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun hasBluetoothPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    private fun updateNotification(message: String) {
        runCatching { notificationManager.notify(NOTIFICATION_ID, notification(message)) }
    }

    private fun notification(message: String): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val endSession = PendingIntent.getService(
            this, 1, Intent(this, ObdForegroundService::class.java).setAction(ACTION_END_SESSION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("Driving Companion")
            .setContentText(message)
            .setContentIntent(openApp)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                    "Encerrar sessão", endSession
                ).build()
            )
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "obd_connection"
        private const val NOTIFICATION_ID = 1107
        private const val ACTION_CONNECT = "com.example.drivingcompanion.CONNECT_OBD"
        private const val ACTION_END_SESSION = "com.example.drivingcompanion.END_SESSION"
        private const val EXTRA_CANDIDATE_ID = "candidate_id"

        fun connectIntent(context: Context, candidateId: String): Intent =
            Intent(context, ObdForegroundService::class.java).setAction(ACTION_CONNECT)
                .putExtra(EXTRA_CANDIDATE_ID, candidateId)
    }
}
