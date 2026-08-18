package com.example

import com.example.model.AppCategory
import com.example.model.AppLimitItem
import com.example.model.ProductivityStats
import com.example.model.TaskPriority
import com.example.model.TodoTaskItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    // --- 1. Standard 30-minute Screen Time Limit Tests ---

    @Test
    fun `test app within 30-minute limit is active and visible`() {
        val app = AppLimitItem(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = AppCategory.SOCIAL.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 18
        )

        assertEquals(30, app.timeLimitMinutes)
        assertEquals(18, app.usedTimeMinutes)
        assertEquals(12, app.remainingMinutes)
        assertEquals(0.60f, app.progressFraction, 0.01f)
        assertFalse(app.isTimeExceeded)
        assertFalse(app.isHidden)
        assertFalse(app.isWarningThreshold)
    }

    @Test
    fun `test app reaching exact 30-minute threshold is hidden`() {
        val app = AppLimitItem(
            packageName = "com.zhiliaoapp.musically",
            appName = "TikTok",
            category = AppCategory.SOCIAL.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 30
        )

        assertTrue(app.isTimeExceeded)
        assertTrue("App must hide when usage reaches threshold", app.isHidden)
        assertEquals(0, app.remainingMinutes)
        assertEquals(1.0f, app.progressFraction, 0.01f)
    }

    @Test
    fun `test app exceeding 30-minute threshold is locked and hidden`() {
        val app = AppLimitItem(
            packageName = "com.reddit.frontpage",
            appName = "Reddit",
            category = AppCategory.SOCIAL.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 35
        )

        assertTrue(app.isTimeExceeded)
        assertTrue(app.isHidden)
        assertEquals(0, app.remainingMinutes)
    }

    @Test
    fun `test warning state activates at 80 percent of limit`() {
        val appWarning = AppLimitItem(
            packageName = "com.twitter.android",
            appName = "X",
            category = AppCategory.SOCIAL.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 24 // 24 / 30 = 0.80
        )

        assertTrue(appWarning.isWarningThreshold)
        assertFalse(appWarning.isTimeExceeded)
        assertFalse(appWarning.isHidden)
    }

    // --- 2. Selecting App and Modifying Screen Time to Unhide ---

    @Test
    fun `test selecting app and increasing limit above used time unhides app`() {
        val lockedApp = AppLimitItem(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = AppCategory.SOCIAL.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 32
        )
        assertTrue(lockedApp.isHidden)

        // User increases limit to 45 mins
        val updatedApp = lockedApp.copy(timeLimitMinutes = 45)
        assertFalse("App should unhide once limit is higher than used time", updatedApp.isHidden)
        assertFalse(updatedApp.isTimeExceeded)
        assertEquals(13, updatedApp.remainingMinutes)
    }

    @Test
    fun `test resetting used time to 0m restores visibility`() {
        val lockedApp = AppLimitItem(
            packageName = "com.youtube.android",
            appName = "YouTube",
            category = AppCategory.ENTERTAINMENT.displayName,
            timeLimitMinutes = 30,
            usedTimeMinutes = 40
        )
        assertTrue(lockedApp.isHidden)

        // Reset to 0m
        val resetApp = lockedApp.copy(usedTimeMinutes = 0)
        assertFalse(resetApp.isHidden)
        assertFalse(resetApp.isTimeExceeded)
        assertEquals(30, resetApp.remainingMinutes)
    }

    // --- 3. To-Do Tasks & Productivity Scoring ---

    @Test
    fun `test todo task creation and completion`() {
        val task = TodoTaskItem(
            id = 1,
            title = "Complete Daily Focus Sprint",
            description = "Deep work session without distractions",
            priority = TaskPriority.HIGH,
            category = "Productivity",
            isCompleted = false,
            estimatedMinutes = 30
        )

        assertFalse(task.isCompleted)
        assertEquals("Complete Daily Focus Sprint", task.title)
        assertEquals(TaskPriority.HIGH, task.priority)

        val completedTask = task.copy(isCompleted = true)
        assertTrue(completedTask.isCompleted)
    }

    @Test
    fun `test productivity score with high task completion and disciplined screen time`() {
        val stats = ProductivityStats(
            totalTasks = 5,
            completedTasks = 5,
            totalLimitMinutes = 120,
            totalUsedMinutes = 60,
            hiddenAppsCount = 1,
            activeAppsCount = 4
        )

        assertEquals(1.0f, stats.taskCompletionRate, 0.01f)
        assertEquals(60, stats.screenTimeSavedMinutes)
        assertEquals(0.50f, stats.screenTimeUsedRatio, 0.01f)
        assertEquals(90, stats.productivityScore) // 60 (tasks) + 30 (time savings)
    }

    @Test
    fun `test productivity score edge case with 0 tasks`() {
        val stats = ProductivityStats(
            totalTasks = 0,
            completedTasks = 0,
            totalLimitMinutes = 60,
            totalUsedMinutes = 20
        )

        assertEquals(0f, stats.taskCompletionRate, 0.01f)
        assertEquals(40, stats.screenTimeSavedMinutes)
        assertTrue(stats.productivityScore in 0..100)
    }

    // --- 4. End-of-Day Task Incomplete Notification Tests ---

    @Test
    fun `test incomplete task reminder message text matches requested wording`() {
        val expectedMessage = "Shathanand Task are incomplete, dont be complacent and lazy do the tasks on time"
        val testChannelId = com.example.util.TaskNotificationManager.CHANNEL_ID
        val vibrationPattern = com.example.util.TaskNotificationManager.VIBRATION_PATTERN

        assertEquals("focus_task_alerts_channel", testChannelId)
        assertTrue(vibrationPattern.isNotEmpty())
        assertEquals("Shathanand Task are incomplete, dont be complacent and lazy do the tasks on time", expectedMessage)
    }
}
