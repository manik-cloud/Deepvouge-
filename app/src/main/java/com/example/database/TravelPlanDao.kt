package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelPlanDao {
    @Query("SELECT * FROM saved_travel_plans WHERE cityName = :cityName LIMIT 1")
    fun getTravelPlanFlow(cityName: String): Flow<SavedTravelPlan?>

    @Query("SELECT * FROM saved_travel_plans WHERE cityName = :cityName LIMIT 1")
    suspend fun getTravelPlan(cityName: String): SavedTravelPlan?

    @Query("SELECT * FROM saved_travel_plans ORDER BY searchTimestamp DESC")
    fun getAllTravelPlansFlow(): Flow<List<SavedTravelPlan>>

    @Query("SELECT * FROM saved_travel_plans WHERE isDownloaded = 1 ORDER BY searchTimestamp DESC")
    fun getDownloadedPlansFlow(): Flow<List<SavedTravelPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTravelPlan(plan: SavedTravelPlan)

    @Query("UPDATE saved_travel_plans SET isDownloaded = :isDownloaded WHERE cityName = :cityName")
    suspend fun updateDownloadStatus(cityName: String, isDownloaded: Boolean)

    @Query("DELETE FROM saved_travel_plans WHERE cityName = :cityName")
    suspend fun deletePlan(cityName: String)
}
