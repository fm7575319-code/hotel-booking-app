package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.HotelBookingViewModel
import com.example.widgets.CustomButton
import com.example.widgets.CustomTextField

/**
 * Layar Login modern dengan validasi formulir lengkap.
 * Terhubung secara dinamis dengan Room Database melalui ViewModel.
 */
@Composable
fun LoginScreen(
    viewModel: HotelBookingViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val authError by viewModel.authError.collectAsState()

    // Bersihkan error bawaan viewModel saat membuka layar ini
    LaunchedEffect(key1 = true) {
        viewModel.clearAuthError()
    }

    fun validateAndSubmit() {
        emailError = null
        passwordError = null
        var isValid = true

        if (email.isBlank()) {
            emailError = "Email tidak boleh kosong."
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Format email tidak valid."
            isValid = false
        }

        if (password.isBlank()) {
            passwordError = "Password tidak boleh kosong."
            isValid = false
        } else if (password.length < 6) {
            passwordError = "Password minimal terdiri dari 6 karakter."
            isValid = false
        }

        if (isValid) {
            viewModel.login(email, password, onSuccess = onLoginSuccess)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SoftWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header mewah dengan gradien royal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NavyBlue, DarkSlate)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "GRAND PALACE",
                        color = LuxuryGold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Selamat datang kembali di tempat peristirahatan termewah Anda.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Light,
                        lineHeight = 20.sp
                    )
                }
            }

            // Formulir Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Masuk Akun",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Menampilkan error autentikasi global dari ViewModel jika ada
                authError?.let {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Input Email
                CustomTextField(
                    value = email,
                    onValueChange = { email = it; emailError = null },
                    label = "Alamat Email",
                    leadingIcon = Icons.Filled.Email,
                    errorText = emailError,
                    testTag = "login_email_input"
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Input Password
                CustomTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "Password",
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    errorText = passwordError,
                    testTag = "login_password_input"
                )
                Spacer(modifier = Modifier.height(28.dp))

                // Tombol Login
                CustomButton(
                    text = "MASUK",
                    onClick = { validateAndSubmit() },
                    testTag = "login_submit_button"
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Navigasi ke Registrasi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Belum memiliki akun? ",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Daftar Sekarang",
                        color = LuxuryGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateToRegister() }
                            .padding(4.dp)
                            .testTag("go_to_register_button")
                    )
                }
            }
        }
    }
}
