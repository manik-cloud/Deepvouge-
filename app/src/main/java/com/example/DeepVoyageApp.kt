package com.example

import android.app.Application
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.*
import com.example.database.AppDatabase
import com.example.database.TravelRepository
import com.example.ui.components.CyberGlobe
import com.example.ui.components.InteractiveMap
import com.example.viewmodel.PaymentState
import com.example.viewmodel.TravelUiState
import com.example.viewmodel.TravelViewModel
import com.example.viewmodel.TravelViewModelFactory
import kotlinx.coroutines.delay

enum class Screen {
    Home, Map, Itinerary
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepVoyageApp() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { TravelRepository(database.travelPlanDao()) }
    val viewModel: TravelViewModel = viewModel(
        factory = TravelViewModelFactory(context.applicationContext as Application, repository)
    )

    val currentScreen = remember { mutableStateOf(Screen.Home) }
    val activeCity = remember { mutableStateOf<CityIntelligence?>(null) }
    
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userSubscription by viewModel.userSubscription.collectAsStateWithLifecycle()
    val paymentState by viewModel.paymentSimulation.collectAsStateWithLifecycle()
    val voiceActive by viewModel.voiceActive.collectAsStateWithLifecycle()
    val savedPlans by viewModel.allSavedPlans.collectAsStateWithLifecycle()

    // Sync activeCity when UI State becomes Success
    LaunchedEffect(uiState) {
        if (uiState is TravelUiState.Success) {
            activeCity.value = (uiState as TravelUiState.Success).city
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF050505),
        bottomBar = {
            BottomGlassNavBar(
                currentScreen = currentScreen.value,
                onScreenSelected = { screen ->
                    // Prevent entering Map or Itinerary without an active processed city
                    if ((screen == Screen.Map || screen == Screen.Itinerary) && activeCity.value == null) {
                        viewModel.searchCity("Tokyo") // Auto-load default
                    }
                    currentScreen.value = screen
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen.value,
                transitionSpec = {
                    fadeIn(animationSpec = tween(400, easing = EaseInOutCubic)) togetherWith
                    fadeOut(animationSpec = tween(350, easing = EaseInOutCubic))
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    Screen.Home -> HomeScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        savedPlans = savedPlans,
                        activeCity = activeCity.value,
                        userSubscription = userSubscription,
                        onCitySelect = { city ->
                            // Update display when clicking saved city
                            activeCity.value = city
                        },
                        onNavigateToPaywall = {}
                    )
                    Screen.Map -> {
                        activeCity.value?.let { city ->
                            InteractiveMap(city = city)
                        }
                    }
                    Screen.Itinerary -> {
                        activeCity.value?.let { city ->
                            ItineraryScreen(city = city, userSubscription = userSubscription)
                        }
                    }
                }
            }

            // Glowing corner radar line representable
            RadarCornerIndicator()
        }
    }
}

