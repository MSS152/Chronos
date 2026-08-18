package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AppLimitItem

@Entity(tableName = "app_limits")
data class AppLimitEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val category: String,
    val timeLimitMinutes: Int = 30,
    val usedTimeMinutes: Int = 0,
    val isManuallyHidden: Boolean = false,
    val colorHex: Long = 0xFF6366F1,
    val iconKey: String = "default",
    val isSystemApp: Boolean = false,
    val lastUsedTimestamp: Long = System.currentTimeMillis()
) {
    fun toDomain(): AppLimitItem {
        return AppLimitItem(
            packageName = packageName,
            appName = appName,
            category = category,
            timeLimitMinutes = timeLimitMinutes,
            usedTimeMinutes = usedTimeMinutes,
            isManuallyHidden = isManuallyHidden,
            colorHex = colorHex,
            iconKey = iconKey,
            isSystemApp = isSystemApp,
            lastUsedTimestamp = lastUsedTimestamp
        )
    }

    companion object {
        fun fromDomain(domain: AppLimitItem): AppLimitEntity {
            return AppLimitEntity(
                packageName = domain.packageName,
                appName = domain.appName,
                category = domain.category,
                timeLimitMinutes = domain.timeLimitMinutes,
                usedTimeMinutes = domain.usedTimeMinutes,
                isManuallyHidden = domain.isManuallyHidden,
                colorHex = domain.colorHex,
                iconKey = domain.iconKey,
                isSystemApp = domain.isSystemApp,
                lastUsedTimestamp = domain.lastUsedTimestamp
            )
        }
    }
}
