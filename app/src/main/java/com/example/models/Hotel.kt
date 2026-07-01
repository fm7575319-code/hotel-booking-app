package com.example.models

/**
 * Model data Hotel yang merepresentasikan detail akomodasi mewah.
 */
data class Hotel(
    val id: Int,
    val name: String,
    val location: String,
    val price: Double,
    val rating: Double,
    val description: String,
    val imageResId: Int,
    val category: String // "popular" atau "recommended"
)
