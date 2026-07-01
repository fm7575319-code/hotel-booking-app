package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas data User untuk menyimpan akun pengguna secara lokal menggunakan Room Database.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String
)
