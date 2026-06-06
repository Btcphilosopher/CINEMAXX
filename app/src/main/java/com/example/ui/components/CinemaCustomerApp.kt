package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BookingEntity
import com.example.data.model.LoyaltyEntity
import com.example.data.model.MovieEntity
import com.example.data.model.OrderItemEntity
import com.example.ui.CinemaScreen
import com.example.ui.CinemaViewModel
import com.example.ui.ConcessionItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Global static concession items
val CONCESSION_STORE = listOf(
    ConcessionItem("1", "Caramel Gold Popcorn", 8.99, "Popcorn", "https://images.unsplash.com/photo-1578242187013-4f1043f11e72?w=300&q=80"),
    ConcessionItem("2", "Sweet Cinema Popcorn", 7.99, "Popcorn", "https://images.unsplash.com/photo-1628155930542-3c7a64e2c833?w=300&q=80"),
    ConcessionItem("3", "Premium Nachos Extra Cheese", 9.99, "Snacks", "https://images.unsplash.com/photo-1513456852971-30c0b8199d4d?w=300&q=80"),
    ConcessionItem("4", "Craft Draft Cola", 5.49, "Drinks", "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=300&q=80"),
    ConcessionItem("5", "Glacial Slushy Blue Raspberry", 5.99, "Drinks", "https://images.unsplash.com/photo-1543157145-f78c636d023d?w=300&q=80"),
    ConcessionItem("6", "Flame-Grilled Angus Hot Dog", 11.49, "Hot Food", "https://images.unsplash.com/photo-1619740455993-9e612b1af08a?w=300&q=80"),
    ConcessionItem("7", "Classic Hot Chocolate fudge", 4.99, "Drinks", "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=300&q=80"),
    ConcessionItem("8", "A5 Wagyu Sliders (VIP Dining)", 24.99, "VIP Dining", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&q=80")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinemaCustomerApp(
    viewModel: CinemaViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val loyalty by viewModel.loyaltyProfile.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val movies by viewModel.movies.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentScreen != CinemaScreen.Admin && currentScreen !is CinemaScreen.Booking) {
                CinemaBottomBar(currentScreen) { screen ->
                    viewModel.navigateTo(screen)
                }
            }
        },
        containerColor = CinemaObsidian,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is CinemaScreen.Home -> {
                    HomeScreen(
                        viewModel = viewModel,
                        movies = movies,
                        loyalty = loyalty,
                        onMovieClick = { viewModel.navigateTo(CinemaScreen.MovieDetail(it)) }
                    )
                }
                is CinemaScreen.MovieDetail -> {
                    val film = movies.find { it.id == screen.movieId }
                    if (film != null) {
                        MovieDetailScreen(
                            movie = film,
                            onBack = { viewModel.navigateTo(CinemaScreen.Home) },
                            onBookClick = { viewModel.navigateTo(CinemaScreen.Booking(film.id)) }
                        )
                    } else {
                        // Fallback
                        viewModel.navigateTo(CinemaScreen.Home)
                    }
                }
                is CinemaScreen.Booking -> {
                    val film = movies.find { it.id == screen.movieId }
                    if (film != null) {
                        BookingSeatScreen(
                            viewModel = viewModel,
                            movie = film,
                            onBack = { viewModel.navigateTo(CinemaScreen.MovieDetail(film.id)) },
                            onSuccess = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Tickets booked successfully! Added to digital wallet.")
                                }
                            }
                        )
                    }
                }
                is CinemaScreen.Cart -> {
                    ConcessionsScreen(
                        viewModel = viewModel,
                        loyalty = loyalty,
                        orders = orders,
                        onCheckoutComplete = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Concession order placed successfully!")
                            }
                        }
                    )
                }
                is CinemaScreen.Wallet -> {
                    DigitalWalletScreen(
                        viewModel = viewModel,
                        loyalty = loyalty,
                        bookings = bookings,
                        onRefundClick = { bookingId ->
                            viewModel.deleteBooking(bookingId)
                            scope.launch {
                                snackbarHostState.showSnackbar("Booking refunded to original payment method.")
                            }
                        },
                        onUpgradeTier = { tier ->
                            viewModel.upgradeMembershipState(tier)
                            scope.launch {
                                snackbarHostState.showSnackbar("Upgraded to $tier Tier successfully!")
                            }
                        }
                    )
                }
                is CinemaScreen.Admin -> {
                    AdminManagementPortal(
                        viewModel = viewModel,
                        orders = orders,
                        bookings = bookings
                    )
                }
                is CinemaScreen.Future -> {
                    Future2030Screen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

// Custom Bottom Navigation Bar
@Composable
fun CinemaBottomBar(
    currentScreen: CinemaScreen,
    onTabSelected: (CinemaScreen) -> Unit
) {
    NavigationBar(
        containerColor = CinemaGlassCard,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cinemaxx_bottom_navbar")
    ) {
        NavigationBarItem(
            selected = currentScreen is CinemaScreen.Home || currentScreen is CinemaScreen.MovieDetail,
            onClick = { onTabSelected(CinemaScreen.Home) },
            icon = { Icon(Icons.Default.Movie, contentDescription = "Discover") },
            label = { Text("Discover") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CinemaGold,
                selectedTextColor = CinemaGold,
                indicatorColor = CinemaCharcoal,
                unselectedIconColor = CinemaSlateGray,
                unselectedTextColor = CinemaSlateGray
            )
        )
        NavigationBarItem(
            selected = currentScreen is CinemaScreen.Cart,
            onClick = { onTabSelected(CinemaScreen.Cart) },
            icon = { Icon(Icons.Default.Fastfood, contentDescription = "Concessions") },
            label = { Text("Concessions") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CinemaGold,
                selectedTextColor = CinemaGold,
                indicatorColor = CinemaCharcoal,
                unselectedIconColor = CinemaSlateGray,
                unselectedTextColor = CinemaSlateGray
            )
        )
        NavigationBarItem(
            selected = currentScreen is CinemaScreen.Wallet,
            onClick = { onTabSelected(CinemaScreen.Wallet) },
            icon = { Icon(Icons.Default.Wallet, contentDescription = "Wallet") },
            label = { Text("Wallet") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CinemaGold,
                selectedTextColor = CinemaGold,
                indicatorColor = CinemaCharcoal,
                unselectedIconColor = CinemaSlateGray,
                unselectedTextColor = CinemaSlateGray
            )
        )
        NavigationBarItem(
            selected = currentScreen is CinemaScreen.Future,
            onClick = { onTabSelected(CinemaScreen.Future) },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "2030 Future") },
            label = { Text("2030 Tech") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CinemaGold,
                selectedTextColor = CinemaGold,
                indicatorColor = CinemaCharcoal,
                unselectedIconColor = CinemaSlateGray,
                unselectedTextColor = CinemaSlateGray
            )
        )
        NavigationBarItem(
            selected = currentScreen is CinemaScreen.Admin,
            onClick = { onTabSelected(CinemaScreen.Admin) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Portal") },
            label = { Text("Staff Portal") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CinemaGold,
                selectedTextColor = CinemaGold,
                indicatorColor = CinemaCharcoal,
                unselectedIconColor = CinemaSlateGray,
                unselectedTextColor = CinemaSlateGray
            )
        )
    }
}

