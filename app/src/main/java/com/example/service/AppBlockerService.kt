package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.local.AppDatabase
import kotlinx.coroutines.*

class AppBlockerService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var isOverlayShowing = false
    private var lastBlockedPackage = ""

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundService()
        startMonitoring()
    }

    private fun startForegroundService() {
        val channelId = "app_blocker_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "App Blocker Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Chronos Blocker Active")
            .setContentText("Monitoring app usage limits...")
            .setSmallIcon(android.R.drawable.ic_secure)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }
    }

    private fun startMonitoring() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val database = AppDatabase.getInstance(this).appLimitDao()

        scope.launch {
            while (isActive) {
                if (Settings.canDrawOverlays(this@AppBlockerService)) {
                    val currentApp = getForegroundApp(usageStatsManager)
                    if (currentApp != null && currentApp != packageName) {
                        val appLimitEntity = database.getAppByPackage(currentApp)
                        val appLimit = appLimitEntity?.toDomain()
                        
                        if (appLimit != null) {
                            val realUsedMinutes = getAppRealUsageMinutes(usageStatsManager, currentApp)
                            val isTimeExceeded = realUsedMinutes >= appLimit.timeLimitMinutes || appLimit.isTimeExceeded
                            
                            if (realUsedMinutes > appLimitEntity.usedTimeMinutes) {
                                database.updateUsage(currentApp, realUsedMinutes, System.currentTimeMillis())
                            }
                            
                            if (isTimeExceeded || appLimit.isHidden) {
                                if (!isOverlayShowing || lastBlockedPackage != currentApp) {
                                    withContext(Dispatchers.Main) {
                                        showOverlay(appLimit.appName)
                                    }
                                    lastBlockedPackage = currentApp
                                }
                            } else {
                                if (isOverlayShowing) {
                                    withContext(Dispatchers.Main) {
                                        removeOverlay()
                                    }
                                }
                            }
                        } else {
                            if (isOverlayShowing) {
                                withContext(Dispatchers.Main) {
                                    removeOverlay()
                                }
                            }
                        }
                    } else if (currentApp == packageName) {
                         if (isOverlayShowing) {
                             withContext(Dispatchers.Main) {
                                 removeOverlay()
                             }
                         }
                    }
                }
                delay(1000)
            }
        }
    }

    private fun getAppRealUsageMinutes(usageStatsManager: UsageStatsManager, packageName: String): Int {
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        val now = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startOfDay, now)
        return stats?.find { it.packageName == packageName }?.totalTimeInForeground?.let { (it / (1000 * 60)).toInt() } ?: 0
    }

    private fun getForegroundApp(usageStatsManager: UsageStatsManager): String? {
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 1000 * 60 * 60 // Look at last 1 hour

        var currentApp: String? = null
        val events = usageStatsManager.queryEvents(beginTime, endTime)
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                currentApp = event.packageName
            }
        }
        return currentApp
    }

    private fun showOverlay(appName: String) {
        if (isOverlayShowing) {
            removeOverlay()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.CENTER

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@AppBlockerService)
            setViewTreeSavedStateRegistryOwner(this@AppBlockerService)
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0F172A)), // BentoHeroNavy base
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFFEF4444), // BentoRed
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "$appName is Locked",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "You've reached your limit or overused this app.",
                            color = Color(0xFF94A3B8), // BentoHeroNavyMuted
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                val startMain = Intent(Intent.ACTION_MAIN)
                                startMain.addCategory(Intent.CATEGORY_HOME)
                                startMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                startActivity(startMain)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)) // BentoHeroLavender text color
                        ) {
                            Text("Go Home", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        overlayView = composeView
        windowManager.addView(overlayView, params)
        isOverlayShowing = true
    }

    private fun removeOverlay() {
        overlayView?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        overlayView = null
        isOverlayShowing = false
        lastBlockedPackage = ""
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        job.cancel()
        removeOverlay()
        super.onDestroy()
    }
}
