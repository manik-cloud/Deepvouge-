package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_travel_plans")
data class SavedTravelPlan(
    @PrimaryKey val cityName: String,
    val searchTimestamp: Long,
    val isDownloaded: Boolean = false,
    val intelligenceDepth: Double = 98.4,
    val sentimentScore: Int = 89,
    val safetyGrade: String = "AAA",
    val crowdLevel: String = "Low",
    val summary: String,
    val fullDataJson: String,
    val itinerariesJson: String
)
