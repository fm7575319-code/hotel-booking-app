package com.example.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import com.example.widgets.CustomButton
import java.text.NumberFormat
import java.util.*

/**
 * Layar Detail Hotel yang menampilkan foto megah, deskripsi mendalam,
 * daftar fasilitas bintang 5 lengkap, serta tombol pemesanan langsung.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailScreen(
    viewModel: HotelBookingViewModel,
    onBackClick: () -> Unit,
    onBookNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hotel by viewModel.selectedHotel.collectAsState()
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    rupiahFormat.maximumFractionDigits = 0

    if (hotel == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Hotel tidak ditemukan.", color = Color.Gray)
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            // Panel Transaksi & Tombol Book Now di bagian bawah layar
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Mulai dari",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = rupiahFormat.format(hotel!!.price),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold
                        )
                        Text(
                            text = "/ malam",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    CustomButton(
                        text = "BOOK NOW",
                        onClick = { onBookNowClick() },
                        modifier = Modifier.width(180.dp),
                        testTag = "detail_book_now_button"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(SoftWhite)
        ) {
            // 1. Gambar Hero Utama dengan tombol Back transparan
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Image(
                    painter = painterResource(id = hotel!!.imageResId),
                    contentDescription = hotel!!.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Gradien bayangan atas untuk kontras tombol back
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent)
                            )
                        )
                )

                // Tombol Kembali melayang di kiri atas
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(16.dp)
                        .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                        .align(Alignment.TopStart)
                        .testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = NavyBlue
                    )
                }
            }

            // 2. Info Ringkasan Hotel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = hotel!!.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Rating Bintang Emas
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = LuxuryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = hotel!!.rating.toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                    }

                    // Lokasi Detail
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Lokasi",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = hotel!!.location,
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(20.dp))

                // 3. Deskripsi Hotel
                Text(
                    text = "Tentang Hotel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = hotel!!.description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(24.dp))

                // 4. Fasilitas Eksklusif (Fasilitas: Wifi, Kolam Renang, Restoran, Gym, Parkir, AC)
                Text(
                    text = "Fasilitas Bintang 5",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FacilityItem(
                            icon = Icons.Filled.Wifi,
                            label = "High-speed Wi-Fi",
                            modifier = Modifier.weight(1f)
                        )
                        FacilityItem(
                            icon = Icons.Filled.Pool,
                            label = "Kolam Renang Infinity",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FacilityItem(
                            icon = Icons.Filled.Restaurant,
                            label = "Restoran Bintang Michelin",
                            modifier = Modifier.weight(1f)
                        )
                        FacilityItem(
                            icon = Icons.Filled.FitnessCenter,
                            label = "Pusat Kebugaran / Gym",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FacilityItem(
                            icon = Icons.Filled.LocalParking,
                            label = "Parkir Valet Gratis",
                            modifier = Modifier.weight(1f)
                        )
                        FacilityItem(
                            icon = Icons.Filled.AcUnit,
                            label = "Pendingin Ruangan / AC",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Komponen item fasilitas kecil berpola lencana premium dengan latar belakang keemasan tipis.
 */
@Composable
fun FacilityItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(4.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(LuxuryGold.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = NavyBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = NavyBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
