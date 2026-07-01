package com.example.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.Booking
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import java.text.NumberFormat
import java.util.*

/**
 * Layar Riwayat Booking yang menampilkan seluruh transaksi pemesanan hotel
 * secara reaktif dari database Room lokal, lengkap dengan opsi batalkan pesanan.
 */
@Composable
fun HistoryScreen(
    viewModel: HotelBookingViewModel,
    modifier: Modifier = Modifier
) {
    val bookings by viewModel.bookingsHistory.collectAsState()
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    rupiahFormat.maximumFractionDigits = 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhite)
            .padding(24.dp)
    ) {
        Text(
            text = "Riwayat Pemesanan",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )
        Text(
            text = "Daftar akomodasi dan liburan mewah yang telah Anda jadwalkan.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (bookings.isEmpty()) {
            // Tampilan Jika Belum Ada Booking Sesuai Ketentuan
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Belum Ada Riwayat",
                        tint = NavyBlue.copy(alpha = 0.15f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Belum ada riwayat booking.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("empty_history_text")
                    )
                    Text(
                        text = "Kamar hotel impian Anda sedang menunggu untuk dipesan.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                    )
                }
            }
        } else {
            // Menampilkan Daftar Transaksi Aktif
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(bookings) { booking ->
                    BookingHistoryItem(
                        booking = booking,
                        onCancelClick = { viewModel.deleteBooking(booking.id) },
                        rupiahFormat = rupiahFormat
                    )
                }
            }
        }
    }
}

/**
 * Komponen kartu riwayat pemesanan individual.
 */
@Composable
fun BookingHistoryItem(
    booking: Booking,
    onCancelClick: () -> Unit,
    rupiahFormat: NumberFormat,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Suku Bagian Atas: Gambar mini, Judul Hotel, Status Lencana
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = booking.hotelImageResId),
                    contentDescription = booking.hotelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.status.uppercase(Locale.getDefault()),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .background(NavyBlue, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = booking.hotelName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue
                    )
                    Text(
                        text = booking.hotelLocation,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Divider(color = Color.LightGray.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 16.dp))

            // Suku Bagian Tengah: Rincian Jadwal Menginap, Tamu, Kamar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = "Jadwal",
                        tint = LuxuryGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${booking.checkInDate} s/d ${booking.checkOutDate} (${booking.totalDays} malam)",
                        fontSize = 13.sp,
                        color = NavyBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tamu: ${booking.guests} orang | Kamar: ${booking.rooms} Kamar",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Pemesan: ${booking.guestName}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Divider(color = Color.LightGray.copy(alpha = 0.3f))

            // Suku Bagian Bawah: Total Biaya Terperinci & Opsi Batalkan Pesanan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyBlue.copy(alpha = 0.03f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TOTAL PEMBAYARAN",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = rupiahFormat.format(booking.totalPrice),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold
                    )
                }

                // Tombol Batalkan / Hapus Transaksi Riwayat
                IconButton(
                    onClick = onCancelClick,
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Batalkan Booking",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
