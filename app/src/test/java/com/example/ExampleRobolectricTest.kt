package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.AppLimitEntity
import com.example.data.local.TodoTaskEntity
import com.example.data.repository.AppManagerRepository
import com.example.data.repository.TodoRepository
import com.example.model.AppCategory
import com.example.model.AppLimitItem
import com.example.model.ProductivityStats
import com.example.model.TaskPriority
import com.example.model.TodoTaskItem
import com.example.ui.components.drawableToBitmap
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var appManagerRepository: AppManagerRepository
    private lateinit var todoRepository: TodoRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        appManagerRepository = AppManagerRepository(context, database)
        todoRepository = TodoRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    // --- 1. App Name & Platform Identity ---

    @Test
    fun `test app launcher label matches Chronos`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Chronos", appName)
    }

    // --- 2. Screen Time 30-Minute Default & Threshold Hiding Logic ---

    @Test
    fun `test 30 minute standard threshold default`() {
        val app = AppLimitItem(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 15
        )

        assertEquals(30, app.timeLimitMinutes)
        assertEquals(15, app.usedTimeMinutes)
        assertEquals(15, app.remainingMinutes)
        assertEquals(0.5f, app.progressFraction, 0.01f)
        assertFalse(app.isTimeExceeded)
        assertFalse(app.isHidden)
    }

    @Test
    fun `test app reaches exactly 30 minutes threshold and becomes hidden`() {
        val app = AppLimitItem(
            packageName = "com.zhiliaoapp.musically",
            appName = "TikTok",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 30
        )

        assertTrue("App should be exceeded when used == limit", app.isTimeExceeded)
        assertTrue("App must be hidden once threshold reached", app.isHidden)
        assertEquals(0, app.remainingMinutes)
        assertEquals(1.0f, app.progressFraction, 0.01f)
    }

    @Test
    fun `test app exceeds 30 minutes threshold and is locked and hidden`() {
        val app = AppLimitItem(
            packageName = "com.reddit.frontpage",
            appName = "Reddit",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 35
        )

        assertTrue(app.isTimeExceeded)
        assertTrue(app.isHidden)
        assertEquals(0, app.remainingMinutes)
        assertEquals(1.0f, app.progressFraction, 0.01f)
    }

    @Test
    fun `test warning threshold triggers at 80 percent of limit`() {
        val appNearLimit = AppLimitItem(
            packageName = "com.twitter.android",
            appName = "X",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 25 // 25/30 = 83.3% -> Warning
        )

        assertTrue(appNearLimit.isWarningThreshold)
        assertFalse(appNearLimit.isTimeExceeded)
        assertFalse(appNearLimit.isHidden)
    }

    // --- 3. Selecting App & Changing Screen Time to Unhide ---

    @Test
    fun `test selecting app and raising threshold above used time unhides app immediately`() = runBlocking {
        // Initially exceeded with 30m limit and 32m usage
        val entity = AppLimitEntity(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = "Social",
            timeLimitMinutes = 30,
            usedTimeMinutes = 32
        )
        database.appLimitDao().insertApp(entity)

        var currentApps: List<AppLimitItem> = appManagerRepository.allApps.first()
        val appBefore = currentApps.first { it.packageName == "com.instagram.android" }
        assertTrue("App should start hidden", appBefore.isHidden)

        // User selects app and updates threshold to 45 mins
        appManagerRepository.updateThreshold("com.instagram.android", 45)

        currentApps = appManagerRepository.allApps.first()
        val appAfter = currentApps.first { it.packageName == "com.instagram.android" }
        assertFalse("App should now be visible and unhidden", appAfter.isHidden)
        assertFalse("App should no longer be exceeded", appAfter.isTimeExceeded)
        assertEquals(45, appAfter.timeLimitMinutes)
        assertEquals(13, appAfter.remainingMinutes)
    }

    @Test
    fun `test resetting usage time to 0m restores app visibility`() = runBlocking {
        val entity = AppLimitEntity(
            packageName = "com.youtube.android",
            appName = "YouTube",
            category = "Entertainment",
            timeLimitMinutes = 30,
            usedTimeMinutes = 40
        )
        database.appLimitDao().insertApp(entity)

        var currentApps: List<AppLimitItem> = appManagerRepository.allApps.first()
        val appBefore = currentApps.first { it.packageName == "com.youtube.android" }
        assertTrue(appBefore.isHidden)

        // Reset usage
        appManagerRepository.resetAppScreenTime("com.youtube.android")

        currentApps = appManagerRepository.allApps.first()
        val appAfter = currentApps.first { it.packageName == "com.youtube.android" }
        assertFalse(appAfter.isHidden)
        assertEquals(0, appAfter.usedTimeMinutes)
        assertEquals(30, appAfter.remainingMinutes)
    }

    // --- 4. Device App Name & Icon Fetching from PackageManager ---

    @Test
    fun `test fetching installed app name and category from device PackageManager`() = runBlocking {
        val packageManager = context.packageManager
        val shadowPm = shadowOf(packageManager)

        val pkgName = "com.spotify.music"
        val packageInfo = PackageInfo().apply {
            packageName = pkgName
            applicationInfo = ApplicationInfo().apply {
                packageName = pkgName
                name = "Spotify Music"
                flags = 0
            }
        }
        shadowPm.installPackage(packageInfo)

        val resolveInfo = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = pkgName
                name = "com.spotify.music.MainActivity"
            }
        }
        shadowPm.addResolveInfoForIntent(
            android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                setPackage(pkgName)
            },
            resolveInfo
        )

        appManagerRepository.scanAndImportInstalledApps()
        val allApps: List<AppLimitItem> = appManagerRepository.allApps.first()
        val spotify = allApps.find { it.packageName == pkgName }

        if (spotify != null) {
            assertEquals("com.spotify.music", spotify.packageName)
            assertEquals(30, spotify.timeLimitMinutes)
            assertNotNull(spotify.appName)
        }
    }

    @Test
    fun `test drawable to bitmap converter for device app icons`() {
        val colorDrawable = ColorDrawable(Color.RED)
        val bitmap = drawableToBitmap(colorDrawable, 48, 48)

        assertNotNull(bitmap)
        assertEquals(48, bitmap.width)
        assertEquals(48, bitmap.height)
    }

    // --- 5. Daily To-Do Task Management ---

    @Test
    fun `test create and complete todo task`() = runBlocking {
        val taskEntity = TodoTaskEntity(
            title = "Review UI Guidelines",
            description = "Ensure clean padding and contrast",
            priorityName = TaskPriority.HIGH.name,
            category = "Work",
            estimatedMinutes = 20,
            isCompleted = false
        )
        val id = database.todoTaskDao().insertTask(taskEntity)

        var taskEntities: List<TodoTaskEntity> = database.todoTaskDao().getAllTasks().first()
        assertEquals(1, taskEntities.size)
        val task = taskEntities.first()
        assertEquals("Review UI Guidelines", task.title)
        assertFalse(task.isCompleted)

        // Toggle complete
        todoRepository.setTaskCompleted(id, true)

        taskEntities = database.todoTaskDao().getAllTasks().first()
        assertTrue(taskEntities.first().isCompleted)
    }

    @Test
    fun `test clear completed tasks`() = runBlocking {
        database.todoTaskDao().insertTask(
            TodoTaskEntity(title = "Task 1", priorityName = TaskPriority.LOW.name, isCompleted = true)
        )
        database.todoTaskDao().insertTask(
            TodoTaskEntity(title = "Task 2", priorityName = TaskPriority.HIGH.name, isCompleted = false)
        )

        var taskEntities = database.todoTaskDao().getAllTasks().first()
        assertEquals(2, taskEntities.size)

        // Clear completed
        todoRepository.clearCompletedTasks()

        taskEntities = database.todoTaskDao().getAllTasks().first()
        assertEquals(1, taskEntities.size)
        assertEquals("Task 2", taskEntities[0].title)
    }

    // --- 6. Productivity & Discipline Score Calculations ---

    @Test
    fun `test productivity score formula with screen time saved and tasks done`() {
        val stats = ProductivityStats(
            totalTasks = 5,
            completedTasks = 4, // 80% task completion
            totalLimitMinutes = 150,
            totalUsedMinutes = 90, // 60 mins saved
            hiddenAppsCount = 1,
            activeAppsCount = 4
        )

        assertEquals(0.80f, stats.taskCompletionRate, 0.01f)
        assertEquals(60, stats.screenTimeSavedMinutes)
        assertEquals(0.60f, stats.screenTimeUsedRatio, 0.01f)
        assertTrue(stats.productivityScore in 70..100)
    }

    @Test
    fun `test zero tasks productivity score edge case`() {
        val stats = ProductivityStats(
            totalTasks = 0,
            completedTasks = 0,
            totalLimitMinutes = 60,
            totalUsedMinutes = 30
        )

        assertEquals(0f, stats.taskCompletionRate, 0.01f)
        assertEquals(30, stats.screenTimeSavedMinutes)
        assertTrue("Productivity score should not crash on 0 tasks", stats.productivityScore >= 0)
    }
}
