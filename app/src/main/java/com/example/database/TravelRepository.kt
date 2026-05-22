package com.example.database

import kotlinx.coroutines.flow.Flow

class TravelRepository(private val travelPlanDao: TravelPlanDao) {
    val allPlans: Flow<List<SavedTravelPlan>> = travelPlanDao.getAllTravelPlansFlow()
    val downloadedPlans: Flow<List<SavedTravelPlan>> = travelPlanDao.getDownloadedPlansFlow()

    fun getPlanFlow(cityName: String): Flow<SavedTravelPlan?> {
        return travelPlanDao.getTravelPlanFlow(cityName)
    }

    suspend fun getPlan(cityName: String): SavedTravelPlan? {
        return travelPlanDao.getTravelPlan(cityName)
    }

    suspend fun insert(plan: SavedTravelPlan) {
        travelPlanDao.insertTravelPlan(plan)
    }

    suspend fun updateDownload(cityName: String, isDownloaded: Boolean) {
        travelPlanDao.updateDownloadStatus(cityName, isDownloaded)
    }

    suspend fun delete(cityName: String) {
        travelPlanDao.deletePlan(cityName)
    }
}
