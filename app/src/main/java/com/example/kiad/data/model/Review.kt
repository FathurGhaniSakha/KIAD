package com.example.kiad.data.model

data class Review(
    val id: String = "",
    val facilityId: String = "",
    val facilityName: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Float = 0.0f,
    val comment: String = "",
    val timestamp: Long = 0L
)
