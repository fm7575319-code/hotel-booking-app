package com.example.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.models.Hotel
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import com.example.widgets.HotelCard
import java.text.NumberFormat
import java.util.*

/**
 * Dashboard Utama yang mengintegrasikan Navigasi Bawah (BottomNavigationBar)
 * untuk berpindah antar Tab secara interaktif dan elegan.
 */
@Composable
fun DashboardScreen(
    viewModel: HotelBookingViewModel,
    onNavigateToDetail: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            Card(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple(Icons.Filled.Home, "Home", "nav_home_tab"),
                        Triple(Icons.Filled.DateRange, "Booking", "nav_booking_tab"),
                        Triple(Icons.Filled.History, "History", "nav_history_tab"),
                        Triple(Icons.Filled.Person, "Profile", "nav_profile_tab")
                    )

                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTab == index
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = index }
                                .testTag(tab.third)
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .background(NavyBlue, RoundedCornerShape(12.dp))
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.first,
                                        contentDescription = tab.second,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tab.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyBlue
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.first,
                                        contentDescription = tab.second,
                                        tint = Color.Gray.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tab.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeTab(
                    viewModel = viewModel,
                    onHotelSelect = { hotel ->
                        viewModel.selectHotel(hotel)
                        onNavigateToDetail()
                    }
                )
                1 -> BookingScreen(
                    viewModel = viewModel,
                    onNavigateToHistory = { selectedTab = 2 },
                    onNavigateToHome = { selectedTab = 0 }
                )
                2 -> HistoryScreen(
                    viewModel = viewModel
                )
                3 -> ProfileScreen(
                    viewModel = viewModel,
                    onLogoutSuccess = onLogout
                )
            }
        }
    }
}

/**
 * Halaman utama (Home Tab) yang menampilkan Banner Pantai, Daftar Pencarian,
 * Hotel Populer, dan Rekomendasi Hotel secara terstruktur.
 */
@Composable
fun HomeTab(
    viewModel: HotelBookingViewModel,
    onHotelSelect: (Hotel) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val hotelsList by viewModel.hotelsList.collectAsState()

    val popularHotels = remember(hotelsList) { hotelsList.filter { it.category == "popular" } }
    val recommendedHotels = remember(hotelsList) { hotelsList.filter { it.category == "recommended" } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhite)
    ) {
        // 1. Luxury Header (App Bar)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EXPLORE",
                        color = NavyBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "Luxury Hotels",
                        color = NavyBlue,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Profile circular avatar
                Card(
                    shape = RoundedCornerShape(50.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)), // matches border-slate-100
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = if (currentUser?.name.isNullOrBlank()) "T" else currentUser?.name!!.first().uppercaseChar().toString()
                        Text(
                            text = initials,
                            color = LuxuryGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 2. Bar Pencarian (Search Hotel)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp), // matches rounded-2xl
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)), // matches border-slate-50
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Cari",
                        tint = NavyBlue
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Cari nama hotel atau lokasi...", color = Color.Gray, fontSize = 14.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_hotel_input")
                    )
                }
            }
        }

        // 3. Featured Banner (Hero Banner)
        if (searchQuery.isBlank()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(32.dp)) // matches rounded-[32px]
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_beach),
                        contentDescription = "Pantai Mewah",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Vertical dark gradient overlay matching the premium from-[#1E3A8A]/90
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        NavyBlue.copy(alpha = 0.9f)
                                    )
                                )
                            )
                    )

                    // Content on top of banner
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        // Gold badge: Populer Sekarang
                        Box(
                            modifier = Modifier
                                .background(LuxuryGold, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🔥 POPULER SEKARANG",
                                color = NavyBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Nikmati Liburan Musim Panas\ndi Pesisir Pantai Bali",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }

        // 3. Daftar Hasil Pencarian atau Kategori Default
        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "Hasil Pencarian (${hotelsList.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            if (hotelsList.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Hotel,
                            contentDescription = "Tidak ditemukan",
                            tint = Color.LightGray,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Maaf, hotel tidak ditemukan.",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                items(hotelsList) { hotel ->
                    HotelCard(
                        hotel = hotel,
                        onClick = { onHotelSelect(hotel) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        testTag = "hotel_card_${hotel.id}"
                    )
                }
            }
        } else {
            // Jika tidak ada pencarian, tampilkan struktur default: Populer & Rekomendasi
            
            // --- Hotel Populer (Horizontal List) ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hotel Terpopuler",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue
                    )
                    Text(
                        text = "Terlaris",
                        fontSize = 13.sp,
                        color = LuxuryGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(popularHotels) { hotel ->
                        PopularHotelCard(
                            hotel = hotel,
                            onClick = { onHotelSelect(hotel) }
                        )
                    }
                }
            }

            // --- Hotel Rekomendasi (Vertical List) ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rekomendasi Untuk Anda",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue
                    )
                }
            }

            items(recommendedHotels) { hotel ->
                HotelCard(
                    hotel = hotel,
                    onClick = { onHotelSelect(hotel) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    testTag = "hotel_card_${hotel.id}"
                )
            }
        }
    }
}

/**
 * Komponen kartu horizontal khusus untuk hotel terpopuler di bagian atas dashboard.
 */
@Composable
fun PopularHotelCard(
    hotel: Hotel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    rupiahFormat.maximumFractionDigits = 0

    Card(
        modifier = modifier
            .width(240.dp)
            .height(260.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Image(
                    painter = painterResource(id = hotel.imageResId),
                    contentDescription = hotel.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = LuxuryGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = hotel.rating.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = hotel.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = hotel.location,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = rupiahFormat.format(hotel.price),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryGold
                )
                Text(
                    text = "/ malam",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
