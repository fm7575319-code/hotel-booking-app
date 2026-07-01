package com.example.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import com.example.widgets.CustomButton
import com.example.widgets.CustomTextField
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Layar Booking yang menangani:
 * 1. Formulir pengisian pemesanan dengan penghitungan otomatis hari dan harga (DatePicker terintegrasi).
 * 2. Layar konfirmasi pemesanan terperinci sebelum disimpan secara permanen ke Room DB.
 */
@Composable
fun BookingScreen(
    viewModel: HotelBookingViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hotel by viewModel.selectedHotel.collectAsState()
    val guestNameState by viewModel.guestName.collectAsState()
    val guestPhoneState by viewModel.guestPhone.collectAsState()
    val checkInState by viewModel.checkInDate.collectAsState()
    val checkOutState by viewModel.checkOutDate.collectAsState()
    val guestsState by viewModel.guestCount.collectAsState()
    val roomsState by viewModel.roomCount.collectAsState()
    val daysState by viewModel.totalDays.collectAsState()
    val priceState by viewModel.totalPrice.collectAsState()

    val context = LocalContext.current
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    rupiahFormat.maximumFractionDigits = 0

    // Mengelola sub-langkah: false = Mengisi Form, true = Menampilkan Konfirmasi
    var showConfirmation by remember { mutableStateOf(false) }

    // State untuk validasi lokal
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var datesError by remember { mutableStateOf<String?>(null) }

    // Jika belum memilih hotel dari Home
    if (hotel == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SoftWhite)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Hotel,
                    contentDescription = "Pilih Hotel",
                    tint = NavyBlue.copy(alpha = 0.3f),
                    modifier = Modifier.size(100.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Ayo Cari Hotel Impian Anda!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Silakan pilih hotel terlebih dahulu dari halaman Home untuk memulai pemesanan kamar.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                CustomButton(
                    text = "EKSPLOR HOTEL SEKARANG",
                    onClick = onNavigateToHome,
                    testTag = "empty_booking_go_home_button"
                )
            }
        }
        return
    }

    // Fungsi pembantu untuk memicu DatePickerDialog asli
    fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(context, { _, y, m, d ->
            val formattedDay = if (d < 10) "0$d" else "$d"
            val formattedMonth = if (m + 1 < 10) "0${m + 1}" else "${m + 1}"
            onDateSelected("$formattedDay/$formattedMonth/$y")
        }, year, month, day).show()
    }

    // Validasi formulir pengisian
    fun validateFormAndProceed() {
        nameError = null
        phoneError = null
        datesError = null
        var isValid = true

        if (guestNameState.isBlank()) {
            nameError = "Nama pemesan wajib diisi."
            isValid = false
        }
        if (guestPhoneState.isBlank()) {
            phoneError = "Nomor HP wajib diisi."
            isValid = false
        }
        if (checkInState.isBlank() || checkOutState.isBlank()) {
            datesError = "Tanggal check-in & check-out wajib diisi."
            isValid = false
        } else {
            // Validasi apakah tanggal masuk lebih awal dari keluar
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val dIn = sdf.parse(checkInState)
                val dOut = sdf.parse(checkOutState)
                if (dIn != null && dOut != null && dOut.time <= dIn.time) {
                    datesError = "Tanggal check-out harus setelah check-in."
                    isValid = false
                }
            } catch (e: Exception) {
                datesError = "Format tanggal tidak valid."
                isValid = false
            }
        }

        if (isValid) {
            showConfirmation = true
        }
    }

    if (!showConfirmation) {
        // ==================== TAMPILAN 1: FORM BOOKING ====================
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SoftWhite)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Formulir Pemesanan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue
            )
            Text(
                text = "Isi rincian Anda untuk mengamankan kamar mewah Anda.",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Info Hotel yang dipilih singkat
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = hotel!!.imageResId),
                        contentDescription = hotel!!.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = hotel!!.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                        Text(
                            text = hotel!!.location,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input Nama Pemesan
            CustomTextField(
                value = guestNameState,
                onValueChange = { viewModel.guestName.value = it; nameError = null },
                label = "Nama Lengkap Pemesan",
                leadingIcon = Icons.Filled.Person,
                errorText = nameError,
                testTag = "booking_name_input"
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Input No HP
            CustomTextField(
                value = guestPhoneState,
                onValueChange = { viewModel.guestPhone.value = it; phoneError = null },
                label = "Nomor Handphone (HP)",
                leadingIcon = Icons.Filled.Phone,
                errorText = phoneError,
                testTag = "booking_phone_input"
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Input Tanggal Menggunakan DatePicker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Check-in
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tanggal Check-in",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showDatePicker { viewModel.checkInDate.value = it } }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Check-in",
                            tint = NavyBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = checkInState.ifBlank { "Pilih Tanggal" },
                            fontSize = 14.sp,
                            color = if (checkInState.isBlank()) Color.Gray else NavyBlue
                        )
                    }
                }

                // Check-out
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tanggal Check-out",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showDatePicker { viewModel.checkOutDate.value = it } }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Check-out",
                            tint = NavyBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = checkOutState.ifBlank { "Pilih Tanggal" },
                            fontSize = 14.sp,
                            color = if (checkOutState.isBlank()) Color.Gray else NavyBlue
                        )
                    }
                }
            }

            if (datesError != null) {
                Text(
                    text = datesError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp, top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Suku cadang input Jumlah Tamu & Kamar interaktif
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Jumlah Tamu
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jumlah Tamu",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (guestsState > 1) viewModel.guestCount.value-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Kurang", tint = NavyBlue)
                        }
                        Text(
                            text = guestsState.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                        IconButton(
                            onClick = { viewModel.guestCount.value++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = NavyBlue)
                        }
                    }
                }

                // Jumlah Kamar
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jumlah Kamar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (roomsState > 1) viewModel.roomCount.value-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Kurang", tint = NavyBlue)
                        }
                        Text(
                            text = roomsState.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                        IconButton(
                            onClick = { viewModel.roomCount.value++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = NavyBlue)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(20.dp))

            // Ringkasan Harga Otomatis
            if (daysState > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyBlue.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Durasi Menginap", fontSize = 14.sp, color = Color.Gray)
                            Text("$daysState Hari", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Harga Total Kamar", fontSize = 14.sp, color = Color.Gray)
                            Text(
                                text = rupiahFormat.format(priceState),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryGold
                            )
                        }
                    }
                }
            } else if (checkInState.isNotBlank() && checkOutState.isNotBlank()) {
                Text(
                    text = "Mohon periksa kembali tanggal Anda. Durasi inap minimal 1 hari.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Tombol Lanjut ke Konfirmasi
            CustomButton(
                text = "LANJUT KE KONFIRMASI",
                onClick = { validateFormAndProceed() },
                testTag = "booking_submit_form_button"
            )
        }
    } else {
        // ==================== TAMPILAN 2: KONFIRMASI BOOKING ====================
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SoftWhite)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Konfirmasi Pemesanan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue
            )
            Text(
                text = "Harap tinjau kembali rincian liburan mewah Anda sebelum mengonfirmasi.",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Judul Hotel
                    Text(
                        text = "Rincian Hotel",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = hotel!!.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyBlue
                    )
                    Text(
                        text = hotel!!.location,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Rincian Pemesan
                    Text(
                        text = "Rincian Pemesan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    ConfirmationRow(label = "Nama Pemesan", value = guestNameState)
                    ConfirmationRow(label = "Nomor Handphone", value = guestPhoneState)

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Rincian Tanggal & Kamar
                    Text(
                        text = "Rincian Kamar & Tanggal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ConfirmationRow(label = "Tanggal Check-in", value = checkInState)
                    ConfirmationRow(label = "Tanggal Check-out", value = checkOutState)
                    ConfirmationRow(label = "Durasi Tinggal", value = "$daysState Hari")
                    ConfirmationRow(label = "Jumlah Tamu", value = "$guestsState Tamu")
                    ConfirmationRow(label = "Jumlah Kamar", value = "$roomsState Kamar")

                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Total Harga yang Harus Dibayar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL HARGA",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                        Text(
                            text = rupiahFormat.format(priceState),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tombol Konfirmasi Akhir
            CustomButton(
                text = "KONFIRMASI BOOKING SEKARANG",
                onClick = {
                    viewModel.confirmBooking {
                        showConfirmation = false
                        onNavigateToHistory()
                    }
                },
                testTag = "booking_confirm_final_button"
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Tombol Kembali untuk Mengubah Form
            OutlinedButton(
                onClick = { showConfirmation = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyBlue),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Text(
                    text = "UBAH RINCIAN FORM",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

/**
 * Baris pendukung sederhana untuk menyeimbangkan label-nilai pada layar konfirmasi.
 */
@Composable
fun ConfirmationRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
    }
}
