package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.data.Booking
import com.example.data.Driver
import com.example.data.Review
import com.example.ui.theme.*
import kotlinx.coroutines.launch

// Screen routes definition
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object DriverBooking : Screen("booking")
    object DriverDetails : Screen("drivers")
    object ServiceAreas : Screen("services")
    object CustomerFeedback : Screen("feedback")
    object EmergencyContact : Screen("emergency")
    object LocationTracking : Screen("tracking")
    object BookingHistory : Screen("history")
    object AboutUs : Screen("about")
    object Profile : Screen("profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SenthurAppNavGraph(
    viewModel: SenthurViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = ProfessionalBottomBarBg,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier
                    .height(80.dp)
                    .border(width = 1.dp, color = ProfessionalBorderLight, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ProfessionalPurpleDark,
                    selectedTextColor = ProfessionalPurpleDark,
                    indicatorColor = ProfessionalActivePillBackground,
                    unselectedIconColor = ProfessionalTextMuted,
                    unselectedTextColor = ProfessionalTextMuted
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = currentRoute == Screen.Home.route,
                    onClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    colors = itemColors
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "Trips") },
                    label = { Text("Trips", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = currentRoute == Screen.BookingHistory.route,
                    onClick = { navController.navigate(Screen.BookingHistory.route) },
                    colors = itemColors
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.SupportAgent, contentDescription = "Support") },
                    label = { Text("Support", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = currentRoute == Screen.EmergencyContact.route,
                    onClick = { navController.navigate(Screen.EmergencyContact.route) },
                    colors = itemColors
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = currentRoute == Screen.Profile.route,
                    onClick = { navController.navigate(Screen.Profile.route) },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.DriverBooking.route) {
                BookingScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToHistory = {
                        navController.navigate(Screen.BookingHistory.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
            composable(Screen.DriverDetails.route) {
                DriversListScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onBookDriver = { driver ->
                        viewModel.selectDriverForBooking(driver.id)
                        navController.navigate(Screen.DriverBooking.route)
                    }
                )
            }
            composable(Screen.ServiceAreas.route) {
                ServiceAreasScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSelectArea = { area ->
                        viewModel.setBookingForm(area, "Theni")
                        navController.navigate(Screen.DriverBooking.route)
                    }
                )
            }
            composable(Screen.CustomerFeedback.route) {
                FeedbackScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.EmergencyContact.route) {
                EmergencyScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.LocationTracking.route) {
                LocationTrackingScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.BookingHistory.route) {
                BookingHistoryScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onTrackRide = { booking ->
                        viewModel.startTracking(booking)
                        navController.navigate(Screen.LocationTracking.route)
                    }
                )
            }
            composable(Screen.AboutUs.route) {
                AboutScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToHistory = { navController.navigate(Screen.BookingHistory.route) },
                    onNavigateToEmergency = { navController.navigate(Screen.EmergencyContact.route) }
                )
            }
        }
    }
}

// ---------------- HOME SCREEN ----------------