// 1. HOME SCREEN (Cinema chain showcase, Recommended Films (AI recommendations), Featured/Coming Soon, Special Events)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: CinemaViewModel,
    movies: List<MovieEntity>,
    loyalty: LoyaltyEntity?,
    onMovieClick: (String) -> Unit
) {
    val selectedCinema by viewModel.selectedCinema.collectAsState()
    val selectedCinemaOccupancy by viewModel.selectedCinemaOccupancy.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var isCinemaSelectorExpanded by remember { mutableStateOf(false) }

    val cinemas = listOf(
        "London Leicester Square (IMAX)",
        "New York Times Square (Dolby Cinema)",
        "Los Angeles Sunset Strip (ScreenX)",
        "Tokyo Shibuya Entertainment Hub"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // App header with brand logo & dynamic greeting
        item {
            val initials = remember(loyalty?.memberName) {
                val name = loyalty?.memberName ?: "Guest"
                val parts = name.split(" ").filter { it.isNotBlank() }
                if (parts.size >= 2) {
                    "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}".uppercase()
                } else {
                    parts.firstOrNull()?.take(2)?.uppercase() ?: "GU"
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val locationText = remember(selectedCinema) {
                        if (selectedCinema.lowercase().contains("new york") || selectedCinema.lowercase().contains("times square")) {
                            "TIMES SQUARE, NYC"
                        } else if (selectedCinema.lowercase().contains("london")) {
                            "LEICESTER SQUARE, LDN"
                        } else if (selectedCinema.lowercase().contains("los angeles")) {
                            "SUNSET STRIP, LA"
                        } else if (selectedCinema.lowercase().contains("tokyo")) {
                            "SHIBUYA, TOK"
                        } else {
                            "CINEMAXX VENUE"
                        }
                    }
                    Text(
                        text = locationText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = CinemaSlateGray,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            append("CINEMAXX")
                            pushStyle(style = androidx.compose.ui.text.SpanStyle(color = Color(0xFFFF3B30)))
                            append(".")
                            pop()
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
                // Loyalty and profile badge matching design HTML
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.navigateTo(CinemaScreen.Wallet) },
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaCharcoal),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, Color(0xFF2D3135), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color(0xFFFF3B30), CircleShape)
                            .clickable { viewModel.navigateTo(CinemaScreen.Wallet) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF4A0E0B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Cinema Finder & Facility indicator CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("cinema_selector_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = CinemaGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Your Local Cinema",
                                style = MaterialTheme.typography.labelLarge,
                                color = CinemaSlateGray
                            )
                        }
                        TextButton(onClick = { isCinemaSelectorExpanded = !isCinemaSelectorExpanded }) {
                            Text("Change", color = CinemaGold)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = CinemaGold)
                        }
                    }

                    Text(
                        text = selectedCinema,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    DropdownMenu(
                        expanded = isCinemaSelectorExpanded,
                        onDismissRequest = { isCinemaSelectorExpanded = false },
                        modifier = Modifier.background(CinemaCharcoal)
                    ) {
                        cinemas.forEach { cinema ->
                            DropdownMenuItem(
                                text = { Text(cinema, color = Color.White) },
                                onClick = {
                                    viewModel.selectCinema(cinema)
                                    isCinemaSelectorExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Features/Facilities row with Accessibility guidelines
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FacilityChip(icon = Icons.Default.LocalParking, text = "Parking Available")
                            FacilityChip(icon = Icons.Default.Accessible, text = "ADA Access")
                            FacilityChip(icon = Icons.Default.CircleNotifications, text = "NFC Gate")
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Live Occupancy",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaSlateGray
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (selectedCinemaOccupancy > 80) Color.Red else Color.Green)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$selectedCinemaOccupancy% Full",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Bar for Discovery
        item {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .testTag("film_search_bar"),
                placeholder = { Text("Search 2030 blockbusters, genres, cast...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CinemaSlateGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CinemaCharcoal,
                    unfocusedContainerColor = CinemaCharcoal,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = CinemaGold,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        // Featured Flagship Film Hero Banner (Interstellar II) inspired by the theme design Specs
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF1C1F22))
                    .border(1.dp, Color(0xFF2D3135), RoundedCornerShape(32.dp))
                    .clickable {
                        // Find a sci-fi/featured movie to navigate to as an example
                        val firstMovie = movies.firstOrNull { it.genres.contains("Sci-Fi") || it.section == "featured" }
                        if (firstMovie != null) {
                            onMovieClick(firstMovie.id)
                        } else if (movies.isNotEmpty()) {
                            onMovieClick(movies.first().id)
                        }
                    }
            ) {
                // Background Gradient visual art
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xFF0F1113).copy(alpha = 0.95f)),
                                startY = 100f
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.alpha(0.35f)
                        ) {
                            // Video play button layout from design html
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(4.dp, Color.White, CircleShape)
                                    .padding(start = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Streaming 2030 Original",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                color = Color.White,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }

                // Info overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFF3B30), RoundedCornerShape(100.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "IMAX",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(100.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "4DX",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "INTERSTELLAR II",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Dir. Christopher Nolan • Sci-Fi • 2h 45m",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Section: SPECIAL EVENT - Cinema Live Simulation (Sports, Concerts)
        val specialEvents = movies.filter { it.section == "featured" && it.genres.contains("Event") || it.id == "formula1_live" }
        if (specialEvents.isNotEmpty()) {
            item {
                Text(
                    text = "🌟 Live Luxury Events (2030 ScreenX)",
                    style = MaterialTheme.typography.titleLarge,
                    color = CinemaNeonCyan,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = specialEvents) { event ->
                        LiveEventCard(event = event, onClick = { onMovieClick(event.id) })
                    }
                }
            }
        }

        // Filtered movies based on query
        val listToUse = if (searchQuery.isNotEmpty()) {
            movies.filter { it.title.contains(searchQuery, ignoreCase = true) || it.director.contains(searchQuery, ignoreCase = true) || it.genres.any { g -> g.contains(searchQuery, ignoreCase = true) } }
        } else movies

        // Section: FEATURED / BOOKING HEROES
        val featuredFilms = listToUse.filter { it.section == "featured" && it.id != "formula1_live" }
        if (featuredFilms.isNotEmpty()) {
            item {
                Text(
                    text = "🔥 Featured CinemaXX Blockbusters",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = featuredFilms) { film ->
                        FeaturedFilmItem(film = film, onClick = { onMovieClick(film.id) })
                    }
                }
            }
        }

        // Section: RECOMENDED BY SMART PERSONALISATION ENGINE (using previous selections and loyalty badge)
        val recommendedFilms = listToUse.filter { it.section == "recommended" || it.id == "retro_interstellar" }
        if (recommendedFilms.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = CinemaGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Smart For You (AI Recommended)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = "99.8% Match",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = recommendedFilms) { film ->
                        TrendingFilmCard(film = film, onClick = { onMovieClick(film.id) })
                    }
                }
            }
        }

        // Section: TRENDING / COMING SOON
        val trendingFilms = listToUse.filter { it.section == "trending" || it.section == "coming_soon" }
        if (trendingFilms.isNotEmpty()) {
            item {
                Text(
                    text = "📈 Hot & Trending Worldwide",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = trendingFilms) { film ->
                        TrendingFilmCard(film = film, onClick = { onMovieClick(film.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun FacilityChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(CinemaObsidian, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = text, tint = CinemaSlateGray, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray, fontSize = 10.sp)
    }
}

@Composable
fun FeaturedFilmItem(film: MovieEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(200.dp)
            .clickable { onClick() }
            .testTag("featured_film_${film.id}"),
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Backdrop Image with loading fallback
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(film.backdropUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = film.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic background scrim to assure text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
            )

            // Rating / Formats badges overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .background(CinemaGold, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = film.rating,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaObsidian,
                        fontWeight = FontWeight.Black
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "8K Premium",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaNeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Info display at the bottom of the card
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = film.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Time",
                        tint = CinemaSlateGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = film.runtime,
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaSlateGray
                    )
                }
            }
        }
    }
}

