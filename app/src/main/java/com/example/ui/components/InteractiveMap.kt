package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CityIntelligence
import com.example.data.HiddenGem
import com.example.data.HotelInsight
import com.example.data.RestaurantInsight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// --- Custom Immersive Data Structures ---
data class StreetHotspot(
    val name: String,
    val category: String, // "HIDDEN GEM", "FOOD DISCOVERY", "REST VAULT", "ATMOSPHERE"
    val description: String,
    val avgCost: String,
    val rating: Float,
    val safetyScore: String,
    val bestTime: String,
    val crowd: String,
    val recommendation: String,
    val originalRef: Any?,
    val azimuthPercent: Float // Horizontal center of the hotspot on a 360 cylindrical scale (0f to 1f)
)

data class CityStreetNode(
    val nodeTitle: String,
    val localAtmosphereNarrative: String,
    val backgroundStreetPanoramaUrl: String,
    val hotspots: List<StreetHotspot>
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun InteractiveMap(
    city: CityIntelligence,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Build the high-fidelity street panorama dataset dynamically from the active city
    val cityStreetNodes = remember(city) {
        generateStreetNodesForCity(city)
    }

    var selectedNodeIndex by remember { mutableStateOf(0) }
    val currentNode = cityStreetNodes.getOrElse(selectedNodeIndex) { cityStreetNodes.first() }

    // Panorama Pan Horizontal Offset State (cycles seamlessly from 0 to screen width)
    var panOffsetX by remember { mutableStateOf(100f) }

    // Glide animation state for panning
    val animatedPanOffset by animateFloatAsState(
        targetValue = panOffsetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "PanoramicPan"
    )

    // Cinematic Day/Night/Weather Atmosphere filter mode
    // Modes: Daylight, Roseate Dawn, Cyber Night, Heavy Fog, Rainstorm
    var activeAtmosphere by remember { mutableStateOf("Cyber Night") }

    // AI tour co-pilot narrator state
    var isAITourOngoing by remember { mutableStateOf(false) }
    var subtitleText by remember { mutableStateOf("") }
    var textCursorIndex by remember { mutableStateOf(0) }

    // Visual overlay indicators
    var showTelemetryGrid by remember { mutableStateOf(true) }
    var selectedHotspot by remember { mutableStateOf<StreetHotspot?>(null) }
    var isPanoramicLoading by remember { mutableStateOf(false) }

    // Audio Visualizer Simulation
    var micActiveAmbient by remember { mutableStateOf(true) }
    val visualizerBarHeights = remember { List(8) { mutableStateOf(10f) } }

    // Infinite animations for environmental rain/light effects
    val infiniteTransition = rememberInfiniteTransition(label = "AtmosphericFX")
    val rainDropTranslation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RaindropTransl"
    )
    val stormPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StormyElectricity"
    )
    val fogDrift by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FogDrifter"
    )

    // Automated Tours continuous rotation logic
    LaunchedEffect(isAITourOngoing) {
        if (isAITourOngoing) {
            while (isAITourOngoing) {
                panOffsetX -= 0.8f // Slowly rotate camera automatically
                delay(16)
            }
        }
    }

    // Incremental sub-title printer layout representing high-fidelity narration
    LaunchedEffect(selectedNodeIndex, isAITourOngoing) {
        val narrationSource = if (isAITourOngoing) {
            "DeepVoyage AI-Presenter: Entering ${currentNode.nodeTitle}. ${currentNode.localAtmosphereNarrative}"
        } else {
            "System telemetry online. Sweeping panoramic streets of ${city.cityName} near ${currentNode.nodeTitle}. Standby..."
        }
        textCursorIndex = 0
        subtitleText = ""
        while (textCursorIndex <= narrationSource.length) {
            subtitleText = narrationSource.take(textCursorIndex)
            textCursorIndex++
            delay(15)
        }
    }

    // Audio frequency bar animation loop
    LaunchedEffect(micActiveAmbient) {
        while (true) {
            visualizerBarHeights.forEach { state ->
                state.value = if (micActiveAmbient) {
                    (5..40).random().toFloat()
                } else {
                    4f
                }
            }
            delay(120)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF020202))
    ) {

        // ==========================================
        // 1. 360° CYLINDRICAL PANORAMA CANVAS (BACKGROUND LAYER)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isAITourOngoing) {
                    detectDragGestures(
                        onDragStart = {
                            if (isAITourOngoing) isAITourOngoing = false // Intercept and stop auto tour on drag
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            // Update rotation based on horizontal drag intensity
                            panOffsetX += dragAmount.x
                        }
                    )
                }
        ) {
            // Loading skeleton with futuristic status tracker
            if (isPanoramicLoading) {
                ScanningProgressBanner(cityName = city.cityName, nodeTitle = currentNode.nodeTitle)
            }

            // Panoramic loops drawn side-by-side to guarantee seamless horizontal wrap-around rotation
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val containerWidth = constraints.maxWidth.toFloat()
                val containerHeight = constraints.maxHeight.toFloat()

                // Normalize rotation offset to stay cleanly within the viewport bounds
                val normalizedOffset = (animatedPanOffset % containerWidth).let {
                    if (it < 0) it + containerWidth else it
                }

                // Double layers repeating to allow endless horizontal rotational scrolling
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Panorama Part A
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(currentNode.backgroundStreetPanoramaUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Scenic view left",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(with(LocalDensity.current) { containerWidth.toDp() })
                            .offset { IntOffset((normalizedOffset - containerWidth).roundToInt(), 0) }
                    )

                    // Panorama Part B
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(currentNode.backgroundStreetPanoramaUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Scenic view right",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(with(LocalDensity.current) { containerWidth.toDp() })
                            .offset { IntOffset(normalizedOffset.roundToInt(), 0) }
                    )
                }

                // ==========================================
                // 2. CYBERPUNK ATMOSPHERE FILTERS
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            when (activeAtmosphere) {
                                "Cyber Night" -> Modifier.background(Color(0x231E1233))
                                "Roseate Dawn" -> Modifier.background(Color(0x38FFA07A))
                                "Daylight" -> Modifier.background(Color(0x0C00AAFF))
                                "Heavy Fog" -> Modifier.background(Color(0x4DCCCCCC))
                                "Rainstorm" -> Modifier.background(Color(0x400A0F1D))
                                else -> Modifier
                            }
                        )
                ) {
                    // Weather drawing overlays (Rain, snow, dust)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 1.dp.toPx()

                        if (activeAtmosphere == "Rainstorm") {
                            // Draw realistic dynamic raining vectors falling diagonally
                            val dripCount = 28
                            for (r in 0 until dripCount) {
                                val startX = (r * (size.width / dripCount) + rainDropTranslation * 0.4f) % size.width
                                val startY = (r * (size.height / 8) + rainDropTranslation) % size.height
                                drawLine(
                                    color = Color(0x66BFEFFF),
                                    start = Offset(startX, startY),
                                    end = Offset(startX - 15f, startY + 50f),
                                    strokeWidth = strokeW
                                )
                            }
                            // Lightning visual flashes
                            if (stormPulse > 0.88f) {
                                drawRect(
                                    color = Color(0x3DFFFFFF),
                                    size = size
                                )
                            }
                        }

                        if (activeAtmosphere == "Heavy Fog") {
                            // Moving linear vapors
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x73D3D3D3), Color(0x1AD3D3D3), Color(0x00000000)),
                                    center = Offset(fogDrift, size.height * 0.4f),
                                    radius = size.width * 0.6f
                                ),
                                radius = size.width * 0.6f,
                                center = Offset(fogDrift, size.height * 0.4f)
                            )
                        }

                        // Static futuristic targeting elements
                        if (showTelemetryGrid) {
                            // Ambient grid outlines overlapping perspective
                            for (row in 1..4) {
                                drawLine(
                                    color = Color(0x0E00AAFF),
                                    start = Offset(0f, size.height * (row * 0.2f)),
                                    end = Offset(size.width, size.height * (row * 0.2f)),
                                    strokeWidth = 1f
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // 3. SEAMLESS PERSPECTIVE HOTSPOT PINS
                // ==========================================
                currentNode.hotspots.forEach { hotspot ->
                    // Calculate pin placement on screen relative to panoramic rotation angle
                    val horizontalCenterAzimuth = hotspot.azimuthPercent * containerWidth
                    val targetPlacementScreenX = (normalizedOffset + horizontalCenterAzimuth) % containerWidth

                    // Vertical position is set elegantly near mid-screen
                    val placementScreenY = containerHeight * 0.45f

                    // Perspective details: Compute fade-out based on proximity to center screen coordinates to optimize depth representation
                    val centerOfViewX = containerWidth * 0.5f
                    val varianceX = kotlin.math.abs(targetPlacementScreenX - centerOfViewX)
                    val proximityRatio = (1f - (varianceX / (containerWidth * 0.5f))).coerceIn(0.1f, 1f)

                    // Pin floating position
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (targetPlacementScreenX - 24.dp.toPx()).roundToInt(),
                                    (placementScreenY - 24.dp.toPx() + (proximityRatio * 15f)).roundToInt()
                                )
                            }
                    ) {
                        AnimatedVisibility(
                            visible = true,
                            enter = scaleIn(animationSpec = tween(500)) + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable {
                                        selectedHotspot = hotspot
                                    }
                                    .padding(4.dp)
                            ) {
                                // Pin head
                                Box(
                                    modifier = Modifier
                                        .size((36.dp.value * (0.7f + proximityRatio * 0.4f)).dp)
                                        .background(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    when (hotspot.category) {
                                                        "HIDDEN GEM" -> Color(0xFF00FFA3)
                                                        "FOOD DISCOVERY" -> Color(0xFFFF007F)
                                                        "REST VAULT" -> Color(0xFFFFB000)
                                                        else -> Color(0xFF00AAFF)
                                                    },
                                                    Color(0xFF020202)
                                                )
                                            ),
                                            shape = CircleShape
                                        )
                                        .border(
                                            BorderStroke(
                                                (1.5f + (proximityRatio * 1f)).dp,
                                                Color.White
                                            ), CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (hotspot.category) {
                                            "HIDDEN GEM" -> Icons.Default.Terrain
                                            "FOOD DISCOVERY" -> Icons.Default.Restaurant
                                            "REST VAULT" -> Icons.Default.Hotel
                                            else -> Icons.Default.CameraAlt
                                        },
                                        contentDescription = "Pin category icon",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Interactive mini floating label
                                Spacer(modifier = Modifier.height(2.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xCF050505)),
                                    border = BorderStroke(1.dp, Color(0x40FFFFFF)),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = hotspot.name,
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // 4. TOP HUD - TOUR STATUS AND NODE SELECTOR
        // ==========================================
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Return & Info Pack backer
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xBF000000), RoundedCornerShape(8.dp))
                            .border(BorderStroke(1.dp, Color(0x33FFFFFF)), RoundedCornerShape(8.dp))
                            .clickable {
                                isPanoramicLoading = true
                                coroutineScope.launch {
                                    delay(1000)
                                    isPanoramicLoading = false
                                }
                            }
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = "Sync", tint = Color(0xFF00AAFF), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("TELEMETRY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }

                    // Blinking Auto Tour button
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isAITourOngoing) Color(0xD900FFA3) else Color(0xBF000000),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(BorderStroke(1.dp, if (isAITourOngoing) Color(0xFF00FFA3) else Color(0x33FFFFFF)), RoundedCornerShape(8.dp))
                            .clickable {
                                isAITourOngoing = !isAITourOngoing
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (isAITourOngoing) Color.Black else Color(0xFF00FFA3), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAITourOngoing) "AUTO TOUR: ACTIVE" else "ENGAGE AI TOUR",
                                color = if (isAITourOngoing) Color.Black else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                // Node Multi-Location Scroller
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cityStreetNodes.forEachIndexed { index, node ->
                        val isSelected = selectedNodeIndex == index
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) Color(0xFF00AAFF) else Color(0xBF000000),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(BorderStroke(1.dp, if (isSelected) Color(0xFF00AAFF) else Color(0x22FFFFFF)), RoundedCornerShape(8.dp))
                                .clickable {
                                    isPanoramicLoading = true
                                    selectedNodeIndex = index
                                    selectedHotspot = null
                                    coroutineScope.launch {
                                        delay(1200) // Simulated HD stream buffet
                                        isPanoramicLoading = false
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "STREET ${index + 1}",
                                color = if (isSelected) Color.Black else Color.LightGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // AI Narrator Subtitle strip
            AnimatedVisibility(
                visible = subtitleText.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xF207090C)),
                    border = BorderStroke(1.2.dp, Color(0x6600AAFF)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0x3300AAFF), CircleShape)
                                .border(BorderStroke(1.dp, Color(0xFF00AAFF)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = "Speaker", tint = Color(0xFF00AAFF), modifier = Modifier.size(16.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI CO-PILOT SUBTITLES",
                                color = Color(0xFF00AAFF),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitleText,
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 5. LEFT OVERLAY DAMPING PANEL - ENVIRONMENT SWITCHER & SOUND DECIBEL METRIC
        // ==========================================
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(16.dp)
                .background(Color(0xE1050505), RoundedCornerShape(16.dp))
                .border(BorderStroke(1.dp, Color(0x33FFFFFF)), RoundedCornerShape(16.dp))
                .padding(12.dp)
                .width(136.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "LIGHT & WEATHER",
                color = Color.LightGray,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            // Weather Atmosphere togglers
            val filters = listOf("Daylight", "Roseate Dawn", "Cyber Night", "Heavy Fog", "Rainstorm")
            filters.forEach { atmosphereName ->
                val isSelected = activeAtmosphere == atmosphereName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (isSelected) Color(0x1F00AAFF) else Color.Transparent,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { activeAtmosphere = atmosphereName }
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when (atmosphereName) {
                            "Daylight" -> Icons.Default.WbSunny
                            "Roseate Dawn" -> Icons.Default.FilterHdr
                            "Cyber Night" -> Icons.Default.NightsStay
                            "Heavy Fog" -> Icons.Default.Grain
                            "Rainstorm" -> Icons.Default.Umbrella
                            else -> Icons.Default.Cloud
                        },
                        contentDescription = "Atmosphere filter icon",
                        tint = if (isSelected) Color(0xFF00AAFF) else Color.Gray,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = atmosphereName,
                        color = if (isSelected) Color.White else Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Divider(color = Color(0x1AFFFFFF))

            // Simulated Ambient Decibel decibel sound waves
            Row(
                modifier = Modifier.fillMaxWidth().clickable { micActiveAmbient = !micActiveAmbient },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "STREET CO-AUDIO",
                    color = Color.LightGray,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Icon(
                    imageVector = if (micActiveAmbient) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                    contentDescription = "Sound toggle",
                    tint = if (micActiveAmbient) Color(0xFF00FFA3) else Color.Gray,
                    modifier = Modifier.size(12.dp)
                )
            }

            // Real-time animated audio EQ bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                visualizerBarHeights.forEach { height ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(height.value.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF00AAFF), Color(0xFF00FFA3))
                                ),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }
            }
        }

        // ==========================================
        // 6. BOTTOM PANELS - GLASSMORPHIC CARDS FOR HOTSPOTS
        // ==========================================
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 60.dp) // Offset navigation safety gap
        ) {
            // Hotspot card popups
            AnimatedVisibility(
                visible = selectedHotspot != null,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                selectedHotspot?.let { hotspot ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xE6050A12)),
                        border = BorderStroke(1.5.dp, Color(0xFF00AAFF)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                        ) {
                            // Category Tag & Exit Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = when (hotspot.category) {
                                                    "HIDDEN GEM" -> Color(0x3300FFA3)
                                                    "FOOD DISCOVERY" -> Color(0x33FF007F)
                                                    "REST VAULT" -> Color(0x33FFB000)
                                                    else -> Color(0x3300AAFF)
                                                },
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = hotspot.category,
                                            color = when (hotspot.category) {
                                                "HIDDEN GEM" -> Color(0xFF00FFA3)
                                                "FOOD DISCOVERY" -> Color(0xFFFF007F)
                                                "REST VAULT" -> Color(0xFFFFB000)
                                                else -> Color(0xFF00AAFF)
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                    }

                                    // Metric Score Rating
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = "Star", tint = Color(0xFFFFB000), modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("${hotspot.rating} ★", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { selectedHotspot = null },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close Card", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Main Title
                            Text(
                                text = hotspot.name,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Immersive Description text
                            Text(
                                text = hotspot.description,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = Color(0x1F222222))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Metadata Highlights Panel Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Column Left
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AttachMoney, contentDescription = "Cost", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Est Cost: ", color = Color.Gray, fontSize = 11.sp)
                                        Text(hotspot.avgCost, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Shield, contentDescription = "Safety", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Safety: ", color = Color.Gray, fontSize = 11.sp)
                                        Text(hotspot.safetyScore, color = Color(0xFF00FFA3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Column Right
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = "Hour", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Best Hour: ", color = Color.Gray, fontSize = 11.sp)
                                        Text(hotspot.bestTime, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Groups, contentDescription = "Crowd", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Crowd: ", color = Color.Gray, fontSize = 11.sp)
                                        Text(hotspot.crowd, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // AI Recommendation / Pro Tip Container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x1A00AAFF), RoundedCornerShape(12.dp))
                                    .border(BorderStroke(1.dp, Color(0x3300AAFF)), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TipsAndUpdates,
                                        contentDescription = "AI Tip",
                                        tint = Color(0xFF00AAFF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "DEEPVOYAGE EXPERT RECOMMENDATION",
                                            color = Color(0xFF00AAFF),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = hotspot.recommendation,
                                            color = Color(0xFFE0EEFF),
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick hint HUD overlay to help users rotate
            if (selectedHotspot == null) {
                Text(
                    text = "Swipe to rotate 360° street view • Click pins for deep local details",
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ScanningProgressBanner(cityName: String, nodeTitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6020202))
            .clickable(enabled = false) {}, // Prevent back clicks during streaming loaders
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val infiniteAnim = rememberInfiniteTransition(label = "LoadingGlitches")
            val sweepDegrees by infiniteAnim.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "TelemetrySweep"
            )

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0x3300AAFF),
                        radius = size.width / 2,
                        style = Stroke(width = 3f)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color(0x0000AAFF), Color(0xFF00AAFF), Color(0xFF00FFA3), Color(0x0000AAFF))
                        ),
                        startAngle = sweepDegrees,
                        sweepAngle = 100f,
                        useCenter = false,
                        style = Stroke(width = 5f)
                    )
                }
                Icon(Icons.Default.Videocam, contentDescription = "Cam active", tint = Color.White, modifier = Modifier.size(24.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "STREET STREAM STABILIZATION", color = Color(0xFF00FFA3), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(text = "Syncing local 360° panoramas for $cityName...", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Light, modifier = Modifier.padding(top = 4.dp))
                Text(text = "Buffering coordinate node: $nodeTitle", color = Color.Gray, fontSize = 10.sp, fontStyle = FontStyle.Italic)
            }
        }
    }
}

/**
 * Helper mapping standard loaded city metadata into multiple customized, premium street pan nodes with actual panoramics
 */
private fun generateStreetNodesForCity(city: CityIntelligence): List<CityStreetNode> {
    val term = city.cityName.trim().lowercase()

    // High quality landscape photographic assets on Unsplash matched to city genres
    val panUrls = when {
        term.contains("tokyo") -> listOf(
            "https://images.unsplash.com/photo-1542051841857-5f90071e7989?auto=format&fit=crop&w=1800&q=80", // Akihabara Electric Dusk
            "https://images.unsplash.com/photo-1540959733332-eab4deceeaf7?auto=format&fit=crop&w=1800&q=80", // Shinjuku neon alleys
            "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=1800&q=80"  // Tokyo Tower overlook
        )
        term.contains("paris") -> listOf(
            "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=1800&q=80", // Grand Eiffel street
            "https://images.unsplash.com/photo-1499856871958-5b9627545d1a?auto=format&fit=crop&w=1800&q=80", // Arc de triomphe approach
            "https://images.unsplash.com/photo-1508144753681-9986d4df99b3?auto=format&fit=crop&w=1800&q=80"  // Paris rooftop horizon
        )
        term.contains("new york") || term.contains("york") -> listOf(
            "https://images.unsplash.com/photo-1519501025264-65ba15a82390?auto=format&fit=crop&w=1800&q=80", // Manhattan financial skyscrapers
            "https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?auto=format&fit=crop&w=1800&q=80", // Brooklyn industrial streets
            "https://images.unsplash.com/photo-1522083165195-342750297f05?auto=format&fit=crop&w=1800&q=80"  // Times Square glow
        )
        else -> listOf(
            "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?auto=format&fit=crop&w=1800&q=80", // Cyber retro world skyline
            "https://images.unsplash.com/photo-1449034446853-66c86144b0ad?auto=format&fit=crop&w=1800&q=80", // Golden Gate perspectives
            "https://images.unsplash.com/photo-1548345680-f5475ea5df84?auto=format&fit=crop&w=1800&q=80"  // European sunset boulevard
        )
    }

    // Street Node 1 construction: uses parsed foods
    val hotSpot1List = mutableListOf<StreetHotspot>()
    city.restaurants.forEachIndexed { idx, rest ->
        val azRange = 0.15f + (idx * 0.25f)
        hotSpot1List.add(
            StreetHotspot(
                name = rest.name,
                category = "FOOD DISCOVERY",
                description = rest.details,
                avgCost = rest.avgCost,
                rating = rest.rating.toFloat(),
                safetyScore = "HIGHLY SECURE",
                bestTime = "7:00 PM - 10:00 PM (Dinner Hour)",
                crowd = "Moderately Packed",
                recommendation = "Locals swear by their trademark signature element: \"${rest.signatureDish}\". Order immediately.",
                originalRef = rest,
                azimuthPercent = azRange
            )
        )
    }

    // Street Node 2 construction: uses parsed hidden gems
    val hotSpot2List = mutableListOf<StreetHotspot>()
    city.hiddenGems.forEachIndexed { idx, gem ->
        val azRange = 0.2f + (idx * 0.25f)
        hotSpot2List.add(
            StreetHotspot(
                name = gem.name,
                category = "HIDDEN GEM",
                description = gem.details,
                avgCost = "Free / Small Cover Fee",
                rating = gem.rating.toFloat(),
                safetyScore = "LOCAL GUARDED",
                bestTime = "Late Evening (Atmospheric lights)",
                crowd = "Very Peaceful & Quiet",
                recommendation = "Don't fall for standard tourist directories here. Pro tip: ${gem.proTip}",
                originalRef = gem,
                azimuthPercent = azRange
            )
        )
    }

    // Street Node 3 construction: uses hotels/premium stays with atmospheric elements
    val hotSpot3List = mutableListOf<StreetHotspot>()
    city.hotels.forEachIndexed { idx, hotel ->
        val azRange = 0.1f + (idx * 0.3f)
        hotSpot3List.add(
            StreetHotspot(
                name = hotel.name,
                category = "REST VAULT",
                description = hotel.details,
                avgCost = hotel.avgPricePerNight,
                rating = hotel.rating.toFloat(),
                safetyScore = "ELITE GUARDED",
                bestTime = "3:00 PM onwards",
                crowd = "Quiet & Exclusive",
                recommendation = "Ultra premium environment styled featuring design language highlights: \"${hotel.highlights}\".",
                originalRef = hotel,
                azimuthPercent = azRange
            )
        )
    }

    // Fill in placeholders if lists were empty to protect layout compilation
    if (hotSpot1List.isEmpty()) {
        hotSpot1List.add(
            StreetHotspot(
                name = "Local Gastronomy Row",
                category = "FOOD DISCOVERY",
                description = "Atmospheric street vendors operating vintage charcoal burners and preparing authentic snacks.",
                avgCost = "¥1,200 / €10",
                rating = 4.8f,
                safetyScore = "SAFE STATUS",
                bestTime = "Twilight hours",
                crowd = "Aesthetic Buzzing",
                recommendation = "Walk straight to the center stall with red paper flags for supreme culinary values.",
                originalRef = null,
                azimuthPercent = 0.45f
            )
        )
    }
    if (hotSpot2List.isEmpty()) {
        hotSpot2List.add(
            StreetHotspot(
                name = "Cyberpunk Vintage Hub",
                category = "HIDDEN GEM",
                description = "Subterranean collection of retro-futuristic music discs, vintage camera gear, and vinyl classics.",
                avgCost = "No entrance cost",
                rating = 4.9f,
                safetyScore = "PEACEFUL",
                bestTime = "Midday",
                crowd = "Sparsely visited",
                recommendation = "Check the neon basement stairs behind the glass elevator shafts to avoid missing the entrance.",
                originalRef = null,
                azimuthPercent = 0.5f
            )
        )
    }
    if (hotSpot3List.isEmpty()) {
        hotSpot3List.add(
            StreetHotspot(
                name = "Aesthetic Capsule Overlook",
                category = "REST VAULT",
                description = "Compact architecture designed cabins offering dynamic skylights overlooking the whole metropolitan canyon.",
                avgCost = "¥18,000 / €110",
                rating = 4.7f,
                safetyScore = "ELITE SECURE",
                bestTime = "Midnight",
                crowd = "Reserved quiet",
                recommendation = "Book the topmost unit featuring panoramic glass panel ceiling installations.",
                originalRef = null,
                azimuthPercent = 0.35f
            )
        )
    }

    return listOf(
        CityStreetNode(
            nodeTitle = "${city.cityName} Central Avenue",
            localAtmosphereNarrative = "An electric boulevard representing the beating soul of the city. Food boards and vibrant local sights create a sensory journey.",
            backgroundStreetPanoramaUrl = panUrls[0],
            hotspots = hotSpot1List
        ),
        CityStreetNode(
            nodeTitle = "${city.cityName} Forgotten Quarter",
            localAtmosphereNarrative = "Intimate backlanes away from main thoroughfares, housing local secrets, small teahouses, and pristine historic items.",
            backgroundStreetPanoramaUrl = panUrls[1],
            hotspots = hotSpot2List
        ),
        CityStreetNode(
            nodeTitle = "${city.cityName} Skyline Vantage",
            localAtmosphereNarrative = "A modern canyon structure representing premium stay architecture, luxury boutique lounges, and gorgeous structural view paths.",
            backgroundStreetPanoramaUrl = panUrls[2],
            hotspots = hotSpot3List
        )
    )
}