@Composable
fun HomeScreen(
    viewModel: SenthurViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SenthurCream)
            .testTag("home_screen_column")
    ) {
        // Brand Header (matching image layout exactly)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ProfessionalBorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SenthurMedallionLogo(
                            modifier = Modifier.size(46.dp)
                        )
                        Column {
                            Text(
                                "Senthur Acting Driver",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfessionalTextDark
                            )
                            Text(
                                "Theni • Professional Service",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = ProfessionalTextMuted
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "No new notifications", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(ProfessionalMutedContainer, CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = ProfessionalPurpleDark
                            )
                        }
                        IconButton(
                            onClick = {
                                onNavigate(Screen.Profile.route)
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(ProfessionalMutedContainer, CircleShape)
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Profile Settings",
                                tint = ProfessionalPurpleDark
                            )
                        }
                    }
                }
            }
        }

        // Beautiful Promotional Banner (Professional Chauffeurs)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(ProfessionalPurpleLight)
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Professional Chauffeurs",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfessionalPurpleDark,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Certified experts for hills and local trips.",
                        fontSize = 14.sp,
                        color = ProfessionalPurpleDark.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Button(
                        onClick = { onNavigate(Screen.DriverBooking.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = ProfessionalPurple),
                        shape = RoundedCornerShape(25.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            "Book Now",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                
                // Subtle blur background sphere drawing
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 24.dp)
                        .size(128.dp)
                        .background(ProfessionalPurpleBlur.copy(alpha = 0.4f), CircleShape)
                )
            }
        }

        // Immediate call & WhatsApp actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9952829670"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_now_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ProfessionalBorder),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Call", tint = ProfessionalPurple)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CALL NOW", color = ProfessionalPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        val url = "https://api.whatsapp.com/send?phone=919952829670&text=Hello,%20I'm%20interested%20in%20Senthur%20Acting%20Driver%2520Services.%20I'd%2520like%20to%20book%20a%20driver."
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("whatsapp_now_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.Message, contentDescription = "WhatsApp", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WHATSAPP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Feature Checklist section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ProfessionalBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "APP FEATURES",
                        fontWeight = FontWeight.Bold,
                        color = ProfessionalPurpleDark,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val features = listOf(
                        Icons.Default.VerifiedUser to "Professional Drivers",
                        Icons.Default.ThumbUp to "Verified & Experienced History",
                        Icons.Default.AccessTime to "On Time Prompt Service",
                        Icons.Default.ContactSupport to "24/7 Call Center Assistance",
                        Icons.Default.Shield to "Safe & Comfortable Hills certified commute",
                        Icons.Default.Paid to "Affordable & Transparent Pricing"
                    )

                    features.forEach { (icon, text) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = ProfessionalPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text, fontSize = 13.sp, color = ProfessionalTextDark)
                        }
                    }
                }
            }
        }

        // Emergency SOS widget exactly matching the HTML Design specs
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onNavigate(Screen.EmergencyContact.route) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ProfessionalEmergencyBg)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ProfessionalEmergencyIconBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Emergency,
                                contentDescription = "Emergency",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                "Emergency Help",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfessionalEmergencyText
                            )
                            Text(
                                "Instant safety contact",
                                fontSize = 11.sp,
                                color = ProfessionalEmergencyText.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Details",
                        tint = ProfessionalEmergencyText
                    )
                }
            }
        }

        // Nearby Verified Drivers UI Block matching HTML Mock and dynamic data
        item {
            val driversState by viewModel.drivers.collectAsStateWithLifecycle()
            val displayedDrivers = driversState.take(2)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ProfessionalBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NEARBY VERIFIED DRIVERS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfessionalTextMuted
                        )
                        Text(
                            text = "View All",
                            fontSize = 12.sp,
                            color = ProfessionalPurple,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigate(Screen.DriverDetails.route) }
                        )
                    }

                    if (displayedDrivers.isEmpty()) {
                        NearbyDriverItemRow(name = "Arul Kumar", rating = "4.9 ★", desc = "12 yrs exp • Hills Specialist")
                        Spacer(modifier = Modifier.height(8.dp))
                        NearbyDriverItemRow(name = "Muthu S.", rating = "4.8 ★", desc = "8 yrs exp • Verified Profile")
                    } else {
                        displayedDrivers.forEachIndexed { index, driver ->
                            NearbyDriverItemRow(
                                name = driver.name,
                                rating = "${driver.rating} ★",
                                desc = "${driver.experienceYears} yrs exp • ${if (driver.hillsSkill) "Hills Specialist" else "Verified Profile"}"
                            )
                            if (index < displayedDrivers.size - 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        // Grid Header title
        item {
            Text(
                text = "OUR SERVICES & PROTOCOLS",
                color = ProfessionalPurpleDark,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )
        }

        // Grid menu of 8 essential modules (using a custom column/row layout for compatibility and speed)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeMenuTile(
                        icon = Icons.Default.Event,
                        label = "Driver Booking",
                        desc = "Book hills expert",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.DriverBooking.route) }
                    )
                    HomeMenuTile(
                        icon = Icons.Default.People,
                        label = "Driver Details",
                        desc = "Verify & rate staff",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.DriverDetails.route) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeMenuTile(
                        icon = Icons.Default.Map,
                        label = "Service Areas",
                        desc = "Hills & local regions",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.ServiceAreas.route) }
                    )
                    HomeMenuTile(
                        icon = Icons.Default.Feedback,
                        label = "Customer Feedback",
                        desc = "Read client opinions",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.CustomerFeedback.route) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeMenuTile(
                        icon = Icons.Default.Emergency,
                        label = "Emergency Contact",
                        desc = "SOS and 24/7 hotline",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.EmergencyContact.route) }
                    )
                    HomeMenuTile(
                        icon = Icons.Default.Navigation,
                        label = "Google Maps Track",
                        desc = "Realtime GPS simulation",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.LocationTracking.route) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeMenuTile(
                        icon = Icons.Default.History,
                        label = "Booking History",
                        desc = "Past trips & receipts",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.BookingHistory.route) }
                    )
                    HomeMenuTile(
                        icon = Icons.Default.Info,
                        label = "About Senthur",
                        desc = "Theni address & ethos",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.AboutUs.route) }
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyDriverItemRow(name: String, rating: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfessionalBackground, RoundedCornerShape(12.dp))
            .border(1.dp, ProfessionalBorderLight, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(ProfessionalPurple, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfessionalTextDark
                )
                Text(
                    text = rating,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfessionalPurple
                )
            }
            Text(
                text = desc,
                fontSize = 11.sp,
                color = ProfessionalTextMuted
            )
        }
    }
}

