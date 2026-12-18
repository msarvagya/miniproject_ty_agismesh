package com.ms.agismesh

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.ms.agismesh.service.BleForegroundService
import com.ms.agismesh.ui.navigation.AppNavigation
import com.ms.agismesh.ui.permissions.BlePermissionManager
import com.ms.agismesh.ui.theme.AGISMESHTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // CRITICAL: Required for Hilt to inject ViewModels into AppNavigation
class MainActivity : ComponentActivity() {
    private lateinit var permissionManager: BlePermissionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionManager = BlePermissionManager(this)

        // Register launchers (MUST be called before onStart)
        permissionManager.registerLaunchers(
            onPermissionsGranted = {
                // Ignite the background radio service once hardware access is secured
                startBleService()
            },
            onPermissionDenied = {
                // Handle permission denial or guide user to app settings
            }
        )

        // Trigger check on launch
        permissionManager.checkAndRequestPermissions()

        enableEdgeToEdge()

        setContent {
            AGISMESHTheme {
                AppNavigation()
            }
        }
    }

    private fun startBleService() {
        val serviceIntent = Intent(this, BleForegroundService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }
}