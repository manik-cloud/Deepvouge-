package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.CityIntelligence
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini API Request/Response Data Classes ---
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GenerationConfig(
    val responseFormat: ResponseFormat? = null,
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null
)

data class ResponseFormat(
    val type: String, // "APPLICATION_JSON" or "text/plain"
    val responseSchema: Any? = null
)

data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

data class Candidate(
    val content: Content?
)

// --- Retrofit Interface ---
interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent") // Use gemini-2.5-flash as default, or gemini-3.5-flash depending on supported
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshiParser: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshiParser))
        .build()

    private val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun fetchCityIntelligence(cityName: String): CityIntelligence = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isBlank()) {
            throw IllegalStateException("Gemini API key is not configured. Please add your key in the Secrets panel.")
        }

        val prompt = """
            You are "DeepVoyage" - an ultra-premium multi-agent AI travel intelligence crawler and trip planner.
            Deeply analyze the city: "$cityName" across the entire internet.
            Conduct structured synthesis in the roles of these 10 collaborating agents:
            1. Search Agent: Crawl tourist places, viral trends, blog listings.
            2. Research Agent: Dive into local forums, Reddit threads, cultural patterns, and historical archives.
            3. YouTube Intelligence Agent: Discover vlogs and drone clips, extract transcript insights (hidden spots, local comments, pricing, warnings).
            4. Hidden Gems Agent: Pinpoint high-rating locations away from generic lists.
            5. Budget Planner Agent: Outline cheap hostels and backpacking routes.
            6. Luxury Planner Agent: Frame high-end boutique stays and Michelin-star tier activities.
            7. Food Discovery Agent: Highlight street food counters, signature dishes, local cafes.
            8. Safety Detection Agent: Pinpoint unsafe areas, pickpocket hotbeds, common tourist scams.
            9. AI Itinerary Generator: Format exact timings (Morning/Afternoon/Evening) and cost breakdowns.
            10. Map Intelligence Agent: Output precise simulated latitude/longitude coordinates.
            
            Produce a single, comprehensive, highly polished JSON representing the consolidated results.
            
            IMPORTANT: Do not wrap the JSON inside markdown triple backticks (do not use ```json ... ```). Return raw JSON directly.
            
            JSON structure requirements:
            {
               "cityName": "$cityName",
               "country": "Name of Country",
               "summary": "Immersive, poetic 1-sentence descriptor summarizing the city's atmospheric sentiment.",
               "intelligenceDepth": 98.4,
               "sentimentScore": 88,
               "safetyGrade": "AAA" or "AA" or "BB+" etc,
               "crowdLevel": "Low" or "Moderate" or "Busy" or "Critical",
               "authenticityScore": 92,
               "popularityScore": 95,
               "travelConfidenceScore": 91,
               "hiddenGems": [
                 {
                   "name": "Gem Name",
                   "type": "Bar" or "Cafe" or "Teahouse" or "Observation Deck" etc,
                   "details": "Description of the vibe, scenery and history.",
                   "lat": 0.0,
                   "lng": 0.0,
                   "rating": 4.8,
                   "proTip": "Insider trick on best visiting hour or special dish."
                 }
               ],
               "restaurants": [
                 {
                   "name": "Venue Name",
                   "style": "Bistro" or "Street Counter" or "Elite Dining" etc,
                   "signatureDish": "Name of best dish",
                   "details": "Fascinating detail on cooking method or local reputation.",
                   "lat": 0.0,
                   "lng": 0.0,
                   "avgCost": "Currency value, e.g. ¥1500 or €20",
                   "rating": 4.8
                 }
               ],
               "hotels": [
                 {
                   "name": "Hotel Name",
                   "type": "Luxury Palace" or "Boutique" or "Tech Capsule" or "Heritage Stay",
                   "priceCategory": "Luxury Elite" or "Smart Comfort" or "Budget",
                   "avgPricePerNight": "Currency value e.g. ¥20,000",
                   "details": "Description highlighting design language (industrial, glassmorphism, zen architecture).",
                   "lat": 0.0,
                   "lng": 0.0,
                   "rating": 4.7,
                   "highlights": "Top feature or room recommendation."
                 }
               ],
               "scamsAndSafety": [
                 {
                   "title": "Alert Name",
                   "scamType": "Scam" or "Unsafe Area" or "Safety Trick",
                   "details": "Deep explanation of how this operates, hotspots where it happens.",
                   "preventiveTip": "Actionable defense tactic."
                 }
               ],
               "youtubeInsights": [
                 {
                   "creatorName": "Name of travel creator vlogger",
                   "videoTitle": "Video title",
                   "keyExtraction": "Spoken information transcribed: 'Discovered secret bar on 4th floor, entrance is behind vending machine...'",
                   "mentionedPlace": "Specific sub-destination",
                   "confidenceScore": 92,
                   "sentiment": "Enthusiastic" or "Analytical" or "Critical"
                 }
               ],
               "itineraries": [
                 {
                   "planType": "Budget Friendly",
                   "totalCostEstimate": "Price line",
                   "days": [
                     {
                       "dayNumber": 1,
                       "title": "Themes of Day",
                       "activities": [
                         {
                           "time": "Morning" or "Afternoon" or "Evening",
                           "activityName": "Action",
                           "description": "Sensory explanation of what they will see, feel or smell.",
                           "locationName": "Where",
                           "estimatedCost": "Approx price",
                           "transportation": "Bus/Metro line name or Walk"
                         }
                       ]
                     }
                   ]
                 },
                 {
                   "planType": "Smart Comfort",
                   "totalCostEstimate": "Price line",
                   "days": [
                     {
                       "dayNumber": 1,
                       "title": "Themes of Day",
                       "activities": [
                         {
                           "time": "Morning",
                           "activityName": "Action",
                           "description": "Sensory explanation.",
                           "locationName": "Where",
                           "estimatedCost": "Approx price",
                           "transportation": "Transport guide"
                         }
                       ]
                     }
                   ]
                 },
                 {
                   "planType": "Luxury Elite",
                   "totalCostEstimate": "Price line",
                   "days": [
                     {
                       "dayNumber": 1,
                       "title": "Themes of Day",
                       "activities": [
                         {
                           "time": "Evening",
                           "activityName": "Action",
                           "description": "Bespoke high-end touch.",
                           "locationName": "Where",
                           "estimatedCost": "Approx price",
                           "transportation": "Private Chauffeur Sedan"
                         }
                       ]
                     }
                   ]
                 }
               ],
               "localEtiquette": "Politeness rules or cultural nuances.",
               "weatherIntelligence": "Seasonal packing recommendations or climate summaries.",
               "localTransportation": "Guide to lines, apps and fare cards.",
               "story": "A poetic, cinematic vignette capture of this city's unique charm, written from the eyes of a digital flâneur."
            }
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                temperature = 0.2f
            )
        )

        try {
            val endpointKey = apiKey.trim()
            val response = service.generateContent(endpointKey, request)
            val jsonTextRaw = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw IllegalStateException("Gemini service returned empty content")

            // Strip out any accidental markdown formatting
            val scrubbedJson = jsonTextRaw
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            Log.d("GeminiApiClient", "Scrubbed response: $scrubbedJson")
            val adapter = moshiParser.adapter(CityIntelligence::class.java)
            adapter.fromJson(scrubbedJson) ?: throw IllegalStateException("Failed to parse city intelligence JSON")
        } catch (e: Exception) {
            Log.e("GeminiApiClient", "Error calling Gemini API", e)
            throw e
        }
    }
}
