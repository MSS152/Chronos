#!/bin/bash
cat << 'INNEREOF' > patch.diff
--- app/src/main/java/com/example/service/AppBlockerService.kt
+++ app/src/main/java/com/example/service/AppBlockerService.kt
@@ -11,21 +11,10 @@
 import android.os.Build
 import android.os.IBinder
 import android.provider.Settings
-import android.view.Gravity
-import android.view.View
-import android.view.WindowManager
-import androidx.compose.foundation.background
-import androidx.compose.foundation.layout.*
-import androidx.compose.material.icons.Icons
-import androidx.compose.material.icons.filled.Lock
-import androidx.compose.material3.Button
-import androidx.compose.material3.ButtonDefaults
-import androidx.compose.material3.Icon
-import androidx.compose.material3.Text
-import androidx.compose.ui.Alignment
-import androidx.compose.ui.Modifier
-import androidx.compose.ui.graphics.Color
-import androidx.compose.ui.platform.ComposeView
-import androidx.compose.ui.text.font.FontWeight
-import androidx.compose.ui.unit.dp
-import androidx.compose.ui.unit.sp
 import androidx.core.app.NotificationCompat
 import androidx.lifecycle.Lifecycle
@@ -48,6 +37,4 @@
     private val scope = CoroutineScope(Dispatchers.IO + job)
     
-    private lateinit var windowManager: WindowManager
-    private var overlayView: View? = null
-    private var isOverlayShowing = false
-    private var lastBlockedPackage = ""
+    private var lastNotifiedPackage = ""
 
@@ -73,3 +60,2 @@
         lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
-        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
         startForegroundService()
