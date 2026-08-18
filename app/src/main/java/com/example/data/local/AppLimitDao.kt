package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLimitDao {
    @Query("SELECT * FROM app_limits ORDER BY usedTimeMinutes DESC, appName ASC")
    fun getAllApps(): Flow<List<AppLimitEntity>>

    @Query("SELECT * FROM app_limits WHERE packageName = :packageName LIMIT 1")
    suspend fun getAppByPackage(packageName: String): AppLimitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppLimitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppLimitEntity)

    @Update
    suspend fun updateApp(app: AppLimitEntity)

    @Query("UPDATE app_limits SET timeLimitMinutes = :newLimitMinutes, isManuallyHidden = 0 WHERE packageName = :packageName")
    suspend fun updateThreshold(packageName: String, newLimitMinutes: Int)

    @Query("UPDATE app_limits SET usedTimeMinutes = :usedMinutes, lastUsedTimestamp = :timestamp WHERE packageName = :packageName")
    suspend fun updateUsage(packageName: String, usedMinutes: Int, timestamp: Long)

    @Query("UPDATE app_limits SET usedTimeMinutes = 0")
    suspend fun resetAllDailyUsage()

    @Query("UPDATE app_limits SET isManuallyHidden = :hidden WHERE packageName = :packageName")
    suspend fun setManualHidden(packageName: String, hidden: Boolean)

    @Query("DELETE FROM app_limits WHERE packageName = :packageName")
    suspend fun deleteApp(packageName: String)

    @Query("DELETE FROM app_limits WHERE packageName NOT IN (:packageNames)")
    suspend fun deleteAppsNotInList(packageNames: List<String>)

    @Query("SELECT COUNT(*) FROM app_limits")
    suspend fun getAppCount(): Int
}
