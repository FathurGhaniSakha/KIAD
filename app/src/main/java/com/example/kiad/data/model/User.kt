package com.example.kiad.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "pengguna" // "pengguna" atau "admin"
)
