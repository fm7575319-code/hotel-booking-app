package com.example.repository

import com.example.data.BookingDao
import com.example.models.Booking
import kotlinx.coroutines.flow.Flow

/**
 * Repositori untuk mengabstraksi akses data transaksi pemesanan hotel dari database lokal.
 */
class BookingRepository(private val bookingDao: BookingDao) {
    val allBookings: Flow<List<Booking>> = bookingDao.getAllBookings()
    
    suspend fun insertBooking(booking: Booking): Long = bookingDao.insertBooking(booking)
    suspend fun deleteBookingById(id: Int) = bookingDao.deleteBookingById(id)
}
