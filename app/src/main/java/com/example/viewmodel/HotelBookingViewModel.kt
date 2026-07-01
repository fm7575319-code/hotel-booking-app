package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.HotelData
import com.example.models.Booking
import com.example.models.Hotel
import com.example.models.User
import com.example.repository.BookingRepository
import com.example.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel utama untuk mengelola status state aplikasi, autentikasi, pencarian,
 * dan kalkulasi pemesanan secara reaktif.
 */
class HotelBookingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userRepository = UserRepository(db.userDao())
    private val bookingRepository = BookingRepository(db.bookingDao())

    // --- State Autentikasi ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow(false)
    val authSuccess: StateFlow<Boolean> = _authSuccess.asStateFlow()

    // --- State Pencarian & Hotel ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _hotelsList = MutableStateFlow(HotelData.luxuryHotels)
    val hotelsList: StateFlow<List<Hotel>> = _searchQuery
        .combine(_hotelsList) { query, hotels ->
            if (query.isBlank()) {
                hotels
            } else {
                hotels.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, HotelData.luxuryHotels)

    // --- State Formulir Pemesanan ---
    private val _selectedHotel = MutableStateFlow<Hotel?>(null)
    val selectedHotel: StateFlow<Hotel?> = _selectedHotel.asStateFlow()

    val guestName = MutableStateFlow("")
    val guestPhone = MutableStateFlow("")
    val checkInDate = MutableStateFlow("")
    val checkOutDate = MutableStateFlow("")
    val guestCount = MutableStateFlow(1)
    val roomCount = MutableStateFlow(1)

    private val _totalDays = MutableStateFlow(0)
    val totalDays: StateFlow<Int> = _totalDays.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    // --- State Riwayat Pemesanan (Reaktif dari Room) ---
    val bookingsHistory: StateFlow<List<Booking>> = bookingRepository.allBookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Observasi perubahan tanggal, kamar untuk menghitung total hari & harga secara otomatis
        combine(checkInDate, checkOutDate, roomCount, _selectedHotel) { checkIn, checkOut, rooms, hotel ->
            calculateTotal(checkIn, checkOut, rooms, hotel)
        }.launchIn(viewModelScope)
    }

    // --- Fungsi Autentikasi ---
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            if (email.isBlank() || password.isBlank()) {
                _authError.value = "Email dan password tidak boleh kosong."
                return@launch
            }
            val user = userRepository.getUserByEmail(email)
            if (user != null && user.password == password) {
                _currentUser.value = user
                _authSuccess.value = true
                guestName.value = user.name // Otomatis isi nama pemesan
                onSuccess()
            } else {
                _authError.value = "Email atau password salah."
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            if (name.isBlank() || email.isBlank() || password.isBlank() || confirmPass.isBlank()) {
                _authError.value = "Semua field wajib diisi."
                return@launch
            }
            if (password != confirmPass) {
                _authError.value = "Konfirmasi password tidak cocok."
                return@launch
            }
            val existingUser = userRepository.getUserByEmail(email)
            if (existingUser != null) {
                _authError.value = "Email sudah terdaftar."
                return@launch
            }

            val newUser = User(name = name, email = email, password = password)
            userRepository.insertUser(newUser)
            _currentUser.value = newUser
            _authSuccess.value = true
            guestName.value = name // Otomatis isi nama pemesan
            onSuccess()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        _currentUser.value = null
        _authSuccess.value = false
        // Reset state booking
        _selectedHotel.value = null
        guestName.value = ""
        guestPhone.value = ""
        checkInDate.value = ""
        checkOutDate.value = ""
        guestCount.value = 1
        roomCount.value = 1
        _totalDays.value = 0
        _totalPrice.value = 0.0
        onSuccess()
    }

    fun clearAuthError() {
        _authError.value = null
    }

    // --- Pengelolaan Hotel ---
    fun selectHotel(hotel: Hotel) {
        _selectedHotel.value = hotel
        // Reset input tanggal & kamar saat berganti hotel baru
        checkInDate.value = ""
        checkOutDate.value = ""
        _totalDays.value = 0
        _totalPrice.value = 0.0
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Kalkulasi Pemesanan Otomatis ---
    private fun calculateTotal(checkIn: String, checkOut: String, rooms: Int, hotel: Hotel?) {
        if (hotel == null || checkIn.isBlank() || checkOut.isBlank()) {
            _totalDays.value = 0
            _totalPrice.value = 0.0
            return
        }

        try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val dateIn = sdf.parse(checkIn)
            val dateOut = sdf.parse(checkOut)

            if (dateIn != null && dateOut != null) {
                val diffInMillis = dateOut.time - dateIn.time
                val days = (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
                if (days > 0) {
                    _totalDays.value = days
                    _totalPrice.value = days * rooms * hotel.price
                } else {
                    _totalDays.value = 0
                    _totalPrice.value = 0.0
                }
            }
        } catch (e: Exception) {
            _totalDays.value = 0
            _totalPrice.value = 0.0
        }
    }

    // --- Pengelolaan Booking ---
    fun confirmBooking(onSuccess: () -> Unit) {
        val hotel = _selectedHotel.value ?: return
        if (guestName.value.isBlank() || guestPhone.value.isBlank() || checkInDate.value.isBlank() || checkOutDate.value.isBlank()) {
            return
        }
        if (_totalDays.value <= 0) return

        viewModelScope.launch {
            val booking = Booking(
                hotelId = hotel.id,
                hotelName = hotel.name,
                hotelLocation = hotel.location,
                hotelImageResId = hotel.imageResId,
                guestName = guestName.value,
                phone = guestPhone.value,
                checkInDate = checkInDate.value,
                checkOutDate = checkOutDate.value,
                guests = guestCount.value,
                rooms = roomCount.value,
                totalDays = _totalDays.value,
                totalPrice = _totalPrice.value,
                status = "Confirmed"
            )
            bookingRepository.insertBooking(booking)
            onSuccess()
        }
    }

    fun deleteBooking(id: Int) {
        viewModelScope.launch {
            bookingRepository.deleteBookingById(id)
        }
    }
}