@Composable
fun HomeMenuTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    desc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .border(1.dp, ProfessionalBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(ProfessionalMutedContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = ProfessionalPurple, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(label, fontWeight = FontWeight.Bold, color = ProfessionalPurpleDark, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(desc, color = ProfessionalTextMuted, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}


// ---------------- BOOKING FORM SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val fullName by viewModel.fullName.collectAsStateWithLifecycle()
    val mobileNumber by viewModel.mobileNumber.collectAsStateWithLifecycle()
    val pickupLocation by viewModel.pickupLocation.collectAsStateWithLifecycle()
    val dropLocation by viewModel.dropLocation.collectAsStateWithLifecycle()
    val bookingDate by viewModel.bookingDate.collectAsStateWithLifecycle()
    val bookingTime by viewModel.bookingTime.collectAsStateWithLifecycle()
    val vehicleType by viewModel.vehicleType.collectAsStateWithLifecycle()
    val selectedDriverId by viewModel.selectedDriverId.collectAsStateWithLifecycle()

    val driversList by viewModel.drivers.collectAsStateWithLifecycle()
    val selectedDriver = driversList.find { it.id == selectedDriverId }

    var expandedPickup by remember { mutableStateOf(false) }
    var expandedDrop by remember { mutableStateOf(false) }
    var expandedVehicle by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Driver Booking", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "BOOK YOUR CHAUFFEUR",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SenthurNavy
            )
            Text(
                "Verified Hills experienced drivers ready for immediate services.",
                fontSize = 12.sp,
                color = TextLight,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Personal details
            OutlinedTextField(
                value = fullName,
                onValueChange = { viewModel.fullName.value = it },
                label = { Text("Customer Full Name") },
                placeholder = { Text("Enter your name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = SenthurNavy) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("booking_name_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = mobileNumber,
                onValueChange = { viewModel.mobileNumber.value = it },
                label = { Text("Mobile Number") },
                placeholder = { Text("Enter your 10-digit number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SenthurNavy) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("booking_phone_input"),
                shape = RoundedCornerShape(8.dp)
            )

            // Pickup location dropdown
            ExposedDropdownMenuBox(
                expanded = expandedPickup,
                onExpandedChange = { expandedPickup = !expandedPickup },
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                OutlinedTextField(
                    value = pickupLocation,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pick-up Location") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPickup) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("booking_pickup_dropdown"),
                    shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedPickup,
                    onDismissRequest = { expandedPickup = false }
                ) {
                    viewModel.localRegions.forEach { region ->
                        DropdownMenuItem(
                            text = { Text(region) },
                            onClick = {
                                viewModel.pickupLocation.value = region
                                expandedPickup = false
                            }
                        )
                    }
                }
            }

            // Drop location dropdown
            ExposedDropdownMenuBox(
                expanded = expandedDrop,
                onExpandedChange = { expandedDrop = !expandedDrop },
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                OutlinedTextField(
                    value = dropLocation,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Drop Destination") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDrop) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("booking_drop_dropdown"),
                    shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedDrop,
                    onDismissRequest = { expandedDrop = false }
                ) {
                    viewModel.localRegions.forEach { region ->
                        DropdownMenuItem(
                            text = { Text(region) },
                            onClick = {
                                viewModel.dropLocation.value = region
                                expandedDrop = false
                            }
                        )
                    }
                }
            }

            // Date Picker (styled input form for robust across Android SDKs compilation compatibility)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = bookingDate,
                    onValueChange = { viewModel.bookingDate.value = it },
                    label = { Text("Date (e.g. 25 May)") },
                    placeholder = { Text("e.g. 25 June") },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = SenthurNavy) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booking_date_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = bookingTime,
                    onValueChange = { viewModel.bookingTime.value = it },
                    label = { Text("Time (e.g. 10:00 AM)") },
                    placeholder = { Text("e.g. 09:30 AM") },
                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = SenthurNavy) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booking_time_input"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // Vehicle type dropdown
            ExposedDropdownMenuBox(
                expanded = expandedVehicle,
                onExpandedChange = { expandedVehicle = !expandedVehicle },
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                OutlinedTextField(
                    value = vehicleType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Vehicle Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehicle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("booking_vehicle_dropdown"),
                    shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedVehicle,
                    onDismissRequest = { expandedVehicle = false }
                ) {
                    viewModel.vehicleTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                viewModel.vehicleType.value = type
                                expandedVehicle = false
                            }
                        )
                    }
                }
            }

            // High-fidelity driver summary if selected
            if (selectedDriver != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SenthurNavy.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, SenthurGold)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(SenthurNavy, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                selectedDriver.name.take(2).uppercase(),
                                color = SenthurGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedDriver.name, fontWeight = FontWeight.Bold, color = SenthurNavy)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("★ ${selectedDriver.rating}", color = SenthurGoldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("${selectedDriver.experienceYears} Years Experienced Hills Professional", fontSize = 11.sp, color = TextLight)
                        }
                        IconButton(onClick = { viewModel.selectedDriverId.value = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove driver")
                        }
                    }
                }
            } else {
                Text(
                    "Optional Chauffeur Assignment:",
                    fontWeight = FontWeight.Bold,
                    color = SenthurNavy,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Button(
                    onClick = { onBack() /* redirects to main shortcut menu */ },
                    colors = ButtonDefaults.buttonColors(containerColor = SenthurGold.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Text("CHOOSE FROM LATEST DRIVERS", color = SenthurNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Secure simulated payment configuration before submitting
            Button(
                onClick = {
                    if (fullName.isBlank() || mobileNumber.isBlank() || pickupLocation.isBlank() || dropLocation.isBlank() || bookingDate.isBlank() || bookingTime.isBlank()) {
                        Toast.makeText(context, "Please fill in all booking fields!", Toast.LENGTH_SHORT).show()
                    } else {
                        showPaymentDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("booking_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy)
            ) {
                Text("SECURE PAY & BOOK DRIVE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Secure Payment Modal
    if (showPaymentDialog) {
        var uiiDetails by remember { mutableStateOf("") }
        var selectedPaymentMethod by remember { mutableStateOf("UPI / GPay") }

        Dialog(onDismissRequest = { showPaymentDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = "Secure", tint = SenthurGold, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Secure Gateway Integration", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SenthurNavy)
                    Text("Safe & fully encrypted drive checkout", fontSize = 11.sp, color = TextLight)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated pricing calculation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Chauffeur Base Price:", color = TextDark, fontSize = 13.sp)
                        Text("₹ 450.00", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hills/Night surcharges:", color = TextDark, fontSize = 13.sp)
                        Text("₹ 100.00", fontWeight = FontWeight.Bold)
                    }
                    Divider(modifier = Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Estimated Bill:", color = SenthurNavy, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("₹ 550.00", color = SenthurGoldDark, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Select Payment Method:", textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth(), fontSize = 12.sp, color = TextLight)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("UPI / GPay", "Secure Card", "Cash on Trip").forEach { method ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (selectedPaymentMethod == method) 2.dp else 1.dp,
                                        color = if (selectedPaymentMethod == method) SenthurGold else Color.LightGray,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedPaymentMethod = method }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(method, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SenthurNavy, textAlign = TextAlign.Center)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            showPaymentDialog = false
                            coroutineScope.launch {
                                val success = viewModel.createBooking(
                                    name = fullName,
                                    phone = mobileNumber,
                                    pickup = pickupLocation,
                                    drop = dropLocation,
                                    date = bookingDate,
                                    time = bookingTime,
                                    vehicle = vehicleType,
                                    driverObj = selectedDriver
                                )
                                if (success) {
                                    Toast.makeText(context, "Senthur Chauffeur Booked Successfully!", Toast.LENGTH_LONG).show()
                                    onNavigateToHistory()
                                } else {
                                    Toast.makeText(context, "Failed to create booking. Try again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy)
                    ) {
                        Text("AUTHORIZE DISPATCH", color = Color.White)
                    }
                }
            }
        }
    }
}


// ---------------- DRIVER DIRECTORY / DETAILS SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriversListScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit,
    onBookDriver: (Driver) -> Unit
) {
    val driversRaw by viewModel.drivers.collectAsStateWithLifecycle()
    var searchByHillsOnly by remember { mutableStateOf(false) }

    val filteredDrivers = if (searchByHillsOnly) {
        driversRaw.filter { it.hillsSkill }
    } else {
        driversRaw
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verified Drivers", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("QUALIFIED CHAUFFEURS", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SenthurNavy)
                    Text("Completely background verified & tested profiles", fontSize = 11.sp, color = TextLight)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Hills Expert", fontSize = 12.sp, color = TextDark)
                    Switch(
                        checked = searchByHillsOnly,
                        onCheckedChange = { searchByHillsOnly = it },
                        modifier = Modifier.scale(0.8f)
                    )
                }
            }

            if (filteredDrivers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No driver found with selected filter", color = TextLight)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDrivers) { driver ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("driver_card_${driver.id}"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Custom avatar circle with initials
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .background(SenthurNavy, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            driver.name.take(2).uppercase(),
                                            color = SenthurGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(driver.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SenthurNavy)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Default.Verified, contentDescription = "Verified License", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                        }
                                        Text("Exp: ${driver.experienceYears} Years • ${driver.status}", fontSize = 12.sp, color = TextLight)

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Rating star scale
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = SenthurGold, modifier = Modifier.size(16.dp))
                                            Text(" ${driver.rating} Rated", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(10.dp))

                                // Skills and safety protocols
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (driver.hillsSkill) {
                                            Box(
                                                modifier = Modifier
                                                    .background(SenthurGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text("HILLS DRIVING CERTIFIED", color = SenthurNavy, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("STRICT SAFETY PROTOCOL", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { onBookDriver(driver) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text("BOOK", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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


// ---------------- SERVICE REGIONS SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceAreasScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit,
    onSelectArea: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Service Areas", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
                .padding(16.dp)
        ) {
            Text("LOCAL COMMUTE REGIONS", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 16.sp)
            Text("We operate professional services across all major sectors in Theni district, hilly regions, and all over Tamil Nadu.", fontSize = 12.sp, color = TextLight, modifier = Modifier.padding(bottom = 16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.localRegions) { region ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectArea(region) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = SenthurNavy)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(region, fontWeight = FontWeight.Bold, color = SenthurNavy)
                                    val subtitle = if (region == "All Over Tamil Nadu") "Intercity Long Distance" else "Local Hills & Plain service"
                                    Text(subtitle, fontSize = 11.sp, color = TextLight)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "Select", tint = SenthurGold)
                        }
                    }
                }
            }
        }
    }
}


// ---------------- CUSTOMER REVIEWS SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit
) {
    val reviews by viewModel.reviews.collectAsStateWithLifecycle(initialValue = emptyList())
    var authorInput by remember { mutableStateOf("") }
    var reviewInput by remember { mutableStateOf("") }
    var selectedRatingState by remember { mutableStateOf(5f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Feedback", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Summary banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SenthurNavy)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("CLIENT SATISFACTION", fontWeight = FontWeight.Bold, color = SenthurGold, fontSize = 12.sp)
                        Text("4.8 out of 5", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 24.sp)
                        Text("Based on 250+ Verified Client Bookings", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                    Row {
                        repeat(5) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = SenthurGold, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // Write review inputs
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("WRITE A CUSTOMER REVIEW", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        label = { Text("Your Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Text("Your Rating: ${selectedRatingState.toInt()} Stars", fontSize = 12.sp, color = TextDark, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { stars ->
                            IconButton(
                                onClick = { selectedRatingState = stars.toFloat() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "$stars Stars",
                                    tint = if (stars <= selectedRatingState) SenthurGold else Color.LightGray,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reviewInput,
                        onValueChange = { reviewInput = it },
                        label = { Text("Your Review Comment") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = {
                            if (authorInput.isNotBlank() && reviewInput.isNotBlank()) {
                                viewModel.submitReview(authorInput, selectedRatingState, reviewInput)
                                authorInput = ""
                                reviewInput = ""
                                selectedRatingState = 5f
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy)
                    ) {
                        Text("SUBMIT VERIFIED REVIEW", color = Color.White)
                    }
                }
            }

            Text("VERIFIED RIDER REVIEWS", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 15.sp, modifier = Modifier.padding(bottom = 12.dp))

            reviews.forEach { r ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(r.author, fontWeight = FontWeight.Bold, color = SenthurNavy)
                            Row {
                                repeat(r.rating.toInt()) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = SenthurGold, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(r.comment, fontSize = 13.sp, color = TextDark)
                    }
                }
            }
        }
    }
}


// ---------------- EMERGENCY SOS & ALERTS SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var triggerStatus by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Safety", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurCrimson)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFFFEBEE))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = SenthurCrimson, modifier = Modifier.size(52.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text("Senthur Safety Hub", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 20.sp)
            Text("Your journey safety is our highest priority", fontSize = 12.sp, color = TextLight, modifier = Modifier.padding(bottom = 30.dp))

            // Large Crimson SOS Button
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .shadow(12.dp, CircleShape)
                    .background(SenthurCrimson, CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                triggerStatus = true
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9952829670"))
                                context.startActivity(intent)
                            },
                            onTap = {
                                Toast
                                    .makeText(
                                        context,
                                        "Hold down SOS button for 2 seconds to dial safety dispatch!",
                                        Toast.LENGTH_SHORT
                                    )
                                    .show()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PRESS & HOLD", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("SOS", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    Text("TRIGGER DIAL", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (triggerStatus) {
                Text(
                    "Safety Dispatch Triggered to 9952829670!",
                    color = SenthurCrimson,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Text("24/7 EMERGENCY NUMBERS", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SenthurNavy, modifier = Modifier.padding(bottom = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9952829670"))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = SenthurGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Direct Line", color = Color.White, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val url = "https://api.whatsapp.com/send?phone=919952829670&text=SOS%20EMERGENCY%20Senthur%20Rider"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Message, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Safety protocols message card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Strict Safety Protocols Enforced", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 12.sp)
                    Text("• Verified driver licenses & driver profile histories\n• Exceptional hills driving training certificate\n• 24/7 active ride monitoring & safety telemetry", color = TextDark, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}


// ---------------- VISUAL tracking MAP SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationTrackingScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit
) {
    val trackingRide by viewModel.trackingRide.collectAsStateWithLifecycle()
    val progress by viewModel.trackingProgress.collectAsStateWithLifecycle()
    val speed by viewModel.trackingSpeed.collectAsStateWithLifecycle()
    val eta by viewModel.trackingEtaMinutes.collectAsStateWithLifecycle()
    val distance by viewModel.trackingDistanceKm.collectAsStateWithLifecycle()

    var zoomLevel by remember { mutableStateOf(1f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GPS Realtime Route", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
        ) {
            // Simulated visual map canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LiveLocationMap(
                    pickup = trackingRide?.pickup ?: "Theni",
                    drop = trackingRide?.dropoff ?: "Cumbum",
                    progress = progress,
                    zoomLevel = zoomLevel,
                    modifier = Modifier.fillMaxSize()
                )

                // Map HUD overlay buttons
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { zoomLevel = (zoomLevel + 0.1f).coerceAtMost(1.5f) },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = SenthurNavy)
                    }
                    IconButton(
                        onClick = { zoomLevel = (zoomLevel - 0.1f).coerceAtLeast(0.6f) },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = SenthurNavy)
                    }
                }
            }

            // Route telemetry dashboard summary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (trackingRide == null) {
                        Text(
                            "Select an active trip from Booking History to track live GPS telemetry.",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = TextLight,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        )
                    } else {
                        val ride = trackingRide!!
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("ACTIVE DISPATCH", color = SenthurGoldDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("${ride.pickup} ➔ ${ride.dropoff}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SenthurNavy)
                                Text("Chauffeur: ${ride.driverName}", fontSize = 12.sp, color = TextDark)
                            }

                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (ride.status == "Completed") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (progress >= 1.0f) "Completed" else "In COMMUTE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (ride.status == "Completed") Color(0xFF2E7D32) else Color(0xFFE65100)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(14.dp))

                        // Live statistics Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("SPEED", fontSize = 11.sp, color = TextLight)
                                Text("$speed km/h", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SenthurNavy)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("ETA", fontSize = 11.sp, color = TextLight)
                                Text(if (progress >= 1.0f) "0 mins" else "$eta mins", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SenthurNavy)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("REMAINING DISTANCE", fontSize = 11.sp, color = TextLight)
                                Text(if (progress >= 1.0f) "0.0 km" else "$distance km", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SenthurNavy)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveLocationMap(
    pickup: String,
    drop: String,
    progress: Float,
    zoomLevel: Float,
    modifier: Modifier = Modifier
) {
    // Elegant programmatical canvas representing a geographical grid map layout with curves and coordinates
    Canvas(modifier = modifier) {
        // Theme background (Water bodies & plain layout representation)
        drawRect(color = Color(0xFFE8F0F8))

        val width = size.width
        val height = size.height

        // Simulated secondary rivers or hills
        val hillPath1 = Path().apply {
            moveTo(0f, 0f)
            lineTo(width * 0.4f, 0f)
            quadraticTo(width * 0.2f, height * 0.25f, 0f, height * 0.3f)
            close()
        }
        drawPath(path = hillPath1, color = Color(0xFFD4E157).copy(alpha = 0.4f)) // Hills/Forest background representation

        // Roads
        val road1 = Path().apply {
            moveTo(width * 0.1f, height * 0.8f) // Theni (Bottom left)
            quadraticTo(
                width * 0.5f, height * 0.5f, // Periyakulam (Center)
                width * 0.85f, height * 0.2f // Cumbum/Bodi checkpost (Top Right)
            )
        }
        drawPath(
            path = road1,
            color = Color.White,
            style = Stroke(width = 24f * zoomLevel, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        drawPath(
            path = road1,
            color = Color.Gray,
            style = Stroke(
                width = 2f * zoomLevel,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )

        // Interpolate chauffeur moving position on road road1
        val startPoint = Offset(width * 0.1f, height * 0.8f)
        val controlPoint = Offset(width * 0.5f, height * 0.5f)
        val endPoint = Offset(width * 0.85f, height * 0.2f)

        // Quadratic Bezier interpolation formula
        val t = progress
        val carX = (1 - t) * (1 - t) * startPoint.x + 2 * (1 - t) * t * controlPoint.x + t * t * endPoint.x
        val carY = (1 - t) * (1 - t) * startPoint.y + 2 * (1 - t) * t * controlPoint.y + t * t * endPoint.y
        val carOffset = Offset(carX, carY)

        // Drawing pickup pin banner
        drawCircle(color = Color(0xFF2E7D32), radius = 10.dp.toPx(), center = startPoint)
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = startPoint)

        // Drawing drop destination pin banner
        drawCircle(color = Color(0xFFC62828), radius = 10.dp.toPx(), center = endPoint)
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = endPoint)

        // Draw animated moving car symbol
        drawCircle(color = SenthurNavy, radius = 12.dp.toPx(), center = carOffset)
        drawCircle(color = SenthurGold, radius = 7.dp.toPx(), center = carOffset)
    }
}


// ---------------- BOOKING HISTORY SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    viewModel: SenthurViewModel,
    onBack: () -> Unit,
    onTrackRide: (Booking) -> Unit
) {
    var selectedTabState by remember { mutableStateOf(0) } // 0 = Upcoming, 1 = Past
    val bookingsAll by viewModel.bookings.collectAsStateWithLifecycle(initialValue = emptyList())

    val filteredList = if (selectedTabState == 0) {
        bookingsAll.filter { it.status == "Confirmed" || it.status == "Pending" }
    } else {
        bookingsAll.filter { it.status == "Completed" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking History", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
        ) {
            TabRow(
                selectedTabIndex = selectedTabState,
                containerColor = Color.White,
                contentColor = SenthurNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabState]),
                        color = SenthurGold
                    )
                }
            ) {
                Tab(
                    selected = selectedTabState == 0,
                    onClick = { selectedTabState = 0 },
                    text = { Text("Active & Upcoming", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTabState == 1,
                    onClick = { selectedTabState = 1 },
                    text = { Text("Past/Completed", fontWeight = FontWeight.Bold) }
                )
            }

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No bookings matching selected status", color = TextLight)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredList) { b ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Trip ID: #SENT-0248${b.id}", fontSize = 11.sp, color = TextLight)
                                        Text("${b.pickup} ➔ ${b.dropoff}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SenthurNavy)
                                    }
                                    Text("₹${b.price.toInt()}", color = SenthurGoldDark, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = SenthurGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${b.date} at ${b.time}", fontSize = 12.sp, color = TextDark)
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = SenthurGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Driver: ${b.driverName} (${b.vehicleType})", fontSize = 12.sp, color = TextDark)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(SenthurGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(b.status.uppercase(), color = SenthurNavy, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (b.status != "Completed") {
                                            OutButton(
                                                label = "Delete",
                                                color = SenthurCrimson,
                                                onClick = { viewModel.deleteBooking(b.id) }
                                            )
                                            Button(
                                                onClick = { onTrackRide(b) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SenthurNavy),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("GPS TRACK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text("Completed Securely", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp)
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

@Composable
fun OutButton(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .border(1.dp, color, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}


// ---------------- ABOUT US SCREEN ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About Senthur Service", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SenthurNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SenthurCream)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Prominent Company Logo Medallion
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SenthurMedallionLogo(
                        modifier = Modifier.size(150.dp)
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "SENTHUR ACTING DRIVER SERVICE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SenthurOrange
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "We are a highly-rated personal chauffeur company specializing in the hills around Theni, Bodinayakanur, Cumbum, and Periyakulam. Built with robust safety protocols, our drivers are extensively trained in technical mountain maneuvers, ensuring complete peace of mind for every local passenger.",
                        fontSize = 13.sp,
                        color = TextDark,
                        lineHeight = 20.sp
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PHYSICAL OUTLET DETAILS", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = SenthurGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Theni Main Road,\nNear Old Bus Stand,\nTheni - 625531, Tamil Nadu.",
                            fontSize = 13.sp,
                            color = TextDark
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("OUR VERIFICATION CHECKS", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("✔ Comprehensive background checks including clean police records.\n✔ Mandatory years of experience in light and commercial driving.\n✔ Specialty certification in Hills driving including hairpin curve curves navigation.\n✔ Rigid compliance with passenger comfort parameters.", fontSize = 12.sp, color = TextDark)
                }
            }
        }
    }
}


// ---------------- PROFILE SETTINGS SCREEN ----------------

@Composable
fun ProfileScreen(
    viewModel: SenthurViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToEmergency: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SenthurCream)
            .padding(16.dp)
    ) {
        // Upper Profile Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SenthurNavy),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(SenthurGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SenthurNavy)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Anonymous Rider", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                Text("karthikda1234@gmail.com", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(SenthurGold.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Safety Tier Verified Client", color = SenthurGold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
        }

        Text("ACCOUNT & PREMIUM CONFIG", fontWeight = FontWeight.Bold, color = SenthurNavy, fontSize = 14.sp, modifier = Modifier.padding(bottom = 12.dp))

        // Profile Menu list items
        ProfileMenuRow(icon = Icons.Default.DirectionsCar, label = "Manage Booking History", onClick = onNavigateToHistory)
        ProfileMenuRow(icon = Icons.Default.Shield, label = "Emergency Safety Dispatcher", onClick = onNavigateToEmergency)
        ProfileMenuRow(icon = Icons.Default.Favorite, label = "Verified Driving safety logs", onClick = {})
        ProfileMenuRow(icon = Icons.Default.Language, label = "Translate (Tamil / English)", onClick = {})
        ProfileMenuRow(icon = Icons.Default.HelpOutline, label = "Help Center Support (24/7)", onClick = {})
    }
}

@Composable
fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = SenthurNavy, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(label, fontWeight = FontWeight.Medium, color = TextDark, fontSize = 14.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SenthurGold)
        }
    }
}

@Composable
fun SenthurMedallionLogo(
    modifier: Modifier = Modifier
) {
    val darkBronze = Color(0xFF452F0C)
    val midBronze = Color(0xFF7A5825)
    val lightGold = Color(0xFFFBD378)
    val richGold = Color(0xFFD4AF37)
    val goldAccent = Color(0xFFFFF4B8)
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(4.dp, CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(richGold, darkBronze)
                ),
                shape = CircleShape
            )
            .border(
                border = BorderStroke(2.dp, Brush.verticalGradient(listOf(goldAccent, darkBronze))),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val maxR = size.minDimension / 2f
            
            // Outer golden concentric rings
            drawCircle(
                color = lightGold.copy(alpha = 0.4f),
                radius = maxR - 4.dp.toPx(),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = darkBronze,
                radius = maxR - 6.dp.toPx(),
                style = Stroke(width = 1.5.dp.toPx())
            )
            
            // Gopuram template tower silhouette line art
            val gopuramColor = goldAccent.copy(alpha = 0.25f)
            val gY = centerY + maxR * 0.15f
            
            // Gopuram tiers
            drawRect(
                color = gopuramColor,
                topLeft = Offset(centerX - maxR * 0.42f, gY),
                size = androidx.compose.ui.geometry.Size(maxR * 0.84f, maxR * 0.14f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawRect(
                color = gopuramColor,
                topLeft = Offset(centerX - maxR * 0.32f, gY - maxR * 0.11f),
                size = androidx.compose.ui.geometry.Size(maxR * 0.64f, maxR * 0.11f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawRect(
                color = gopuramColor,
                topLeft = Offset(centerX - maxR * 0.22f, gY - maxR * 0.20f),
                size = androidx.compose.ui.geometry.Size(maxR * 0.44f, maxR * 0.09f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawRect(
                color = gopuramColor,
                topLeft = Offset(centerX - maxR * 0.12f, gY - maxR * 0.27f),
                size = androidx.compose.ui.geometry.Size(maxR * 0.24f, maxR * 0.07f),
                style = Stroke(width = 1.dp.toPx())
            )
            // Temple crown point
            drawLine(
                color = gopuramColor,
                start = Offset(centerX, gY - maxR * 0.34f),
                end = Offset(centerX, gY - maxR * 0.27f),
                strokeWidth = 1.dp.toPx()
            )
            
            // Vel (Sacred Spear) path
            val spearPath = Path().apply {
                val topY = centerY - maxR * 0.48f
                val bottomY = centerY + maxR * 0.18f
                val widthX = maxR * 0.22f
                
                moveTo(centerX, topY)
                cubicTo(centerX - widthX, topY + maxR * 0.20f, centerX - widthX, bottomY - maxR * 0.10f, centerX, bottomY)
                cubicTo(centerX + widthX, bottomY - maxR * 0.10f, centerX + widthX, topY + maxR * 0.20f, centerX, topY)
                close()
            }
            
            // Speat shaft
            drawLine(
                color = lightGold,
                start = Offset(centerX, centerY - maxR * 0.1f),
                end = Offset(centerX, centerY + maxR * 0.55f),
                strokeWidth = 2.5.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            
            // Base cap knob
            drawCircle(
                color = lightGold,
                radius = 3.dp.toPx(),
                center = Offset(centerX, centerY + maxR * 0.57f)
            )
            
            // Fill Vel with brass relief gradient
            drawPath(
                path = spearPath,
                brush = Brush.verticalGradient(
                    colors = listOf(goldAccent, richGold, darkBronze)
                )
            )
            
            // Mirror inner border
            drawPath(
                path = spearPath,
                color = goldAccent,
                style = Stroke(width = 1.2.dp.toPx())
            )
            
            // Peacock gold logo overlay representation (next to Vel)
            val peacockColor = goldAccent.copy(alpha = 0.82f)
            val pX = centerX - maxR * 0.28f
            val pY = centerY + maxR * 0.18f
            
            // Feathers loop
            drawCircle(
                color = peacockColor.copy(alpha = 0.45f),
                radius = maxR * 0.11f,
                center = Offset(pX - maxR * 0.08f, pY + maxR * 0.11f),
                style = Stroke(width = 0.8.dp.toPx())
            )
            // Peacock bird base
            val peacockBodyPath = Path().apply {
                moveTo(pX, pY)
                cubicTo(pX - maxR * 0.1f, pY + maxR * 0.04f, pX - maxR * 0.13f, pY + maxR * 0.22f, pX - maxR * 0.03f, pY + maxR * 0.25f)
                lineTo(pX, pY + maxR * 0.22f)
                cubicTo(pX + maxR * 0.04f, pY + maxR * 0.18f, pX + maxR * 0.04f, pY + maxR * 0.04f, pX, pY)
                close()
            }
            drawPath(peacockBodyPath, peacockColor)
            
            // Head and neck
            drawLine(
                color = peacockColor,
                start = Offset(pX, pY),
                end = Offset(pX + maxR * 0.02f, pY - maxR * 0.09f),
                strokeWidth = 1.8.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawCircle(
                color = peacockColor,
                radius = 2.5.dp.toPx(),
                center = Offset(pX + maxR * 0.02f, pY - maxR * 0.09f)
            )
            
            // Outer golden dot accents
            val dotRadius = maxR - 13.dp.toPx()
            for (angle in 0 until 360 step 15) {
                if (angle in 190..350 || angle in 10..170) continue
                val rad = Math.toRadians(angle.toDouble())
                val dotX = centerX + dotRadius * Math.cos(rad).toFloat()
                val dotY = centerY + dotRadius * Math.sin(rad).toFloat()
                drawCircle(
                    color = goldAccent.copy(alpha = 0.75f),
                    radius = 1.3.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }
            
            // Text rendering onto Native Canvas
            val nativeCanvas = drawContext.canvas.nativeCanvas
            
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#FF6D00") // Dynamic brand orange color
                textSize = 6.2.sp.toPx() // Adjusted size to fit "SENTHUR ACTING DRIVER SERVICE" perfectly along arc
                isAntiAlias = true
                typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD)
                letterSpacing = 0.08f
                textAlign = android.graphics.Paint.Align.CENTER
            }
            
            // Circular arc for curved top text
            val arcRad = maxR * 0.72f
            val topPathAndroid = android.graphics.Path().apply {
                addArc(
                    android.graphics.RectF(
                        centerX - arcRad, centerY - arcRad,
                        centerX + arcRad, centerY + arcRad
                    ),
                    200f, 140f
                )
            }
            
            nativeCanvas.drawTextOnPath(
                "SENTHUR ACTING DRIVER SERVICE",
                topPathAndroid,
                0f,
                0f,
                textPaint
            )
            
            // Bottom solid sub-text
            val bottomTextPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#FF6D00") // Dynamic brand orange color
                textSize = 7.5.sp.toPx()
                isAntiAlias = true
                typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
                letterSpacing = 0.18f
                textAlign = android.graphics.Paint.Align.CENTER
            }
            
            nativeCanvas.drawText(
                "TAMILNADU THENI",
                centerX,
                centerY + maxR * 0.76f,
                bottomTextPaint
            )
        }
    }
}
