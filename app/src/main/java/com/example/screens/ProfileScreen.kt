package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import com.example.widgets.CustomButton

/**
 * Layar Profil mewah yang menampilkan detail akun pengguna saat ini,
 * lencana keanggotaan eksklusif, dan tombol Logout.
 */
@Composable
fun ProfileScreen(
    viewModel: HotelBookingViewModel,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()

    val name = currentUser?.name ?: "Tamu Terhormat"
    val email = currentUser?.email ?: "guest@grandpalace.com"

    // Mengambil inisial huruf pertama untuk monogram foto profil
    val initial = if (name.isNotBlank()) name.first().uppercase() else "G"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Profil Anggota",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            text = "Manajemen akun keanggotaan hotel eksklusif Anda.",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Foto Profil: Monogram melingkar bergaya Royal Navy & Emas
        Box(
            modifier = Modifier
                .size(110.dp)
                .border(3.dp, LuxuryGold, CircleShape)
                .background(NavyBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = LuxuryGold,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lencana Keanggotaan VIP (Royal VIP Member)
        Row(
            modifier = Modifier
                .background(LuxuryGold.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "VIP Badge",
                tint = LuxuryGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ROYAL VIP MEMBER",
                color = NavyBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Panel Rincian Informasi Akun
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Info Nama
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Nama",
                        tint = NavyBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Nama Lengkap", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                    }
                }

                Divider(color = Color.LightGray.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 12.dp))

                // Info Email
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Email",
                        tint = NavyBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Alamat Email", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = email,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Tombol Logout Bergaya High-Contrast Emas & Biru
        CustomButton(
            text = "KELUAR AKUN",
            onClick = { viewModel.logout(onSuccess = onLogoutSuccess) },
            isSecondary = true,
            testTag = "profile_logout_button"
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Grand Palace Resort v1.0.0 © 2026",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
