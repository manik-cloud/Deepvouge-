package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CityIntelligence(
    val cityName: String,
    val country: String,
    val summary: String,
    val intelligenceDepth: Double,
    val sentimentScore: Int,
    val safetyGrade: String,
    val crowdLevel: String,
    val authenticityScore: Int,
    val popularityScore: Int,
    val travelConfidenceScore: Int,
    val hiddenGems: List<HiddenGem>,
    val restaurants: List<RestaurantInsight>,
    val hotels: List<HotelInsight>,
    val scamsAndSafety: List<ScamAlert>,
    val youtubeInsights: List<YoutubeVideoInsight>,
    val itineraries: List<TripPlan>,
    val localEtiquette: String,
    val weatherIntelligence: String,
    val localTransportation: String,
    val story: String
)

@JsonClass(generateAdapter = true)
data class HiddenGem(
    val name: String,
    val type: String,
    val details: String,
    val lat: Double,
    val lng: Double,
    val rating: Double,
    val proTip: String
)

@JsonClass(generateAdapter = true)
data class RestaurantInsight(
    val name: String,
    val style: String,
    val signatureDish: String,
    val details: String,
    val lat: Double,
    val lng: Double,
    val avgCost: String,
    val rating: Double
)

@JsonClass(generateAdapter = true)
data class HotelInsight(
    val name: String,
    val type: String,
    val priceCategory: String, // "Budget", "Smart Comfort", "Luxury"
    val avgPricePerNight: String,
    val details: String,
    val lat: Double,
    val lng: Double,
    val rating: Double,
    val highlights: String
)

@JsonClass(generateAdapter = true)
data class ScamAlert(
    val title: String,
    val scamType: String, // "Scam", "Unsafe Area", "Behavioral"
    val details: String,
    val preventiveTip: String
)

@JsonClass(generateAdapter = true)
data class YoutubeVideoInsight(
    val creatorName: String,
    val videoTitle: String,
    val keyExtraction: String,
    val mentionedPlace: String,
    val confidenceScore: Int,
    val sentiment: String
)

@JsonClass(generateAdapter = true)
data class TripPlan(
    val planType: String, // "Budget Friendly", "Smart Comfort", "Luxury Elite"
    val totalCostEstimate: String,
    val days: List<TripDay>
)

@JsonClass(generateAdapter = true)
data class TripDay(
    val dayNumber: Int,
    val title: String,
    val activities: List<TripActivity>
)

@JsonClass(generateAdapter = true)
data class TripActivity(
    val time: String, // "Morning", "Afternoon", "Evening"
    val activityName: String,
    val description: String,
    val locationName: String,
    val estimatedCost: String,
    val transportation: String
)