@@ -109,51 +95,30 @@
         scope.launch {
             while (isActive) {
-                if (Settings.canDrawOverlays(this@AppBlockerService)) {
-                    val currentApp = getForegroundApp(usageStatsManager)
-                    if (currentApp != null && currentApp != packageName) {
-                        // Get the app limit from database
-                        val appLimitEntity = database.getAppByPackage(currentApp)
-                        val appLimit = appLimitEntity?.toDomain()
-                        
-                        if (appLimit != null) {
-                            // Fetch real-time usage for this specific app
-                            val realUsedMinutes = getAppRealUsageMinutes(usageStatsManager, currentApp)
-                            val isTimeExceeded = realUsedMinutes >= appLimit.timeLimitMinutes || appLimit.isTimeExceeded
-                            
-                            // Update database if it changed
-                            if (realUsedMinutes > appLimitEntity.usedTimeMinutes) {
-                                database.updateUsage(currentApp, realUsedMinutes, System.currentTimeMillis())
-                            }
-                            
-                            if (isTimeExceeded || appLimit.isHidden) {
-                                // Block it
-                                if (!isOverlayShowing || lastBlockedPackage != currentApp) {
-                                    withContext(Dispatchers.Main) {
-                                        showOverlay(appLimit.appName, appLimit.isHidden)
-                                    }
-                                    lastBlockedPackage = currentApp
-                                }
-                            } else {
-                                // Unblock
-                                if (isOverlayShowing) {
-                                    withContext(Dispatchers.Main) {
-                                        removeOverlay()
-                                    }
-                                }
-                            }
-                        } else {
-                            // App not tracked or unblock
-                            if (isOverlayShowing) {
-                                withContext(Dispatchers.Main) {
-                                    removeOverlay()
-                                }
-                            }
+                val currentApp = getForegroundApp(usageStatsManager)
+                if (currentApp != null && currentApp != packageName) {
+                    val appLimitEntity = database.getAppByPackage(currentApp)
+                    val appLimit = appLimitEntity?.toDomain()
+                    
+                    if (appLimit != null) {
+                        val realUsedMinutes = getAppRealUsageMinutes(usageStatsManager, currentApp)
+                        val isTimeExceeded = realUsedMinutes >= appLimit.timeLimitMinutes || appLimit.isTimeExceeded
+                        
+                        if (realUsedMinutes > appLimitEntity.usedTimeMinutes) {
+                            database.updateUsage(currentApp, realUsedMinutes, System.currentTimeMillis())
                         }
-                    } else if (currentApp == packageName) {
-                         // Unblock if in our own app
-                         if (isOverlayShowing) {
-                             withContext(Dispatchers.Main) {
-                                 removeOverlay()
-                             }
-                         }
+                        
+                        if (isTimeExceeded || appLimit.isHidden) { // isHidden now means Overused
+                            if (lastNotifiedPackage != currentApp) {
+                                showOverusedNotification(appLimit.appName)
+                                lastNotifiedPackage = currentApp
+                            }
+                        } else {
+                            if (lastNotifiedPackage == currentApp) {
+                                lastNotifiedPackage = ""
+                            }
+                        }
+                    } else {
+                        if (lastNotifiedPackage == currentApp) {
+                            lastNotifiedPackage = ""
+                        }
                     }
+                } else if (currentApp == packageName) {
+                     lastNotifiedPackage = ""
                 }
@@ -194,76 +159,15 @@
 
-    private fun showOverlay(appName: String, isHidden: Boolean) {
-        if (isOverlayShowing) {
-            removeOverlay()
-        }
-
-        val params = WindowManager.LayoutParams(
-            WindowManager.LayoutParams.MATCH_PARENT,
-            WindowManager.LayoutParams.MATCH_PARENT,
-            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
-            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
-            PixelFormat.TRANSLUCENT
-        )
-        params.gravity = Gravity.CENTER
-
-        val composeView = ComposeView(this).apply {
-            setViewTreeLifecycleOwner(this@AppBlockerService)
-            setViewTreeSavedStateRegistryOwner(this@AppBlockerService)
-            setContent {
-                Box(
-                    modifier = Modifier
-                        .fillMaxSize()
-                        .background(Color(0xFF0F172A)), // BentoHeroNavy base
-                    contentAlignment = Alignment.Center
-                ) {
-                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
-                        Icon(
-                            imageVector = Icons.Default.Lock,
-                            contentDescription = "Locked",
-                            tint = Color(0xFFEF4444), // BentoRed
-                            modifier = Modifier.size(80.dp)
-                        )
-                        Spacer(modifier = Modifier.height(24.dp))
-                        Text(
-                            text = "$appName is Locked",
-                            color = Color.White,
-                            fontSize = 28.sp,
-                            fontWeight = FontWeight.Bold
-                        )
-                        Spacer(modifier = Modifier.height(8.dp))
-                        Text(
-                            text = if (isHidden) "This app is hidden in your Chronos Vault." else "You've exceeded your daily time limit.",
-                            color = Color(0xFF94A3B8), // BentoHeroNavyMuted
-                            fontSize = 16.sp
-                        )
-                        Spacer(modifier = Modifier.height(32.dp))
-                        Button(
-                            onClick = {
-                                val startMain = Intent(Intent.ACTION_MAIN)
-                                startMain.addCategory(Intent.CATEGORY_HOME)
-                                startMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
-                                startActivity(startMain)
-                            },
-                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)) // BentoHeroLavender text color
-                        ) {
-                            Text("Go Home", fontWeight = FontWeight.Bold)
-                        }
-                    }
-                }
-            }
-        }
-
-        overlayView = composeView
-        windowManager.addView(overlayView, params)
-        isOverlayShowing = true
-    }
-
-    private fun removeOverlay() {
-        overlayView?.let {
-            if (it.isAttachedToWindow) {
-                windowManager.removeView(it)
-            }
-        }
-        overlayView = null
-        isOverlayShowing = false
-        lastBlockedPackage = ""
+    private fun showOverusedNotification(appName: String) {
+        val manager = getSystemService(NotificationManager::class.java)
+        val notification: android.app.Notification = NotificationCompat.Builder(this, "app_blocker_channel")
+            .setContentTitle("App Overused")
+            .setContentText("You have exceeded the time limit for $appName.")
+            .setSmallIcon(android.R.drawable.ic_secure)
+            .setPriority(NotificationCompat.PRIORITY_HIGH)
+            .build()
+        manager.notify(appName.hashCode(), notification)
     }
 
@@ -275,3 +179,2 @@
         job.cancel()
-        removeOverlay()
         super.onDestroy()
INNEREOF
patch -p0 < patch.diff
