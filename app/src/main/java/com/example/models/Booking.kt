package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas data Booking untuk merepresentasikan transaksi pemesanan hotel mewah secara lokal.
 */
@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hotelId: Int,
    val hotelName: String,
    val hotelLocation: String,
    val hotelImageResId: Int,
    val guestName: String,
    val phone: String,
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int,
    val rooms: Int,
    val totalDays: Int,
    val totalPrice: Double,
    val status: String, // "Confirmed", "Completed", atau "Cancelled"
    val timestamp: Long = System.currentTimeMillis()
)
