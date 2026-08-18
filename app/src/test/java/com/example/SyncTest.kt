package com.example

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.AppManagerRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.flow.first

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.O])
class SyncTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: AppManagerRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AppManagerRepository(context, database)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun testSyncRemovesStaleAppsAndOrdersByUsedTime() = runBlocking {
        repository.initializeDefaultAppsIfNeeded()
        var apps = repository.allApps.first()
        assertNotNull(apps.find { it.packageName == "com.instagram.android" })

        // Now run a mock scan (since we haven't installed anything via PM in this test env, the installed apps list will just have the host app and won't match default apps)
        // We will mock it by inserting some apps and running a query manually.
        // The query deleteAppsNotInList should remove everything not present.
        
        val newPackageNames = listOf("com.google.android.youtube", "com.duolingo")
        database.appLimitDao().deleteAppsNotInList(newPackageNames)

        apps = repository.allApps.first()
        
        // Assert old ones deleted
        assertNull(apps.find { it.packageName == "com.instagram.android" })
        
        // Assert remaining ones kept
        assertNotNull(apps.find { it.packageName == "com.google.android.youtube" })
        assertNotNull(apps.find { it.packageName == "com.duolingo" })

        // Check ordering: YouTube (18 mins) should be before Duolingo (10 mins)
        // Note: TikTok was 32 mins but got deleted.
        val youtubeIndex = apps.indexOfFirst { it.packageName == "com.google.android.youtube" }
        val duolingoIndex = apps.indexOfFirst { it.packageName == "com.duolingo" }

        assert(youtubeIndex < duolingoIndex) { "YouTube should appear before Duolingo because of higher usage" }
    }
}
