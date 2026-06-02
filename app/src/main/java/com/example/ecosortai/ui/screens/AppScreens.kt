package com.example.ecosortai.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ecosortai.model.BinLocation
import com.example.ecosortai.model.CommunityPost
import com.example.ecosortai.model.PostComment
import com.example.ecosortai.model.WasteItem
import com.example.ecosortai.ui.theme.*
import com.example.ecosortai.viewmodel.EcoSortViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Global Outlined pairing fonts simulated through default typeface styling
val TitleFont = FontFamily.Default

// Shared animated onboarding component
@Composable
fun OnboardingWalkthrough(onDismiss: () -> Unit) {
    var currentSlide by remember { mutableStateOf(0) }
    val totalSlides = 3

    val slides = listOf(
        Triple("Scan & Classify", "Point your camera at any waste item to instantly discover its carbon lifecycle impact and exact sorting bin (Recycle, Compost, or Landfill).", Icons.Default.CameraAlt),
        Triple("Hyperlocal Bins Locator", "Search and discover specialized recycling points, organic composters, or hazardous dropoffs within a 200km radius using OpenStreetMap.", Icons.Default.Map),
        Triple("Community Eco Feed", "Log your actions, claim badges, share accomplishments on our live community wall, and inspire others to protect the planet.", Icons.Default.Groups)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = CharcoalMedium)
                    }
                }

                val currentPair = slides[currentSlide]
                
                // Icon circle with transition
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(GreenLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = currentPair.third,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(45.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = currentPair.first,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentPair.second,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalMedium,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Progress Indicators
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(totalSlides) { index ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(width = if (currentSlide == index) 20.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(if (currentSlide == index) GreenPrimary else GreenSecondary.copy(alpha = 0.3f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentSlide > 0) {
                        TextButton(onClick = { currentSlide-- }) {
                            Text("Back", color = GreenPrimary)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    Button(
                        onClick = {
                            if (currentSlide < totalSlides - 1) {
                                currentSlide++
                            } else {
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (currentSlide == totalSlides - 1) "Get Started" else "Next")
                    }
                }
            }
        }
    }
}

// Navigation Bar Layout
@Composable
fun AppBottomNavigation(
    navController: NavController,
    currentScreen: String
) {
    val items = listOf(
        Triple("home", "Home", Icons.Default.Dashboard),
        Triple("map", "Bins Finder", Icons.Default.LocationOn),
        Triple("community", "Community", Icons.Default.Groups),
        Triple("account", "Account", Icons.Default.Person)
    )

    NavigationBar(
        containerColor = SurfaceLight,
        tonalElevation = 8.dp,
        modifier = Modifier.height(72.dp)
    ) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentScreen == route,
                onClick = {
                    if (currentScreen != route) {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = GreenPrimary,
                    selectedTextColor = GreenPrimary,
                    indicatorColor = GreenLight,
                    unselectedIconColor = CharcoalMedium,
                    unselectedTextColor = CharcoalMedium
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val context = LocalContext.current
    viewModel.initPrefs(context)

    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GreenLight, BackgroundLight)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Animated branding logo entry
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(2.dp, GreenPrimary, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = "Logo",
                    tint = GreenPrimary,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "EcoSort AI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = TitleFont
                ),
                color = CharcoalDark
            )

            Text(
                text = "Hyperlocal Waste Assistant",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalMedium
            )

            Spacer(modifier = Modifier.height(36.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Welcome Back",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalDark
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GreenPrimary,
                                focusedLabelColor = GreenPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = GreenPrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            focusedLabelColor = GreenPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GreenPrimary) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            focusedLabelColor = GreenPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isLoading) {
                        CircularProgressIndicator(color = GreenPrimary)
                    } else {
                        Button(
                            onClick = {
                                isLoading = true
                                coroutineScope.launch {
                                    // Local guest fallback setup to make it 100% reliable
                                    viewModel.signInAsGuest(if (isSignUp) name else "Eco Warrior")
                                    isLoading = false
                                    navController.navigate("home")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (isSignUp) "Sign Up" else "Sign In")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(
                            text = if (isSignUp) "Already have an account? Sign In" else "Don't have an account? Sign Up",
                            color = GreenPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CharcoalMedium.copy(alpha = 0.2f))
                Text(" OR ", color = CharcoalMedium, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
                HorizontalDivider(modifier = Modifier.weight(1f), color = CharcoalMedium.copy(alpha = 0.2f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Premium Single-click Google Sign-In mockup
            OutlinedButton(
                onClick = {
                    isLoading = true
                    coroutineScope.launch {
                        viewModel.signInAsGuest("Google Explorer")
                        isLoading = false
                        navController.navigate("home")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalDark),
                border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.3f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Google",
                        tint = GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Continue with Google", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun HomeScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val context = LocalContext.current
    viewModel.initPrefs(context)

    val userProfile by viewModel.userProfile.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var showOnboarding by remember { mutableStateOf(!onboardingCompleted) }

    // Fused Location provider check at dashboard setup
    val fusedLocationClient = remember {
        try {
            LocationServices.getFusedLocationProviderClient(context)
        } catch (e: Throwable) {
            null
        }
    }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        try {
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                fusedLocationClient?.lastLocation?.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.setLocation(loc.latitude, loc.longitude)
                        viewModel.fetchNearbyBins(10.0, "All")
                    }
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    LaunchedEffect(Unit) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient?.lastLocation?.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.setLocation(loc.latitude, loc.longitude)
                        viewModel.fetchNearbyBins(10.0, "All")
                    }
                }
            } else {
                requestPermissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = { AppBottomNavigation(navController, "home") },
            containerColor = BackgroundLight
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Welcome Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hello, ${userProfile?.name ?: "Eco Warrior"}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CharcoalDark
                        )
                        Text(
                            text = "Disposal effortless, impact powerful.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMedium
                        )
                    }

                    IconButton(
                        onClick = { showOnboarding = true },
                        modifier = Modifier.background(SurfaceLight, CircleShape)
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = GreenPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Environmental Impact Metrics Card with radial shadows
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(GreenPrimary, GreenSecondary)
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Your Ecological Impact",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SurfaceLight
                                )
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = SurfaceLight, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        val points = (userProfile?.totalItemsSorted ?: 0) * 10
                                        Text("$points pts", color = SurfaceLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Items Sorted", fontSize = 12.sp, color = GreenLight.copy(alpha = 0.8f))
                                    Text(
                                        text = "${userProfile?.totalItemsSorted ?: 0}",
                                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SurfaceLight
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("CO₂ Offsets Saved", fontSize = 12.sp, color = GreenLight.copy(alpha = 0.8f))
                                    Text(
                                        text = String.format("%.1f kg", userProfile?.co2SavedKg ?: 0f),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SurfaceLight
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Carbon target progress bar
                            val progress = ((userProfile?.totalItemsSorted ?: 0) % 5) / 5f
                            LinearProgressIndicator(
                                progress = { if (progress == 0f && (userProfile?.totalItemsSorted ?: 0) > 0) 1.0f else progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = ColorHighlight,
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Next badge level unlocks in ${5 - ((userProfile?.totalItemsSorted ?: 0) % 5)} items",
                                color = SurfaceLight.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Streak Progress Meter
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(GreenLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ColorHighlight, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Recycle Streak", fontSize = 12.sp, color = CharcoalMedium)
                                Text("${userProfile?.dailyStreak ?: 1} Days Streak!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CharcoalDark)
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .border(1.dp, GreenPrimary, RoundedCornerShape(12.dp))
                                .background(GreenLight.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Goal Active", color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Camera Action trigger bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
                            )
                        )
                        .clickable { navController.navigate("camera") }
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Point & AI Sort", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = GreenPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Launch scanning camera to auto classify any household trash instantly.", fontSize = 12.sp, color = CharcoalMedium)
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(GreenPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Scan", tint = SurfaceLight, modifier = Modifier.size(28.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bins search quick-filters row carousel
                Text(
                    text = "Bins Quick Finder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                val categories = listOf(
                    Triple("Compost", "🥬 Compost", ColorCompost),
                    Triple("Hazardous", "🔋 E-Waste", ColorSpecial),
                    Triple("Glass", "🍷 Glass", ColorRecycle),
                    Triple("Recycle", "♻️ Blue Bins", ColorRecycle)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { (filter, label, color) ->
                        Card(
                            modifier = Modifier
                                .width(120.dp)
                                .clickable {
                                    viewModel.fetchNearbyBins(10.0, filter)
                                    navController.navigate("map")
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                            border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(color.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label.split(" ")[0], fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(label.split(" ")[1], fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CharcoalDark)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Onboarding walkthrough slider overlay
        if (showOnboarding) {
            OnboardingWalkthrough(
                onDismiss = {
                    showOnboarding = false
                    viewModel.setOnboardingCompleted(true)
                }
            )
        }
    }
}

@Composable
fun CameraScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val scannedItem by viewModel.scannedItem.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showPermDenied by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }

    // Request permissions flow
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            showPermDenied = true
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Capture simulation actions
    fun performScan(itemName: String, category: String) {
        isAnalyzing = true
        coroutineScope.launch {
            // Simulated scan delay for realism
            kotlinx.coroutines.delay(1800)
            viewModel.simulateAnalysis(itemName, category)
            isAnalyzing = false
            navController.navigate("result")
        }
    }

    Scaffold(
        containerColor = Color.Black
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED && !showPermDenied) {
                // Real Live Camera Viewfinder viewport
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                            } catch (e: Throwable) {
                                e.printStackTrace()
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Dark placeholder when camera permission denied
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CharcoalDark),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = GreenSecondary, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Camera access requested", color = SurfaceLight, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("Please grant camera permission in system settings, or use the interactive trash simulator panel below to test all sorting details.", color = SlateLight, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }

            // Laser scan animator line overlay
            val infiniteTransition = rememberInfiniteTransition()
            val laserY by infiniteTransition.animateFloat(
                initialValue = 0.15f,
                targetValue = 0.65f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2000, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                )
            )

            // Drawing circular scan viewfinder cutout
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val diameter = canvasWidth * 0.7f
                val radius = diameter / 2
                val centerX = canvasWidth / 2
                val centerY = canvasHeight * 0.4f

                // Pulsing laser guide line drawing
                val laserLineY = centerY - radius + (diameter * laserY)
                drawLine(
                    color = ColorRecycle,
                    start = Offset(centerX - radius + 10.dp.toPx(), laserLineY),
                    end = Offset(centerX + radius - 10.dp.toPx(), laserLineY),
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Scanning mask with nice circular transparent cutout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 40.dp)
                ) {
                    Text(
                        "Align Waste Item",
                        color = SurfaceLight,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Keep item steady inside scanner frame",
                        color = SlateLight,
                        fontSize = 12.sp
                    )
                }

                // Viewing bounding circle frame border
                Box(
                    modifier = Modifier
                        .padding(top = 90.dp)
                        .size(260.dp)
                        .border(3.dp, GreenLight.copy(alpha = 0.6f), CircleShape)
                )
            }

            // Bottom Simulator tray allowing mock captures anywhere
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f))
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No actual trash? Try our simulator!",
                    color = SurfaceLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(10.dp))

                // List of sample test items
                val simulatorItems = listOf(
                    Pair("💧 Plastic Water Bottle", "Recycle"),
                    Pair("🍌 Banana Peel", "Compost"),
                    Pair("🔋 Alkaline Battery", "Special"),
                    Pair("📦 Greasy Pizza Box", "Landfill")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(simulatorItems) { (label, category) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { performScan(label.substring(2), category) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(label, color = SurfaceLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = SurfaceLight)
                    }

                    // Main Mock Capture button trigger
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .border(4.dp, SurfaceLight, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .clickable { performScan("Coffee Paper Cup", "Landfill") }
                    )

                    Spacer(modifier = Modifier.width(48.dp)) // Spacer balances alignment
                }
            }

            // High-fidelity scan loading spinner
            if (isAnalyzing || isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GreenPrimary, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("AI Classification Processing...", color = SurfaceLight, fontWeight = FontWeight.Bold)
                        Text("Parsing strict category JSON guidelines", color = SlateLight, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val scannedItem by viewModel.scannedItem.collectAsState()
    val nearbyBins by viewModel.nearbyBins.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val item = scannedItem ?: WasteItem(
        "Plastic Bottle",
        "Recycle",
        "Blue Bins",
        "1. Rinse liquid\n2. Compress bottle",
        "Saves 0.5kg of carbon lifecycle emissions.",
        "Unidentified item defaults"
    )

    // Category styling configurations
    val (statusLabel, statusColor, statusBg) = when (item.category) {
        "Recycle" -> Triple("RECYCLABLE", ColorRecycle, ColorRecycle.copy(alpha = 0.1f))
        "Compost" -> Triple("COMPOSTABLE", ColorCompost, ColorCompost.copy(alpha = 0.1f))
        "Special" -> Triple("SPECIAL WASTE", ColorSpecial, ColorSpecial.copy(alpha = 0.1f))
        else -> Triple("LANDFILL ONLY", ColorLandfill, ColorLandfill.copy(alpha = 0.1f))
    }

    // Automatically load closest matched bins on display
    LaunchedEffect(scannedItem) {
        viewModel.fetchNearbyBins(15.0, item.category)
    }

    Scaffold(
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.clearScannedItem()
                    navController.navigate("home")
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Home", tint = CharcoalDark)
                }
                Text("Scan Intelligence", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = CharcoalDark)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Result Sheet Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("CLASSIFIED ITEM", fontSize = 11.sp, color = CharcoalMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = item.item,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = CharcoalDark
                            )
                        }

                        // Status pill status category
                        Box(
                            modifier = Modifier
                                .background(statusBg, RoundedCornerShape(12.dp))
                                .border(1.dp, statusColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(statusLabel, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = CharcoalMedium.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("DISPOSAL INSTRUCTIONS", fontSize = 12.sp, color = CharcoalMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Step-by-step instructions
                    item.instructions.split("\n").forEach { step ->
                        if (step.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = statusColor, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(step.trim(), color = CharcoalDark, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("ENVIRONMENTAL IMPACT", fontSize = 12.sp, color = CharcoalMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GreenLight.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Eco, contentDescription = null, tint = ColorRecycle)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(item.impact, color = CharcoalDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("WHY IT MATTERS", fontSize = 12.sp, color = CharcoalMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.description, color = CharcoalMedium, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nearest Bins suggestions injecting list
            Text(
                text = "Nearest Specialized Bins",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CharcoalDark
            )
            Text(
                text = "Recommended disposal spots near your coordinate",
                color = CharcoalMedium,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (nearbyBins.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Searching nearby bins via Overpass...", color = CharcoalMedium, fontSize = 13.sp)
                }
            } else {
                nearbyBins.take(2).forEach { bin ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                navController.navigate("map")
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(statusColor.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = statusColor)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(bin.name, fontWeight = FontWeight.Bold, color = CharcoalDark, fontSize = 14.sp)
                                    Text(bin.address, color = CharcoalMedium, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(String.format("%.2f km", bin.distanceKm), color = statusColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Click to view", color = CharcoalMedium, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.shareToCommunity()
                        Toast.makeText(context, "Log shared to community impact feed!", Toast.LENGTH_SHORT).show()
                        navController.navigate("community")
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary),
                    border = BorderStroke(1.dp, GreenPrimary)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Impact")
                }

                Button(
                    onClick = {
                        viewModel.clearScannedItem()
                        navController.navigate("home")
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Text("Done")
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val context = LocalContext.current
    val nearbyBins by viewModel.nearbyBins.collectAsState()
    val isLoadingBins by viewModel.isLoadingBins.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()

    var activeCategory by remember { mutableStateOf("All") }
    var radiusSlider by remember { mutableStateOf(10f) } // default 10km radius

    // Trigger nearby bins reload when slider or category chip shifts
    LaunchedEffect(radiusSlider, activeCategory) {
        viewModel.fetchNearbyBins(radiusSlider.toDouble(), activeCategory)
    }

    Scaffold(
        bottomBar = { AppBottomNavigation(navController, "map") },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                Text(
                    text = "Interactive Bins Finder",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalDark
                )
                Text(
                    text = "Osm Overpass Geospatial engine mapping",
                    color = CharcoalMedium,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Radius Slider
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Search Radius Limit", fontSize = 12.sp, color = CharcoalDark, fontWeight = FontWeight.Bold)
                    Text("${radiusSlider.toInt()} km (Max 200km)", fontSize = 12.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                }
                
                Slider(
                    value = radiusSlider,
                    onValueChange = { radiusSlider = it },
                    valueRange = 1f..200f,
                    colors = SliderDefaults.colors(
                        activeTrackColor = GreenPrimary,
                        thumbColor = GreenPrimary,
                        inactiveTrackColor = GreenLight
                    )
                )
            }

            // Quick Category Selectors
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                val filters = listOf("All", "Compost", "Hazardous", "Glass", "Recycle")
                items(filters) { category ->
                    val isSelected = activeCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { activeCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenLight,
                            selectedLabelColor = GreenPrimary,
                            selectedLeadingIconColor = GreenPrimary
                        )
                    )
                }
            }

            // Interactive Leaflet.js WebView Map box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, CharcoalMedium.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
            ) {
                // Constructing dynamic HTML injecting bin markers
                val userLat = userLocation.first
                val userLon = userLocation.second
                val binsJsCode = nearbyBins.joinToString("\n") { bin ->
                    val colorHex = when (bin.type) {
                        "Compost" -> "#8D6E63"
                        "Hazardous" -> "#E65100"
                        "Glass" -> "#2E7D32"
                        "Recycle" -> "#0288D1"
                        else -> "#2E6F40"
                    }
                    """
                    L.circleMarker([${bin.latitude}, ${bin.longitude}], {
                        radius: 8,
                        fillColor: '$colorHex',
                        color: '#ffffff',
                        weight: 2,
                        opacity: 1,
                        fillOpacity: 0.9
                    }).addTo(map)
                      .bindPopup("<b>${bin.name.replace("'", "\\'")}</b><br>${bin.address.replace("'", "\\'")}<br>Distance: ${String.format("%.2f", bin.distanceKm)} km");
                    """.trimIndent()
                }

                val leafletHtml = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
                        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                        <style>
                            body { margin: 0; padding: 0; }
                            #map { height: 100vh; width: 100vw; }
                        </style>
                    </head>
                    <body>
                        <div id="map"></div>
                        <script>
                            var map = L.map('map', {zoomControl: false}).setView([$userLat, $userLon], 13);
                            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                attribution: '© OSM'
                            }).addTo(map);
                            L.control.zoom({position: 'topright'}).addTo(map);

                            // User Blue dot marker
                            L.circleMarker([$userLat, $userLon], {
                                radius: 10,
                                fillColor: '#2E6F40',
                                color: '#ffffff',
                                weight: 3,
                                opacity: 1,
                                fillOpacity: 1
                            }).addTo(map).bindPopup('<b>Your Location</b>').openPopup();

                            // Bindings Bins markers
                            $binsJsCode
                        </script>
                    </body>
                    </html>
                """.trimIndent()

                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            webViewClient = WebViewClient()
                            loadDataWithBaseURL("https://openstreetmap.org", leafletHtml, "text/html", "UTF-8", null)
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL("https://openstreetmap.org", leafletHtml, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (isLoadingBins) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                }
            }

            // Bottom List view showing bins sorted by distance
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(SurfaceLight)
            ) {
                if (nearbyBins.isEmpty() && !isLoadingBins) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No specialized Bins discovered in radius.", color = CharcoalMedium, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(nearbyBins) { bin ->
                            val binIcon = when (bin.type) {
                                "Compost" -> "🥬"
                                "Hazardous" -> "🔋"
                                "Glass" -> "🍷"
                                else -> "♻️"
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BackgroundLight, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(binIcon, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(bin.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CharcoalDark)
                                        Text(bin.address, color = CharcoalMedium, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(String.format("%.2f km", bin.distanceKm), color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    
                                    // Directions routing Intent triggers
                                    Text(
                                        text = "Route Directions",
                                        color = ColorHighlight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable {
                                                val gmmIntentUri = Uri.parse("google.navigation:q=${bin.latitude},${bin.longitude}")
                                                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                                    setPackage("com.google.android.apps.maps")
                                                }
                                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                                    context.startActivity(mapIntent)
                                                } else {
                                                    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${bin.latitude},${bin.longitude}"))
                                                    context.startActivity(webIntent)
                                                }
                                            }
                                            .padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val posts by viewModel.communityPosts.collectAsState()
    val activeComments by viewModel.activeComments.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var showCommentsSheet by remember { mutableStateOf(false) }
    var selectedPostId by remember { mutableStateOf("") }
    var commentText by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = { AppBottomNavigation(navController, "community") },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Community Impact Feed",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalDark
                )
                Text(
                    text = "Live accountability milestone logs",
                    color = CharcoalMedium,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (posts.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(posts) { post ->
                            val statusBg = when (post.category) {
                                "Recycle" -> ColorRecycle
                                "Compost" -> ColorCompost
                                "Special" -> ColorSpecial
                                else -> ColorLandfill
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                                border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Author info row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(GreenLight, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(post.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CharcoalDark)
                                                val date = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(Date(post.timestamp))
                                                Text(date, color = CharcoalMedium, fontSize = 10.sp)
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(statusBg.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(post.category.uppercase(), color = statusBg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Sort action content
                                    Text(
                                        text = "Successfully sorted a ${post.itemSorted}!",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = CharcoalDark
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = CharcoalMedium.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Interactive Likes and Comment buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Like increments
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clickable { viewModel.addLike(post.id) }
                                                .padding(8.dp)
                                        ) {
                                            Icon(Icons.Outlined.ThumbUp, contentDescription = "Like", tint = GreenPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("${post.likes} Likes", fontSize = 12.sp, color = CharcoalDark, fontWeight = FontWeight.Medium)
                                        }

                                        // Comments sheet triggers
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clickable {
                                                    selectedPostId = post.id
                                                    viewModel.loadComments(post.id)
                                                    showCommentsSheet = true
                                                }
                                                .padding(8.dp)
                                        ) {
                                            Icon(Icons.Outlined.Comment, contentDescription = "Comment", tint = GreenPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("${post.commentsCount} Comments", fontSize = 12.sp, color = CharcoalDark, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // High-fidelity custom sliding Comments Drawer
            AnimatedVisibility(
                visible = showCommentsSheet,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showCommentsSheet = false }
                ) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .fillMaxHeight(0.6f)
                            .clickable(enabled = false) {},
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Comments Feed", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CharcoalDark)
                                IconButton(onClick = { showCommentsSheet = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = CharcoalMedium.copy(alpha = 0.05f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // List comments nested
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(activeComments) { comment ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(BackgroundLight, RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(GreenSecondary.copy(alpha = 0.15f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = GreenSecondary, modifier = Modifier.size(14.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(comment.authorName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CharcoalDark)
                                            Text(comment.content, fontSize = 12.sp, color = CharcoalDark, modifier = Modifier.padding(top = 2.dp))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Comment text field input row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("Write a comment...", fontSize = 12.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GreenPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (commentText.isNotBlank()) {
                                            viewModel.addComment(selectedPostId, commentText)
                                            commentText = ""
                                        }
                                    },
                                    modifier = Modifier.background(GreenPrimary, CircleShape)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = SurfaceLight, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountScreen(navController: NavController, viewModel: EcoSortViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val savedKey by viewModel.apiKey.collectAsState()

    var apiKeyInput by remember { mutableStateOf(savedKey) }
    val context = LocalContext.current

    LaunchedEffect(savedKey) {
        apiKeyInput = savedKey
    }

    Scaffold(
        bottomBar = { AppBottomNavigation(navController, "account") },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "User Account Portal",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CharcoalDark
            )
            Text(
                text = "Manage achievements, API keys, and progress stats",
                color = CharcoalMedium,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Card Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(GreenLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = userProfile?.name ?: "Eco Warrior",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalDark
                    )
                    Text(
                        text = userProfile?.email ?: "guest@ecosort.ai",
                        fontSize = 12.sp,
                        color = CharcoalMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = CharcoalMedium.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total Points", fontSize = 11.sp, color = CharcoalMedium)
                            val pts = (userProfile?.totalItemsSorted ?: 0) * 10
                            Text("$pts", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Streak Days", fontSize = 11.sp, color = CharcoalMedium)
                            Text("${userProfile?.dailyStreak ?: 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ColorHighlight)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Gamified achievements unlocked badges grid
            Text(
                text = "Recycling Achievements Badges",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CharcoalDark
            )
            Spacer(modifier = Modifier.height(12.dp))

            val sortedCount = userProfile?.totalItemsSorted ?: 0
            val badges = listOf(
                Triple("Waste Warrior", "First item sorted successfully!", sortedCount >= 1),
                Triple("Recycle Rookie", "Sorted 5 waste containers.", sortedCount >= 5),
                Triple("Compost Master", "Eco-sorted 15 compostables.", sortedCount >= 15),
                Triple("Eco Legend", "Saved 30kg of CO2 offsets.", sortedCount >= 30)
            )

            // Grid of badges cards
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                badges.forEach { (title, desc, isUnlocked) ->
                    val opacity = if (isUnlocked) 1.0f else 0.45f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnlocked) SurfaceLight else SlateLight.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(1.dp, CharcoalMedium.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(if (isUnlocked) GreenLight else CharcoalMedium.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isUnlocked) GreenPrimary else CharcoalMedium
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(title, fontWeight = FontWeight.Bold, color = CharcoalDark.copy(alpha = opacity), fontSize = 14.sp)
                                    Text(desc, color = CharcoalMedium.copy(alpha = opacity), fontSize = 11.sp)
                                }
                            }

                            if (isUnlocked) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = ColorRecycle)
                            } else {
                                Text("LOCKED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CharcoalMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // SharedPreferences secure API configuration manager
            Text(
                text = "Developer Gemini Configuration",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CharcoalDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your Google Generative AI Gemini API Key below. Once saved, the camera scanner will perform real-time cloud analysis. If empty, the app runs in pre-coded offline simulator mode.",
                color = CharcoalMedium,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                label = { Text("Gemini API Key") },
                singleLine = true,
                placeholder = { Text("AIzaSy...") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    focusedLabelColor = GreenPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    viewModel.saveApiKey(apiKeyInput)
                    Toast.makeText(context, "API Key saved successfully!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Key Settings")
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Logout buttons
            OutlinedButton(
                onClick = {
                    viewModel.signOut()
                    navController.navigate("auth") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure Log Out")
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
