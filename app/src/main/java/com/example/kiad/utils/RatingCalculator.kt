package com.example.kiad.utils

import kotlin.math.max

/**
 * Logika murni perhitungan rata-rata rating fasilitas (Fungsi Utama 2).
 * Dipisahkan dari repository agar dapat diuji dengan unit test tanpa Firestore.
 */
object RatingCalculator {

    data class RatingResult(val average: Double, val total: Int)

    /** Rata-rata baru ketika sebuah ulasan ditambahkan (incremental average). */
    fun addRating(currentAverage: Double, currentTotal: Int, newRating: Double): RatingResult {
        val total = currentTotal + 1
        val average = ((currentAverage * currentTotal) + newRating) / total
        return RatingResult(average, total)
    }

    /** Rata-rata baru ketika sebuah ulasan dihapus (misal oleh moderasi admin). */
    fun removeRating(currentAverage: Double, currentTotal: Int, removedRating: Double): RatingResult {
        val total = max(0, currentTotal - 1)
        if (total == 0) return RatingResult(0.0, 0)
        val average = max(0.0, ((currentAverage * currentTotal) - removedRating) / total)
        return RatingResult(average, total)
    }
}