@Composable
fun LiveEventCard(event: MovieEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(320.dp)
            .height(210.dp)
            .clickable { onClick() }
            .testTag("live_event_${event.id}"),
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, CinemaNeonCyan)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(event.backdropUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = event.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f))
                        )
                    )
            )

            // Pulse glowing Live Indicator overlay
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "alpha"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Red.copy(alpha = pulseAlpha), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE HIGH-TECH EVENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ScreenX Atmos",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaNeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "Event",
                        tint = CinemaNeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "VIP Access Includes exclusive drinks",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaSlateGray
                    )
                }
            }
        }
    }
}

@Composable
fun TrendingFilmCard(film: MovieEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .height(290.dp)
            .clickable { onClick() }
            .testTag("trending_film_${film.id}"),
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(film.posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = film.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Render dynamic score indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = "Score", tint = CinemaGold, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = film.popularity.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = film.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = film.genres.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaSlateGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Format type overlay
                Text(
                    text = if (film.formats.contains("IMAX")) "IMAX Ultra" else "Digital 4K",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


// 2. FILM DETAILS (Synopses, trailer, formats, cast, director, deep showtime selection setup)
@Composable
fun MovieDetailScreen(
    movie: MovieEntity,
    onBack: () -> Unit,
    onBookClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("movie_detail_${movie.id}")
            .background(CinemaObsidian)
    ) {
        // Hero poster backdrop
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(movie.backdropUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CinemaObsidian)
                            )
                        )
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .background(CinemaCharcoal.copy(alpha = 0.8f), CircleShape)
                        .testTag("back_button_from_detail")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        }

        // Title and formats
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(CinemaGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(movie.rating, color = CinemaObsidian, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Black)
                    }

                    Text(
                        text = movie.runtime,
                        color = CinemaSlateGray,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "⭐ ${movie.popularity}",
                        color = CinemaGold,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Supported format pill list
                Text(
                    text = "Screen Formats",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    movie.formats.forEach { format ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, CinemaGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .background(CinemaCharcoal)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = format,
                                color = CinemaGold,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Synopsis and Cast Crew
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Text(
                    text = "Synopsis",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaSlateGray,
                    textAlign = TextAlign.Justify,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Divider(color = CinemaCharcoal)

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Director", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                        Text(movie.director, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Release Date", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                        Text(movie.releaseDate, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Starring Cast", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                Text(
                    text = movie.cast.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(40.dp))

                // BOOK TICKETS TRIGGER BUTTON
                Button(
                    onClick = onBookClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("book_tickets_trigger_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = "Booking Logo", tint = CinemaObsidian)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SELECT SEATS & SHOWTIMES",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaObsidian,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}


// 3. BOOKING SCREEN (Cinema Selection, date selector, format picker, and custom Interactive Seat Map!)
@Composable
fun BookingSeatScreen(
    viewModel: CinemaViewModel,
    movie: MovieEntity,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val selectedCinema by viewModel.selectedCinema.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedShowtime by viewModel.selectedShowtime.collectAsState()
    val selectedFormat by viewModel.selectedFormat.collectAsState()
    val selectedSeats by viewModel.selectedSeats.collectAsState()
    val occupiedSeats by viewModel.occupiedSeats.collectAsState()
    val ticketType by viewModel.ticketType.collectAsState()

    val dates = listOf("Today, Jun 6", "Sun, Jun 7", "Mon, Jun 8", "Tue, Jun 9")
    val times = listOf("11:00", "14:30", "16:45", "19:30", "22:15")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .testTag("booking_seat_screen_${movie.id}"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // App header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(CinemaCharcoal, CircleShape)
                        .testTag("back_to_movie_detail")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedCinema,
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaSlateGray
                    )
                }
            }
        }

        // Date selection
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Select Date", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    dates.forEach { date ->
                        val isSelected = date == selectedDate
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) CinemaGold else CinemaCharcoal, RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectDate(date) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = date,
                                color = if (isSelected) CinemaObsidian else Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Screening times selection
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Selected Showtime", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    times.forEach { time ->
                        val isSelected = time == selectedShowtime
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) CinemaGold else CinemaCharcoal, RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectShowtime(time) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = time,
                                color = if (isSelected) CinemaObsidian else Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Screen Format options
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Available Screen Formats", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    movie.formats.forEach { f ->
                        val isSelected = f == selectedFormat
                        Box(
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) CinemaGold else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .background(CinemaCharcoal, RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectFormat(f) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = f,
                                color = if (isSelected) CinemaGold else Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Interactive Seat Map Grid with dynamic canvas drawing of the Stage screen!
        item {
            Text(
                text = "Interactive Smart Seating Area",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )

            // DRAW SCREEN OR IMPERATIVE CANVAS ARC
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .drawBehind {
                        // Drawing curved silver screens arc (representing the screen at the top)
                        val path = Path().apply {
                            moveTo(size.width * 0.1f, size.height * 0.8f)
                            quadraticTo(
                                size.width * 0.5f,
                                size.height * 0.1f,
                                size.width * 0.9f,
                                size.height * 0.8f
                            )
                        }
                        // Draw glow shadow
                        drawPath(
                            path = path,
                            color = CinemaGold.copy(alpha = 0.3f),
                            style = Stroke(width = 12f)
                        )
                        drawPath(
                            path = path,
                            color = CinemaNeonCyan,
                            style = Stroke(width = 4f)
                        )
                    }
            ) {
                Text(
                    text = "SCREEN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = CinemaNeonCyan,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    letterSpacing = 4.sp
                )
            }
        }

        // Seat Grid Layout (A1 to J12)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rowsList = listOf("A", "B", "C", "D", "E", "F", "G", "H", "J")
                rowsList.forEach { rowLetter ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (seatNo in 1..12) {
                            val seatCode = "$rowLetter$seatNo"
                            val isOccupied = occupiedSeats.contains(seatCode)
                            val isSelected = selectedSeats.contains(seatCode)

                            // Styling seat categories (wheelchair vs luxury vip vs standard)
                            val seatColor = when {
                                isOccupied -> CinemaSlateGray.copy(alpha = 0.2f)
                                isSelected -> CinemaGold
                                rowLetter in listOf("A", "B") -> Color(0xFF00E5FF) // Accessibility cyan
                                rowLetter in listOf("H", "J") -> Color(0xFFFF4081) // VIP pink
                                else -> Color.White.copy(alpha = 0.5f) // Standard
                            }

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(seatColor)
                                    .clickable(enabled = !isOccupied) {
                                        viewModel.toggleSeatSelection(seatCode)
                                    }
                                    .testTag("seat_$seatCode"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (rowLetter in listOf("A", "B") && !isOccupied && !isSelected) {
                                    Icon(
                                        Icons.Default.Accessible,
                                        contentDescription = "Wheelchair",
                                        tint = CinemaObsidian,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (rowLetter in listOf("H", "J") && !isOccupied && !isSelected) {
                                    Icon(
                                        Icons.Default.WorkspacePremium,
                                        contentDescription = "VIP",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                } else {
                                    Text(
                                        text = seatNo.toString(),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected || isOccupied) CinemaObsidian else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Legend details
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                LegendItem(color = Color.White.copy(alpha = 0.5f), text = "Standard")
                LegendItem(color = Color(0xFF00E5FF), text = "Wheelchair")
                LegendItem(color = Color(0xFFFF4081), text = "VIP Recliner")
                LegendItem(color = CinemaGold, text = "Selected")
                LegendItem(color = CinemaSlateGray.copy(alpha = 0.2f), text = "Sold")
            }
        }

        // Checkout drawer / Total breakdown summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("checkout_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ticket Tier Selector:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaSlateGray
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TicketTypeChip(text = "Adult", isSelected = ticketType == "Adult") { viewModel.selectTicketType("Adult") }
                            TicketTypeChip(text = "VIP Bundle", isSelected = ticketType == "VIP Bundle") { viewModel.selectTicketType("VIP Bundle") }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = CinemaObsidian)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Selected Seats: ${if (selectedSeats.isEmpty()) "None" else selectedSeats.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            val priceBreakdown = selectedSeats.fold(0.0) { sum, seat -> sum + viewModel.getSeatPrice(seat) }
                            Text(
                                text = "Base Price: $${String.format(Locale.US, "%.2f", priceBreakdown)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaSlateGray
                            )
                        }

                        val totalPriceCalculated = selectedSeats.fold(0.0) { sum, seat -> sum + viewModel.getSeatPrice(seat) }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Outlay", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", totalPriceCalculated)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CinemaGold,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.purchaseTickets(movie) {
                                onSuccess()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaGold),
                        enabled = selectedSeats.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_booking_seat_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = "Pay", tint = CinemaObsidian)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INSTANT TICKET BOOKING",
                            color = CinemaObsidian,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray, fontSize = 9.sp)
    }
}

@Composable
fun TicketTypeChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (isSelected) CinemaGold else CinemaObsidian, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) CinemaObsidian else Color.White,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}


