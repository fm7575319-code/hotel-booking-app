package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
 * Layar registrasi modern dengan validasi input formulir yang kuat.
 * Menyimpan data pengguna baru secara persisten ke database Room lokal melalui ViewModel.
 */
@Composable
fun RegisterScreen(
    viewModel: HotelBookingViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val authError by viewModel.authError.collectAsState()

    LaunchedEffect(key1 = true) {
        viewModel.clearAuthError()
    }

    fun validateAndSubmit() {
        nameError = null
        emailError = null
        passwordError = null
        confirmPasswordError = null
        var isValid = true

        if (name.isBlank()) {
            nameError = "Nama lengkap tidak boleh kosong."
            isValid = false
        }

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

        if (confirmPassword.isBlank()) {
            confirmPasswordError = "Konfirmasi password tidak boleh kosong."
            isValid = false
        } else if (password != confirmPassword) {
            confirmPasswordError = "Password dan konfirmasi password tidak cocok."
            isValid = false
        }

        if (isValid) {
            viewModel.register(name, email, password, confirmPassword, onSuccess = onRegisterSuccess)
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
                    .height(200.dp)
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
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Daftarkan diri Anda untuk menikmati fasilitas eksklusif.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Light
                    )
                }
            }

            // Formulir Registrasi
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Daftar Akun Baru",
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

                // Input Nama Lengkap
                CustomTextField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = "Nama Lengkap",
                    leadingIcon = Icons.Filled.Person,
                    errorText = nameError,
                    testTag = "register_name_input"
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Input Email
                CustomTextField(
                    value = email,
                    onValueChange = { email = it; emailError = null },
                    label = "Alamat Email",
                    leadingIcon = Icons.Filled.Email,
                    errorText = emailError,
                    testTag = "register_email_input"
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Input Password
                CustomTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "Password (min. 6 karakter)",
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    errorText = passwordError,
                    testTag = "register_password_input"
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Input Konfirmasi Password
                CustomTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; confirmPasswordError = null },
                    label = "Konfirmasi Password",
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    errorText = confirmPasswordError,
                    testTag = "register_confirm_password_input"
                )
                Spacer(modifier = Modifier.height(28.dp))

                // Tombol Register
                CustomButton(
                    text = "DAFTAR SEKARANG",
                    onClick = { validateAndSubmit() },
                    testTag = "register_submit_button"
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Navigasi ke Login
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sudah memiliki akun? ",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Masuk Akun",
                        color = LuxuryGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateToLogin() }
                            .padding(4.dp)
                            .testTag("go_to_login_button")
                    )
                }
            }
        }
    }
}