@Composable
fun RadarCornerIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarCorner")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(0.dp))
    ) {
        Canvas(modifier = Modifier.size(50.dp).align(Alignment.TopEnd)) {
            drawCircle(
                color = Color(0x3300AAFF),
                radius = 40f * alpha,
                center = Offset(size.width, 0f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: TravelViewModel,
    uiState: TravelUiState,
    savedPlans: List<com.example.database.SavedTravelPlan>,
    activeCity: CityIntelligence?,
    userSubscription: String,
    onCitySelect: (CityIntelligence) -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Top Brand Header ---
        HeaderSection()

        // --- 2. Floating Immersive Search Bar ---
        SearchSection(
            query = searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onSearchSubmit = { viewModel.searchCity(it) },
            voiceActive = viewModel.voiceActive.value,
            onVoiceTrigger = { viewModel.startVoiceListening() }
        )

        // --- 3. Current Live AI Synthesis Screen state ---
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                expandVertically(animationSpec = tween(500)) togetherWith shrinkVertically(animationSpec = tween(500))
            },
            label = "UiStateContent"
        ) { state ->
            when (state) {
                is TravelUiState.Idle -> {
                    IntroGreetingWithGlobe(savedPlans = savedPlans, onSelectCityName = {
                        viewModel.updateSearchQuery(it)
                        viewModel.searchCity(it)
                    })
                }
                is TravelUiState.Scanning -> {
                    ScanningInterface(statusText = state.agentStatus)
                }
                is TravelUiState.Success -> {
                    FullIntelligenceDashboard(
                        city = state.city,
                        userSubscription = userSubscription,
                        onNavigateToPaywall = onNavigateToPaywall,
                        viewModel = viewModel
                    )
                }
                is TravelUiState.Error -> {
                    ErrorInterface(
                        message = state.message,
                        canFallback = state.canFallbackToSample,
                        fallbackName = state.fallbackName,
                        onFallbackClick = { name ->
                            viewModel.updateSearchQuery(name)
                            viewModel.searchCity(name)
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// SUB-SECTIONS & BRAND CHUTES
// ==========================================

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "DEEP INTELLIGENCE AGENT",
                color = Color(0xFF00AAFF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "DeepVoyage",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-0.5).sp
            )
        }

        // Animated neon core status icon
        val infiniteTransition = rememberInfiniteTransition(label = "RadarHub")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 0.8f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "Pulse"
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0x1AFFFFFF), CircleShape)
                .border(BorderStroke(1.dp, Color(0x33FFFFFF)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color(0xFF00AAFF), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(24.dp * pulseScale)
                    .border(BorderStroke((1.5f).dp, Color(0x6600AAFF)), CircleShape)
            )
        }
    }
}

@Composable
fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    voiceActive: Boolean,
    onVoiceTrigger: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x1F222222)),
        border = BorderStroke(1.dp, Color(0x33FFFFFF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color(0x99FFFFFF),
                modifier = Modifier
                    .padding(start = 12.dp, end = 8.dp)
                    .size(20.dp)
            )

            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "Scan city (e.g., Tokyo, Paris, New York)...",
                        color = Color(0x66FFFFFF),
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            // Voice search activate
            IconButton(
                onClick = onVoiceTrigger,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice Scan",
                    tint = if (voiceActive) Color(0xFF00FFA3) else Color.LightGray,
                    modifier = if (voiceActive) Modifier.size(24.dp) else Modifier.size(20.dp)
                )
            }

            // Quick button to submit scan
            Button(
                onClick = { onSearchSubmit(query) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AAFF)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text(
                    text = "DEEP SCAN",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun IntroGreetingWithGlobe(
    savedPlans: List<com.example.database.SavedTravelPlan>,
    onSelectCityName: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Custom animated cyberglobe
        CyberGlobe(
            modifier = Modifier
                .padding(vertical = 24.dp)
                .height(240.dp)
        )

        Text(
            text = "Welcome to DeepVoyage Intelligence",
            color = Color.White,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "An investigative travel companion powered by a cluster of 10 automated context agents synthesizing deep YouTube transcripts, Reddit forums, local food boards, and scam heatmaps.",
            color = Color.Gray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
            lineHeight = 18.sp
        )

        // Prepopulated guides listing
        if (savedPlans.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "SECURE LOCAL OFFLINE VAULT",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                savedPlans.forEach { plan ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
                        border = BorderStroke(1.dp, Color(0x1F222222)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectCityName(plan.cityName) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "Cached",
                                    tint = Color(0xFF00FFA3),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(plan.cityName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Accuracy Rate: ${plan.intelligenceDepth}% | Safety: ${plan.safetyGrade}", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                            Icon(Icons.Default.ArrowForwardIos, contentDescription = "Open", tint = Color.DarkGray, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScanningInterface(statusText: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val infiniteTween = rememberInfiniteTransition(label = "LoadingScan")
        val scanDegree by infiniteTween.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ScanRotation"
        )

        // Complex cyber spinner
        Box(
            modifier = Modifier.size(90.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x1F00AAFF),
                    radius = size.width / 2,
                    style = Stroke(width = 4f)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0x0000AAFF),
                            Color(0xFF00AAFF),
                            Color(0xFF00FFA3),
                            Color(0x0000AAFF)
                        )
                    ),
                    startAngle = scanDegree,
                    sweepAngle = 120f,
                    useCenter = false,
                    style = Stroke(width = 6f)
                )
            }
            Text("AI", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Text(
            text = "DEEP VOYAGE ACTIVE ENGINE",
            color = Color(0xFF00FFA3),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Text(
            text = statusText,
            color = Color.LightGray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
            lineHeight = 18.sp
        )
    }
}

@Composable
fun ErrorInterface(
    message: String,
    canFallback: Boolean,
    fallbackName: String?,
    onFallbackClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .background(Color(0x2FFF2D55), RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, Color(0x3DFF2D55)), RoundedCornerShape(16.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Error",
            tint = Color(0xFFFF2D55),
            modifier = Modifier.size(36.dp)
        )

        Text(
            text = "AI SCAN UNRESOLVED",
            color = Color(0xFFFF2D55),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Text(
            text = message,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        if (canFallback && fallbackName != null) {
            Button(
                onClick = { onFallbackClick(fallbackName) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("LAUNCH OFFLINE PREVIEW: $fallbackName", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// DETAILED INTELLIGENCE PANEL
// ==========================================

@Composable
fun FullIntelligenceDashboard(
    city: CityIntelligence,
    userSubscription: String,
    onNavigateToPaywall: () -> Unit,
    viewModel: TravelViewModel
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Visual Title & Download Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = city.country.uppercase(),
                    color = Color.Gray,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = city.cityName,
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Room saving toggle button
            val savedList by viewModel.allSavedPlans.collectAsStateWithLifecycle()
            val isNowSaved = savedList.any { it.cityName.equals(city.cityName, ignoreCase = true) && it.isDownloaded }

            IconButton(
                onClick = {
                    viewModel.makePlanOffline(city.cityName, !isNowSaved)
                },
                modifier = Modifier
                    .background(Color(0x1AFFFFFF), CircleShape)
                    .border(BorderStroke(1.dp, Color(0x33FFFFFF)), CircleShape)
            ) {
                Icon(
                    imageVector = if (isNowSaved) Icons.Default.OfflinePin else Icons.Default.Download,
                    contentDescription = "Download guide",
                    tint = if (isNowSaved) Color(0xFF00FFA3) else Color.White
                )
            }
        }

        // Poet narrative
        Text(
            text = "\"${city.story}\"",
            color = Color.LightGray,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Grid HUD
        MetricsGridHUD(city = city)

        // --- Video Intelligence Engine Module ---
        VideoIntelligenceTerminal(insights = city.youtubeInsights)

        // --- Hidden Gems Section ---
        SectionHeading(title = "HIDDEN GEMS CORPS", tag = "DEEP DISCOVERED")
        city.hiddenGems.forEach { gem ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1411)),
                border = BorderStroke(1.dp, Color(0x4000FFA3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(gem.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${gem.rating} ★", color = Color(0xFF00FFA3), fontSize = 12.sp)
                    }
                    Text("TYPE: ${gem.type.uppercase()}", color = Color(0xFF00FFA3), fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Text(gem.details, color = Color.Gray, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("PRO TIP: ${gem.proTip}", color = Color(0xFFA6EBD5), fontSize = 11.sp, fontStyle = FontStyle.Italic)
                }
            }
        }

        // --- Safety Alarms ---
        SectionHeading(title = "SAFETY & SCAMS AWARENESS", tag = "THREAT SCANNER")
        city.scamsAndSafety.forEach { alarm ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF140D10)),
                border = BorderStroke(1.dp, Color(0x40FF007F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFFFF007F), CircleShape))
                        Text(alarm.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("CATEGORY: ${alarm.scamType.uppercase()}", color = Color(0xFFFF007F), fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Text(alarm.details, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Security, contentDescription = "Prevention", tint = Color(0xFFFF007F), modifier = Modifier.size(14.dp).padding(top = 1.dp))
                        Text("PREVENTION: ${alarm.preventiveTip}", color = Color(0xFFFFD5E2), fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        // --- Food Scan ---
        SectionHeading(title = "FOOD & COFFEE INTELLIGENCE", tag = "LOCAL TASTATORS")
        city.restaurants.forEach { rest ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rest.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${rest.rating} ★", color = Color(0xFFFFB000), fontSize = 12.sp)
                    }
                    Text("${rest.style.uppercase()} | AVG COST: ${rest.avgCost}", color = Color.Gray, fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Text(rest.details, color = Color.LightGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("SIGNATURE ORDER: ${rest.signatureDish}", color = Color(0xFFFFB000), fontSize = 11.sp)
                }
            }
        }

        // --- Paid Wall lock on Luxury listings ---
        PremiumStaysHub(hotels = city.hotels, userSubscription = userSubscription, onNavigateToPaywall = onNavigateToPaywall)
    }
}

@Composable
fun SectionHeading(title: String, tag: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Box(
            modifier = Modifier
                .background(Color(0x3300AAFF), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(text = tag, color = Color(0xFF00AAFF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MetricsGridHUD(city: CityIntelligence) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sentiment Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
            border = BorderStroke(1.dp, Color(0x1F222222)),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("SENTIMENT", color = Color.Gray, fontSize = 9.sp, letterSpacing = 1.sp)
                Text("${city.sentimentScore}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text("Highly Positive", color = Color(0xFF00FFA3), fontSize = 9.sp)
            }
        }

        // Safety ratings
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
            border = BorderStroke(1.dp, Color(0x1F222222)),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("SAFETY", color = Color.Gray, fontSize = 9.sp, letterSpacing = 1.sp)
                Text(city.safetyGrade, color = Color(0xFF00FFA3), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text("Secure rating", color = Color.Gray, fontSize = 9.sp)
            }
        }

        // Crowd density
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
            border = BorderStroke(1.dp, Color(0x1F222222)),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("CROWD DENSITY", color = Color.Gray, fontSize = 9.sp, letterSpacing = 1.sp)
                Text(city.crowdLevel, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text("Live Heat", color = Color.Gray, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun VideoIntelligenceTerminal(insights: List<YoutubeVideoInsight>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070B14)),
        border = BorderStroke(1.2.dp, Color(0x7300AAFF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.PlayCircleFilled, contentDescription = "Video analysis", tint = Color(0xFF00AAFF), modifier = Modifier.size(16.dp))
                    Text("VIDEO SPEECH TRANSCRIBING HUB", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                val infiniteSpec = rememberInfiniteTransition(label = "Blink")
                val blinkProgress by infiniteSpec.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "Blinking"
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF00FFA3), CircleShape).padding(end = 4.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SCANNING CAPTIONS", color = Color(0xFF00FFA3).copy(alpha = blinkProgress), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            insights.forEach { insight ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(Color(0x2E00AAFF), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${insight.creatorName} • \"${insight.videoTitle}\"",
                        color = Color(0xFF00AAFF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "EXTRACTED DIALOGUE INSIGHT: ${insight.keyExtraction}",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("AUTHENTICITY: ${insight.confidenceScore}%", color = Color(0xFF00FFA3), fontSize = 9.sp, letterSpacing = 0.5.sp)
                        Text("SENTIMENT: ${insight.sentiment.uppercase()}", color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumStaysHub(
    hotels: List<HotelInsight>,
    userSubscription: String,
    onNavigateToPaywall: () -> Unit
) {
    SectionHeading(title = "SUITE & RESIDENCE INTEL", tag = "UNLOCKED FREE")

    val isLocked = false

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isLocked) Modifier.blur(radius = 12.dp) else Modifier),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            hotels.forEach { hotel ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
                    border = BorderStroke(1.dp, Color(0x1F222222)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(hotel.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${hotel.rating} ★", color = Color(0xFFFFB000), fontSize = 12.sp)
                        }
                        Text("${hotel.type.uppercase()} • ${hotel.priceCategory.uppercase()} | ${hotel.avgPricePerNight}", color = Color(0xFFFFB000), fontSize = 9.sp, letterSpacing = 0.5.sp, modifier = Modifier.padding(vertical = 3.dp))
                        Text(hotel.details, color = Color.LightGray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("HIGHLIGHT: ${hotel.highlights}", color = Color.LightGray, fontSize = 11.sp, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }

        if (isLocked) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xD0050505), RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, Color(0x33FFFFFF)), RoundedCornerShape(12.dp))
                    .clickable { onNavigateToPaywall() },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFFFFB000), modifier = Modifier.size(28.dp))
                    Text("Explorer Pro Subscription Required", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Unlock YouTube Transcript scrapers, complete Luxury Elite and Smart Comfort suite listings.", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                    
                    Button(
                        onClick = onNavigateToPaywall,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AAFF)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text("UPGRADE NOW", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// PRECISE 3-TIER ITINERARY VIEWER SCREEN
// ==========================================

@Composable
fun ItineraryScreen(
    city: CityIntelligence,
    userSubscription: String
) {
    var selectedTier by remember { mutableStateOf("Budget Friendly") }
    val isPremium = true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("AUTOMATED TRIP AGENT", color = Color(0xFF00AAFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("${city.cityName} Complete Routing", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light)
        }

        // Tier Selection grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tiers = listOf("Budget Friendly", "Smart Comfort", "Luxury Elite")
            tiers.forEach { tier ->
                val isSelected = selectedTier == tier
                Button(
                    onClick = { selectedTier = tier },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFF00AAFF) else Color(0x1AFFFFFF),
                        contentColor = if (isSelected) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text(
                        text = tier.replace(" Friendly", "").replace(" Comfort", "").replace(" Elite", ""),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // If tier is Luxury or Smart but user is Free, trigger locks
        val isTierLocked = (selectedTier == "Luxury Elite" || selectedTier == "Smart Comfort") && !isPremium

        if (isTierLocked) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
                border = BorderStroke(1.2.dp, Color(0x40FFB000)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked Tier", tint = Color(0xFFFFB000), modifier = Modifier.size(36.dp))
                    Text("$selectedTier Locked", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Only Budget Friendly plans are included in the Free license. Unlock Explorer Pro or Elite Voyager for deep itinerary automation.", color = Color.LightGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            // Find active itinerary plan structure
            val activePlan = city.itineraries.find { it.planType.equals(selectedTier, ignoreCase = true) }
            
            if (activePlan == null) {
                Text("Analyzing itinerary nodes...", color = Color.LightGray, fontSize = 13.sp)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x1F222222), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ESTIMATED BUDGET TOTAL", color = Color.Gray, fontSize = 10.sp, letterSpacing = 0.5.sp)
                    Text(activePlan.totalCostEstimate, color = Color(0xFF00FFA3), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                // Days timeline
                activePlan.days.forEach { day ->
                    Text("DAY ${day.dayNumber} • ${day.title.uppercase()}", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.padding(top = 8.dp))

                    day.activities.forEach { activity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left clock dot timeline line
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFF00AAFF), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(1.5.dp).height(80.dp).background(Color(0x40FFFFFF)))
                            }

                            // Content
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0C0C)),
                                border = BorderStroke(1.dp, Color(0x1AFFFFFF)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(activity.time.uppercase(), color = Color(0xFF00AAFF), fontSize = 9.sp, letterSpacing = 1.sp)
                                        Text(activity.estimatedCost, color = Color(0xFF00FFA3), fontSize = 11.sp)
                                    }
                                    Text(activity.activityName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 2.dp))
                                    Text(activity.description, color = Color.Gray, fontSize = 12.sp, lineHeight = 16.sp)
                                    
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Navigation, contentDescription = "Transit", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(activity.transportation, color = Color.LightGray, fontSize = 11.sp)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.PinDrop, contentDescription = "Pin", tint = Color.Gray, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(activity.locationName, color = Color.LightGray, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// MEMBERSHIP / PAYWALL SCREEN
// ==========================================

@Composable
fun SubscriptionScreen(
    userSubscription: String,
    paymentState: PaymentState,
    onUpgrade: (String) -> Unit,
    onCompleteLiveCheckout: (String) -> Unit,
    onClearPayment: () -> Unit
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("SECURE SHIP LICENSE", color = Color(0xFF00AAFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Select Voyage Grade", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light)
        }

        if (paymentState is PaymentState.Idle) {
            // Free Tier Displays
            SubscriptionTierCard(
                tierName = "Free Voyager",
                priceText = "₹0 / Lifetime",
                desc = "Basic city statistics, standard search fallback guides. Single-day budget plans.",
                isCurrent = userSubscription == "Free",
                onSelect = {}
            )

            // Explorer Pro Tier Displays
            SubscriptionTierCard(
                tierName = "Explorer Pro",
                priceText = "₹499 / Month",
                desc = "Unlimited AI queries, multi-day complete 3-tier itinerary charts, active transcript scrapers, local offline databases.",
                isCurrent = userSubscription == "Explorer Pro",
                onSelect = { onUpgrade("Explorer Pro") }
            )

            // Elite Voyager Premium Displays
            SubscriptionTierCard(
                tierName = "Elite Voyager",
                priceText = "₹1,199 / Month",
                desc = "All pro metrics + secure real-time web crawler tools, private high-end chauffeur options, direct email concierge logs.",
                isCurrent = userSubscription == "Elite Voyager",
                onSelect = { onUpgrade("Elite Voyager") }
            )
        } else {
            // Display Payment Status Chute (Cashfree simulations and live flows)
            when (paymentState) {
                is PaymentState.Processing -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00AAFF))
                        Text("INITIATING CASHFREE CHECKOUT...", color = Color.LightGray, fontSize = 12.sp)
                        Text("Constructing tokenized payment parameters for ${paymentState.tier}...", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                is PaymentState.SimulatingCashfreeWebhook -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00FFA3))
                        Text("AWAITING SECURE WEBHOOK RESPONSE...", color = Color(0xFF00FFA3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Simulating automated bank transaction handshake...", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                is PaymentState.ActiveCashfreeCheckout -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF070B14)),
                        border = BorderStroke(1.2.dp, Color(0xFF00AAFF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = "Cashfree Active Session", tint = Color(0xFF00AAFF), modifier = Modifier.size(36.dp))
                            Text("CASHFREE SECURE VOYAGE LINK", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            
                            Text(
                                text = "A live transaction token has been issued for the ${paymentState.tier} subscription (${paymentState.amount}).",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = { uriHandler.openUri(paymentState.paymentLink) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AAFF)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("LAUNCH SECURE PORTAL", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onCompleteLiveCheckout(paymentState.tier) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF)),
                                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("I HAVE COMPLETED THE PAYMENT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            TextButton(onClick = onClearPayment) {
                                Text("Cancel Transaction", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
                is PaymentState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1613)),
                        border = BorderStroke(1.2.dp, Color(0xFF00FFA3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Receipt confirmed", tint = Color(0xFF00FFA3), modifier = Modifier.size(28.dp))
                                Text("TRANSACTION SLIP SECURED", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }

                            HorizontalDivider(color = Color(0x33FFFFFF))

                            Text("INVOICE ID: ${paymentState.invoiceNumber}", color = Color(0xFF00AAFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("TXN REF: ${paymentState.transactionId}", color = Color.LightGray, fontSize = 11.sp)
                            Text("TIER UNLOCKED: ${paymentState.tier.uppercase()}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("CHARGE AMOUNT: ${paymentState.amount}", color = Color(0xFF00FFA3), fontSize = 14.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = onClearPayment,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CONFIRM & DISMISS RECEIPT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                is PaymentState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF140D10)),
                        border = BorderStroke(1.dp, Color(0xFFFF2D55)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = "Error", tint = Color(0xFFFF2D55), modifier = Modifier.size(36.dp))
                            Text("TRANSACTION ATTEMPT REVOKED", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(paymentState.message, color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                            
                            Button(
                                onClick = onClearPayment,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("TRY AGAIN", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun SubscriptionTierCard(
    tierName: String,
    priceText: String,
    desc: String,
    isCurrent: Boolean,
    onSelect: () -> Unit
) {
    Card(
        border = BorderStroke(1.dp, if (isCurrent) Color(0xFF00AAFF) else Color(0x1AFFFFFF)),
        colors = CardDefaults.cardColors(containerColor = if (isCurrent) Color(0x0C00AAFF) else Color(0xFF0C0C0C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tierName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (isCurrent) {
                    Box(modifier = Modifier.background(Color(0xFF00AAFF), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("CURRENT", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(priceText, color = Color(0xFF00FFA3), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            Text(desc, color = Color.Gray, fontSize = 12.sp, lineHeight = 16.sp)

            if (!isCurrent) {
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                    Text("SECURE UPGRADE", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// HUD DECORATIVE BAR CHUTING
// ==========================================

@Composable
fun BottomGlassNavBar(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit
) {
    Surface(
        color = Color(0xF0050505),
        border = BorderStroke(1.dp, Color(0x1F222222)),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem(
                icon = Icons.Default.Explore,
                label = "Scan Core",
                isSelected = currentScreen == Screen.Home,
                onClick = { onScreenSelected(Screen.Home) }
            )
            NavBarItem(
                icon = Icons.Default.Layers,
                label = "Spatial Map",
                isSelected = currentScreen == Screen.Map,
                onClick = { onScreenSelected(Screen.Map) }
            )
            NavBarItem(
                icon = Icons.Default.Timeline,
                label = "Routing",
                isSelected = currentScreen == Screen.Itinerary,
                onClick = { onScreenSelected(Screen.Itinerary) }
            )
        }
    }
}

@Composable
fun RowScope.NavBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedVisibility(visible = isSelected) {
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 2.dp)
                    .background(Color(0xFF00AAFF), CircleShape)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFF00AAFF) else Color.DarkGray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.DarkGray,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