// 4. CONCESSIONS & FOOD ORDERING SCREEN (Caramel popcorn, Angus Hot Dog, checkout and pickup/seat-delivery options)
@Composable
fun ConcessionsScreen(
    viewModel: CinemaViewModel,
    loyalty: LoyaltyEntity?,
    orders: List<OrderItemEntity>,
    onCheckoutComplete: () -> Unit
) {
    val cart by viewModel.cartItems.collectAsState()
    var deliveryMethod by remember { mutableStateOf("Seat Delivery") } // "Seat Delivery" or "Pickup Scheduling"
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .testTag("concessions_screen"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
    ) {
        item {
            Text(
                text = "CinemaXX Concessions",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                text = "Order treats right to your screening seat",
                style = MaterialTheme.typography.bodyMedium,
                color = CinemaSlateGray
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Active preps tracking (retrieved from ROOM Database!)
        if (orders.isNotEmpty()) {
            item {
                Text(
                    text = "🍳 Active Food Deliveries",
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaNeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(orders) { o ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(o.itemName, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Method: ${o.deliveryMethod} • Status: ${o.status}", style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    when (o.status) {
                                        "Completed" -> Color.Green.copy(alpha = 0.2f)
                                        "Preparing" -> Color.Yellow.copy(alpha = 0.2f)
                                        else -> Color.Gray.copy(alpha = 0.2f)
                                    },
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = o.status,
                                color = when (o.status) {
                                    "Completed" -> Color.Green
                                    "Preparing" -> Color.Yellow
                                    else -> Color.White
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { viewModel.clearAllConcessions() }) {
                        Text("Clear culinary history", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Selection Menu List
        item {
            Text(
                text = "🍿 Cinematic Menu Specialties",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(CONCESSION_STORE) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.imageRes)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaSlateGray
                        )
                        Text(
                            text = "$${item.price}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Add/Remove buttons
                    val quantity = cart[item] ?: 0
                    if (quantity == 0) {
                        Button(
                            onClick = { viewModel.addToCart(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaGold),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_concession_${item.id}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ADD", color = CinemaObsidian, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.removeFromCart(item) }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Minus", tint = CinemaGold)
                            }
                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(onClick = { viewModel.addToCart(item) }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Plus", tint = CinemaGold)
                            }
                        }
                    }
                }
            }
        }

        // Cart Checkout Details
        if (cart.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("cart_drawer_card"),
                    colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                    border = BorderStroke(1.dp, CinemaGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Culinary Delivery Scheme", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (deliveryMethod == "Seat Delivery") CinemaGold else CinemaObsidian, RoundedCornerShape(8.dp))
                                    .clickable { deliveryMethod = "Seat Delivery" }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Delivery to Seat", color = if (deliveryMethod == "Seat Delivery") CinemaObsidian else Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (deliveryMethod == "Pickup Scheduling") CinemaGold else CinemaObsidian, RoundedCornerShape(8.dp))
                                    .clickable { deliveryMethod = "Pickup Scheduling" }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Express counter pickup", color = if (deliveryMethod == "Pickup Scheduling") CinemaObsidian else Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Price details
                        val totalInCartMoney = cart.entries.fold(0.0) { sum, entry -> sum + (entry.key.price * entry.value) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Concessions Balance", style = MaterialTheme.typography.bodyMedium, color = CinemaSlateGray)
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", totalInCartMoney)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = CinemaGold,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.checkoutConcessions(deliveryMethod) {
                                    onCheckoutComplete()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaGold),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("concessions_checkout_action_button")
                        ) {
                            Text("ORDER MEAL AND EARN POINTS", color = CinemaObsidian, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}


// 5. WALLET & MEMBERSHIP TIERS (Digital ticket wallet representation, simulated apple wallet save trigger, upgrade membership tiers dialog)
@Composable
fun DigitalWalletScreen(
    viewModel: CinemaViewModel,
    loyalty: LoyaltyEntity?,
    bookings: List<BookingEntity>,
    onRefundClick: (String) -> Unit,
    onUpgradeTier: (String) -> Unit
) {
    var showUpgradeDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .testTag("digital_wallet_screen"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
    ) {
        item {
            Text(
                text = "CinemaXX Digital Wallet",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                text = "Store loyalty pass codes, ticket details, and food receipts offline",
                style = MaterialTheme.typography.bodyMedium,
                color = CinemaSlateGray
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Loyalty Card representation
        item {
            if (loyalty != null) {
                LoyaltyPassCard(
                    loyalty = loyalty,
                    onUpgradeClick = { showUpgradeDialog = true }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "🎟️ Your Active Cinema Passes",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (bookings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = "No tickets", tint = CinemaSlateGray, modifier = Modifier.size(60.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No active bookings found", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(
                            text = "Browse current films on the home tab!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaSlateGray
                        )
                    }
                }
            }
        } else {
            items(bookings) { booking ->
                DigitalAdmissionTicket(
                    booking = booking,
                    onRefund = { onRefundClick(booking.bookingId) }
                )
            }
        }
    }

    // Dynamic membership tier selector dialog
    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            title = { Text("Select 2030 Tier Level", color = Color.White, fontWeight = FontWeight.Bold) },
            containerColor = CinemaCharcoal,
            text = {
                Column {
                    TierSelectOption(
                        title = "Standard Tier (Bronze)",
                        details = "Free • Earn points on purchases • 1.0x multipliers",
                        isSelected = loyalty?.membershipTier == "Standard",
                        color = Color(0xFFCD7F32)
                    ) {
                        onUpgradeTier("Standard")
                        showUpgradeDialog = false
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TierSelectOption(
                        title = "Premium Golden Pass",
                        details = "$15/mo • 1.5x points multiplier • 20% concessions discount",
                        isSelected = loyalty?.membershipTier == "Premium",
                        color = CinemaGold
                    ) {
                        onUpgradeTier("Premium")
                        showUpgradeDialog = false
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TierSelectOption(
                        title = "Platinum Cinematic Infinite",
                        details = "$30/mo • UNLIMITED Movies • Unlimited free poporn • VIP seat prioritization",
                        isSelected = loyalty?.membershipTier == "Platinum",
                        color = CinemaNeonCyan
                    ) {
                        onUpgradeTier("Platinum")
                        showUpgradeDialog = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUpgradeDialog = false }) {
                    Text("Close", color = CinemaGold)
                }
            }
        )
    }
}

@Composable
fun LoyaltyPassCard(
    loyalty: LoyaltyEntity,
    onUpgradeClick: () -> Unit
) {
    val tierColor = when (loyalty.membershipTier) {
        "Platinum" -> CinemaNeonCyan
        "Premium" -> CinemaGold
        else -> Color(0xFFCD7F32)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("loyalty_pass_metallic_card"),
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
        border = BorderStroke(2.dp, Brush.linearGradient(listOf(tierColor, Color.Transparent, tierColor)))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("CINEMAXX PASS", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray, letterSpacing = 2.sp)
                    Text(
                        text = loyalty.memberName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }

                Box(
                    modifier = Modifier
                        .background(tierColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = loyalty.membershipTier.uppercase(),
                        color = tierColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("CURRENT LOYALTY POINTS", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                    Text(
                        text = "${loyalty.currentPoints} Pts",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CinemaGold,
                        fontWeight = FontWeight.Black
                    )
                }

                Button(
                    onClick = onUpgradeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = tierColor),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("UPGRADE PLAN", color = CinemaObsidian, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simulated magnetic barcode track scanner for NFC entry gate
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(Color.Black, RoundedCornerShape(8.dp))
                    .drawBehind {
                        // Drawing vertical barcode bars with Canvas
                        val barCount = 40
                        val barWidth = size.width / barCount
                        for (i in 0 until barCount) {
                            if (i % 3 != 0) {
                                drawRect(
                                    color = Color.White.copy(alpha = if (i % 2 == 0) 0.9f else 0.4f),
                                    topLeft = Offset(i * barWidth, 0f),
                                    size = Size(barWidth * 1.5f, size.height)
                                )
                            }
                        }
                    }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "NFC PASS • TAP ON GATE TO INGEST",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = CinemaSlateGray,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun TierSelectOption(
    title: String,
    details: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(if (isSelected) CinemaObsidian else Color.Transparent, RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = if (isSelected) CinemaGold else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text(details, style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)
        }
    }
}

@Composable
fun DigitalAdmissionTicket(
    booking: BookingEntity,
    onRefund: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .testTag("ticket_${booking.bookingId}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(booking.moviePoster)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(70.dp)
                        .height(100.dp)
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = booking.movieTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Format: ${booking.format}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.cinemaName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaSlateGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = booking.showtime,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = CinemaObsidian)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CONFIRMED SEATS", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                    Text(booking.seats.joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("BOOKING ID", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                    Text(booking.bookingId, style = MaterialTheme.typography.bodyMedium, color = CinemaGold, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Scanner QR code or barcode
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Drawing dynamic QR or Bar Code blocks with native Canvas!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val codeBlocks = 64
                    val blockWidth = size.width / codeBlocks
                    for (i in 0 until codeBlocks) {
                        // random pattern mock algorithm
                        val state = (i.hashCode() + booking.bookingId.hashCode()) % 5 != 0
                        if (state) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(i * blockWidth, 0f),
                                size = Size(blockWidth * 1.5f, size.height)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onRefund) {
                    Text("Cancel & Refund", color = Color.Red, style = MaterialTheme.typography.labelSmall)
                }

                // Apple or Google Wallet integrations layout
                Row(
                    modifier = Modifier
                        .background(Color.Black, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Download, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add to Google Wallet", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


// 6. STAFF & DEPLOYMENT PORTAL (Ticket scans, kitchen prep, custom canvas revenue sales chart reporting analytics)
@Composable
fun AdminManagementPortal(
    viewModel: CinemaViewModel,
    orders: List<OrderItemEntity>,
    bookings: List<BookingEntity>
) {
    var selectedTab by remember { mutableStateOf("Revenue") } // "Revenue", "Concession Prep", "Direct Seating"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .padding(16.dp)
            .testTag("admin_portal_view")
    ) {
        Text("CinemaXX Executive Dashboard", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Black)
        Text("Real-time live telemetry statistics & venue diagnostics", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Revenue", "Concession Prep", "Direct Seating").forEach { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSelected) CinemaGold else CinemaCharcoal, RoundedCornerShape(8.dp))
                        .clickable { selectedTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) CinemaObsidian else Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            "Revenue" -> {
                Text("Sales Forecasting Analytics (Custom Canvas Chart)", style = MaterialTheme.typography.titleMedium, color = CinemaNeonCyan, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                // Custom Canvas Drawing for executive chart visualization
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(CinemaCharcoal, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw grid lines
                        val gridCount = 4
                        val depthHeight = size.height / gridCount
                        for (i in 0..gridCount) {
                            drawLine(
                                color = CinemaSlateGray.copy(alpha = 0.1f),
                                start = Offset(0f, i * depthHeight),
                                end = Offset(size.width, i * depthHeight),
                                strokeWidth = 2f
                            )
                        }

                        // Coordinates for points representing cash sales $10k, $18k, $12k, $30k, $25k, $40k
                        val sales = listOf(10f, 18f, 12f, 30f, 25f, 40f)
                        val maxSaleValue = 50f
                        val segmentWidth = size.width / (sales.size - 1)
                        val points = sales.mapIndexed { idx, value ->
                            Offset(
                                x = idx * segmentWidth,
                                y = size.height - (value / maxSaleValue) * size.height
                            )
                        }

                        // Drawing line with stroke shading
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = CinemaGold,
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 6f
                            )
                        }

                        // Draw golden neon glowing vertices
                        points.forEach { point ->
                            drawCircle(
                                color = CinemaNeonCyan,
                                radius = 8f,
                                center = point
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Numerical Diagnostics values
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExecutiveKpiCard(title = "Daily Revenue", value = "$148,320.00", percentage = "+14.3%", modifier = Modifier.weight(1f))
                    ExecutiveKpiCard(title = "Concession Sales", value = "$38,450.00", percentage = "+8.9%", modifier = Modifier.weight(1f))
                }
            }

            "Concession Prep" -> {
                Text("Back-of-House Kitchen Dispatch", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                if (orders.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Text("No active culinary orders to prepare.", color = CinemaSlateGray, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(orders) { o ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(o.itemName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("Item Price: $${o.itemPrice} • Status: ${o.status}", style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)
                                    }

                                    if (o.status != "Completed") {
                                        Button(
                                            onClick = {
                                                run {
                                                    viewModel.updateOrderStatus(o.itemId, "Completed")
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CinemaGold)
                                        ) {
                                            Text("Mark Complete", color = CinemaObsidian, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Green)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Direct Seating" -> {
                Text("Dynamic Occupancy Analytics", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                if (bookings.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Text("No active bookings scanned in.", color = CinemaSlateGray, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Text("Ticket Admission Scanner (Simulate checkout entries)", style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookings) { b ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(b.movieTitle, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("Seats: ${b.seats.joinToString(", ")} • ${b.cinemaName}", style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)
                                    }

                                    Button(
                                        onClick = { viewModel.scanWalletTicketSimulation(b.bookingId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                    ) {
                                        Text("Scan In", color = Color.White, style = MaterialTheme.typography.bodySmall)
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
fun ExecutiveKpiCard(title: String, value: String, percentage: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CinemaCharcoal)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = CinemaSlateGray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(percentage, style = MaterialTheme.typography.bodySmall, color = Color.Green, fontWeight = FontWeight.Black)
        }
    }
}


// 7. FUTURISTIC 2030 CAPABILITIES (AI-powered Voice Assistant simulator, Dynamic Custom Canvas Pricing, AR navigation)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Future2030Screen(
    viewModel: CinemaViewModel
) {
    val voiceStatus by viewModel.voiceAssistantStatus.collectAsState()
    val isVoiceListening by viewModel.voiceListening.collectAsState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
            .padding(16.dp)
            .testTag("future_2030_dashboard"),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Text("CINEMAXX 2030 Lab", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Black)
            Text("Experience neural features built for the next generation of cinema technology", style = MaterialTheme.typography.bodyMedium, color = CinemaSlateGray)
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Feature 1: AI voice command simulator widget
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, CinemaGold)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = "AI Assistant", tint = CinemaGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Instant voice ticket reservation model (AI)", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = voiceStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isVoiceListening) CinemaNeonCyan else CinemaSlateGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isVoiceListening) {
                        // Drawing moving vector graphic waves representing listening soundwaves
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .drawBehind {
                                    val waveCount = 8
                                    val spacer = size.width / (waveCount + 1)
                                    for (i in 1..waveCount) {
                                        val heightMultiplier = (Calendar.getInstance().get(Calendar.MILLISECOND) % 50) + 10f
                                        drawRect(
                                            color = CinemaNeonCyan,
                                            topLeft = Offset(i * spacer, size.height / 2 - heightMultiplier),
                                            size = Size(8f, heightMultiplier * 2)
                                        )
                                    }
                                }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.simulateVoiceCommand("Book Dune tickets") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCharcoal),
                            border = BorderStroke(1.dp, CinemaSlateGray)
                        ) {
                            Text("Book Dune", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.simulateVoiceCommand("Add popcorn concessions") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCharcoal),
                            border = BorderStroke(1.dp, CinemaSlateGray)
                        ) {
                            Text("Snacks Voice", color = Color.White, fontSize = 10.sp)
                        }

                        Button(
                            onClick = { viewModel.simulateVoiceCommand("Open my wallet please") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCharcoal),
                            border = BorderStroke(1.dp, CinemaSlateGray)
                        ) {
                            Text("Wallet", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Feature 2: Simulated AR indoor Cinema Navigator guide HUD
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, CinemaNeonCyan)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Navigation, contentDescription = "AR HUD", tint = CinemaNeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Indoor Cinema AR Navigator Guide (Camera HUD)", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Fiducial navigation engine points you to screen room, restrooms, or popcorn dispensary in real-time.", style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Color.Black, RoundedCornerShape(12.dp))
                            .drawBehind {
                                // Draw dynamic guidance compass HUD details list using lines and canvas arcs
                                drawCircle(
                                    color = CinemaNeonCyan.copy(alpha = 0.3f),
                                    radius = 120f,
                                    center = Offset(size.width / 2, size.height / 2),
                                    style = Stroke(width = 4f)
                                )

                                drawCircle(
                                    color = CinemaGold.copy(alpha = 0.5f),
                                    radius = 60f,
                                    center = Offset(size.width / 2, size.height / 2),
                                    style = Stroke(width = 2f)
                                )

                                drawLine(
                                    color = CinemaNeonCyan,
                                    start = Offset(size.width / 2, size.height / 2),
                                    end = Offset(size.width / 2 + 50f, size.height / 2 - 80f),
                                    strokeWidth = 6f
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Screen Room 4 (IMAX Deluxe)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            Text("Follow route: 14 meters • Turn relative Left", color = CinemaNeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Feature 3: Smart Dynamic Premium Pricing graph simulator
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CinemaCharcoal),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Leaderboard, contentDescription = "Dynamic Pricing", tint = CinemaGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("2030 Smart Dynamic Pricing Engine", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Demonstrates micro-adjustments corresponding directly to screening hour demand levels, remaining vip seats, and climate parameters.", style = MaterialTheme.typography.bodySmall, color = CinemaSlateGray)

                    Spacer(modifier = Modifier.height(16.dp))

                    RealtimeFluctuationGraph()
                }
            }
        }
    }
}

@Composable
fun RealtimeFluctuationGraph() {
    var ticks by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            ticks++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(Color.Black, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Drawing custom reactive ticker pricing graphs inside canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = 12
            val spacer = size.width / count
            for (i in 0..count) {
                val heightScale = ((i * ticks).hashCode() % 60) + 15f
                drawRoundRect(
                    color = CinemaGold.copy(alpha = if (i == count - 1) 1.0f else 0.4f),
                    topLeft = Offset(i * spacer, size.height - heightScale),
                    size = Size(spacer * 0.7f, heightScale),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        Text(
            text = "Active Ticket Premium multiplier: x${String.format(Locale.US, "1.%02d", (ticks % 24) + 12)}",
            color = CinemaGold,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}
