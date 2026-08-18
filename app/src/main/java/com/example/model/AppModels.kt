package com.example.model

enum class TaskPriority(val label: String, val colorHex: Long) {
    LOW("Low", 0xFF10B981),
    MEDIUM("Medium", 0xFFF59E0B),
    HIGH("High", 0xFFF97316),
    URGENT("Urgent", 0xFFEF4444)
}

enum class AppCategory(val displayName: String) {
    ALL("All"),
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    GAMES("Games"),
    PRODUCTIVITY("Productivity"),
    UTILITY("Utility")
}

data class AppLimitItem(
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
    val isTimeExceeded: Boolean
        get() = usedTimeMinutes >= timeLimitMinutes

    val isHidden: Boolean
        get() = isTimeExceeded || isManuallyHidden

    val remainingMinutes: Int
        get() = (timeLimitMinutes - usedTimeMinutes).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (timeLimitMinutes > 0) {
            (usedTimeMinutes.toFloat() / timeLimitMinutes.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val isWarningThreshold: Boolean
        get() = progressFraction >= 0.8f && !isTimeExceeded
}

data class TodoTaskItem(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: String = "Personal",
    val isCompleted: Boolean = false,
    val dueDateMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null,
    val estimatedMinutes: Int = 20
)

data class ProductivityStats(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val totalLimitMinutes: Int = 0,
    val totalUsedMinutes: Int = 0,
    val hiddenAppsCount: Int = 0,
    val activeAppsCount: Int = 0
) {
    val taskCompletionRate: Float
        get() = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks) else 0f

    val screenTimeSavedMinutes: Int
        get() = (totalLimitMinutes - totalUsedMinutes).coerceAtLeast(0)

    val screenTimeUsedRatio: Float
        get() = if (totalLimitMinutes > 0) (totalUsedMinutes.toFloat() / totalLimitMinutes.toFloat()) else 0f

    val productivityScore: Int
        get() {
            val taskScore = (taskCompletionRate * 60).toInt()
            val timeControlScore = if (totalLimitMinutes > 0) {
                val usageRatio = totalUsedMinutes.toFloat() / totalLimitMinutes.toFloat()
                if (usageRatio <= 1.0f) ((1f - usageRatio * 0.5f) * 40).toInt() else 10
            } else 40
            return (taskScore + timeControlScore).coerceIn(0, 100)
        }
}
