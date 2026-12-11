package com.example.kiad.data.model

data class Facility(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceKm: Double = 0.0,
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val description: String = "Pintu masuk tanpa anak tangga, lift di setiap lantai, dan toilet aksesibel tersedia. Petugas siap membantu pengunjung.",
    val operationalHours: String = "Buka · 08.00–16.00 WIB"
)
