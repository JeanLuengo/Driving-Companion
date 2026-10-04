package com.example.drivingcompanion

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Reports only Android prerequisites. It does not discover or connect to an OBD adapter. */
class AndroidObdPrerequisiteGateway(private val context: Context) : ObdGateway {
    @SuppressLint("MissingPermission")
    override fun currentStatus(): ConnectionStatus {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)) {
            return ConnectionStatus.UNAVAILABLE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            return ConnectionStatus.PERMISSION_REQUIRED
        }
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return ConnectionStatus.UNAVAILABLE
        return if (adapter.isEnabled) ConnectionStatus.READY else ConnectionStatus.LIMITED
    }
}
