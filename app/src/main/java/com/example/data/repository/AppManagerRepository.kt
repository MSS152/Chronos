package com.example.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.example.data.local.AppDatabase
import com.example.data.local.AppLimitEntity
import com.example.model.AppCategory
import com.example.model.AppLimitItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar

class AppManagerRepository(
    private val context: Context,
    private val database: AppDatabase
) {
    private val appLimitDao = database.appLimitDao()

    val allApps: Flow<List<AppLimitItem>> = appLimitDao.getAllApps().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun initializeDefaultAppsIfNeeded() = withContext(Dispatchers.IO) {
        val count = appLimitDao.getAppCount()
        if (count == 0) {
            val defaultApps = listOf(
                AppLimitEntity(
                    packageName = "com.instagram.android",
                    appName = "Instagram",
                    category = AppCategory.SOCIAL.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 24,
                    colorHex = 0xFFE1306C,
                    iconKey = "instagram"
                ),
                AppLimitEntity(
                    packageName = "com.zhiliaoapp.musically",
                    appName = "TikTok",
                    category = AppCategory.SOCIAL.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 32, // Exceeded -> Hidden
                    colorHex = 0xFF111827,
                    iconKey = "tiktok"
                ),
                AppLimitEntity(
                    packageName = "com.google.android.youtube",
                    appName = "YouTube",
                    category = AppCategory.ENTERTAINMENT.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 18,
                    colorHex = 0xFFFF0000,
                    iconKey = "youtube"
                ),
                AppLimitEntity(
                    packageName = "com.reddit.frontpage",
                    appName = "Reddit",
                    category = AppCategory.SOCIAL.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 30, // Exceeded -> Hidden
                    colorHex = 0xFFFF4500,
                    iconKey = "reddit"
                ),
                AppLimitEntity(
                    packageName = "com.netflix.mediaclient",
                    appName = "Netflix",
                    category = AppCategory.ENTERTAINMENT.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 15,
                    colorHex = 0xFFE50914,
                    iconKey = "netflix"
                ),
                AppLimitEntity(
                    packageName = "com.twitter.android",
                    appName = "X (Twitter)",
                    category = AppCategory.SOCIAL.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 28, // Near threshold warning
                    colorHex = 0xFF1E293B,
                    iconKey = "twitter"
                ),
                AppLimitEntity(
                    packageName = "com.android.chrome",
                    appName = "Chrome Browser",
                    category = AppCategory.UTILITY.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 9,
                    colorHex = 0xFF2563EB,
                    iconKey = "chrome"
                ),
                AppLimitEntity(
                    packageName = "com.discord",
                    appName = "Discord",
                    category = AppCategory.SOCIAL.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 12,
                    colorHex = 0xFF5865F2,
                    iconKey = "discord"
                ),
                AppLimitEntity(
                    packageName = "com.spotify.music",
                    appName = "Spotify",
                    category = AppCategory.ENTERTAINMENT.displayName,
                    timeLimitMinutes = 45,
                    usedTimeMinutes = 20,
                    colorHex = 0xFF10B981,
                    iconKey = "spotify"
                ),
                AppLimitEntity(
                    packageName = "com.duolingo",
                    appName = "Duolingo",
                    category = AppCategory.PRODUCTIVITY.displayName,
                    timeLimitMinutes = 30,
                    usedTimeMinutes = 10,
                    colorHex = 0xFF22C55E,
                    iconKey = "duolingo"
                )
            )
            appLimitDao.insertApps(defaultApps)
        }
    }

    suspend fun updateThreshold(packageName: String, newLimitMinutes: Int) = withContext(Dispatchers.IO) {
        appLimitDao.updateThreshold(packageName, newLimitMinutes)
    }

    suspend fun addScreenTime(packageName: String, additionalMinutes: Int) = withContext(Dispatchers.IO) {
        val app = appLimitDao.getAppByPackage(packageName) ?: return@withContext
        val newUsed = (app.usedTimeMinutes + additionalMinutes).coerceAtLeast(0)
        appLimitDao.updateUsage(packageName, newUsed, System.currentTimeMillis())
    }

    suspend fun setScreenTime(packageName: String, usedMinutes: Int) = withContext(Dispatchers.IO) {
        appLimitDao.updateUsage(packageName, usedMinutes, System.currentTimeMillis())
    }

    suspend fun resetAppScreenTime(packageName: String) = withContext(Dispatchers.IO) {
        appLimitDao.updateUsage(packageName, 0, System.currentTimeMillis())
    }

    suspend fun resetAllScreenTime() = withContext(Dispatchers.IO) {
        appLimitDao.resetAllDailyUsage()
    }

    suspend fun toggleManualHide(packageName: String, hide: Boolean) = withContext(Dispatchers.IO) {
        appLimitDao.setManualHidden(packageName, hide)
    }

    suspend fun addNewApp(
        appName: String,
        packageName: String,
        category: String,
        timeLimitMinutes: Int,
        colorHex: Long
    ) = withContext(Dispatchers.IO) {
        val entity = AppLimitEntity(
            packageName = packageName,
            appName = appName,
            category = category,
            timeLimitMinutes = timeLimitMinutes,
            usedTimeMinutes = 0,
            colorHex = colorHex,
            iconKey = "custom"
        )
        appLimitDao.insertApp(entity)
    }

    suspend fun deleteApp(packageName: String) = withContext(Dispatchers.IO) {
        appLimitDao.deleteApp(packageName)
    }

    fun hasUsageStatsPermission(): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun hasOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun openOverlaySettings() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:${context.packageName}")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openUsageAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // fallback
        }
    }

    /**
     * Resolves the user-friendly category for an installed package.
     */
    private fun resolveAppCategory(appInfo: ApplicationInfo): String {
        val pkg = appInfo.packageName.lowercase()
        return when {
            pkg.contains("instagram") || pkg.contains("facebook") || pkg.contains("tiktok") ||
                    pkg.contains("twitter") || pkg.contains("whatsapp") || pkg.contains("telegram") ||
                    pkg.contains("snapchat") || pkg.contains("reddit") || pkg.contains("discord") -> {
                AppCategory.SOCIAL.displayName
            }
            pkg.contains("youtube") || pkg.contains("netflix") || pkg.contains("spotify") ||
                    pkg.contains("twitch") || pkg.contains("hulu") || pkg.contains("primevideo") -> {
                AppCategory.ENTERTAINMENT.displayName
            }
            pkg.contains("game") || (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) appInfo.category == ApplicationInfo.CATEGORY_GAME else false) -> {
                AppCategory.GAMES.displayName
            }
            pkg.contains("docs") || pkg.contains("sheets") || pkg.contains("slack") ||
                    pkg.contains("notion") || pkg.contains("trello") || pkg.contains("duolingo") -> {
                AppCategory.PRODUCTIVITY.displayName
            }
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    when (appInfo.category) {
                        ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL.displayName
                        ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> AppCategory.ENTERTAINMENT.displayName
                        ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES.displayName
                        ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY.displayName
                        ApplicationInfo.CATEGORY_MAPS, ApplicationInfo.CATEGORY_NEWS -> AppCategory.UTILITY.displayName
                        else -> AppCategory.UTILITY.displayName
                    }
                } else {
                    AppCategory.UTILITY.displayName
                }
            }
        }
    }

    /**
     * Scans real installed apps on the Android device and registers their actual label,
     * category, and establishes the standard 30m screen time threshold.
     */
    suspend fun scanAndImportInstalledApps(): Int = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        var addedCount = 0
        val entities = mutableListOf<AppLimitEntity>()
        val packageNames = mutableListOf<String>()

        val colors = listOf(0xFF6366F1, 0xFFEC4899, 0xFF14B8A6, 0xFFF59E0B, 0xFF8B5CF6, 0xFF06B6D4)

        for (appInfo in installedApps) {
            // Include launchable applications and filter out this host app
            val isLaunchable = pm.getLaunchIntentForPackage(appInfo.packageName) != null
            val isNotSelf = appInfo.packageName != context.packageName
            if (isLaunchable && isNotSelf) {
                val appLabel = pm.getApplicationLabel(appInfo).toString()
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val color = colors[entities.size % colors.size]
                val category = resolveAppCategory(appInfo)

                packageNames.add(appInfo.packageName)

                entities.add(
                    AppLimitEntity(
                        packageName = appInfo.packageName,
                        appName = appLabel,
                        category = category,
                        timeLimitMinutes = 30, // Standard 30-min threshold
                        usedTimeMinutes = 0,
                        colorHex = color,
                        iconKey = "installed",
                        isSystemApp = isSystem
                    )
                )
                addedCount++
            }
        }
        if (entities.isNotEmpty()) {
            appLimitDao.insertApps(entities)
            appLimitDao.deleteAppsNotInList(packageNames)
        }
        addedCount
    }

    suspend fun syncRealUsageStats(): Boolean = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) return@withContext false
        try {
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return@withContext false

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = calendar.timeInMillis
            val now = System.currentTimeMillis()

            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startOfDay,
                now
            )

            if (stats != null) {
                for (stat in stats) {
                    val minutesUsed = (stat.totalTimeInForeground / (1000 * 60)).toInt()
                    if (minutesUsed > 0) {
                        appLimitDao.updateUsage(stat.packageName, minutesUsed, stat.lastTimeUsed)
                    }
                }
                return@withContext true
            }
        } catch (_: Exception) {
            // ignore
        }
        false
    }
}
