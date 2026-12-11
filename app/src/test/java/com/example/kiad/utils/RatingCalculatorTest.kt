package com.example.kiad.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class RatingCalculatorTest {

    @Test
    fun ulasanPertama_rataRataSamaDenganRatingnya() {
        val r = RatingCalculator.addRating(0.0, 0, 4.0)
        assertEquals(4.0, r.average, 1e-9)
        assertEquals(1, r.total)
    }

    @Test
    fun tambahUlasan_rataRataDihitungUlang() {
        // rata-rata 4.0 dari 3 ulasan (total 12), tambah rating 2 -> 14/4 = 3.5
        val r = RatingCalculator.addRating(4.0, 3, 2.0)
        assertEquals(3.5, r.average, 1e-9)
        assertEquals(4, r.total)
    }

    @Test
    fun hapusUlasan_rataRataKembaliSepertiSebelumnya() {
        val added = RatingCalculator.addRating(4.0, 3, 2.0)
        val removed = RatingCalculator.removeRating(added.average, added.total, 2.0)
        assertEquals(4.0, removed.average, 1e-9)
        assertEquals(3, removed.total)
    }

    @Test
    fun hapusUlasanTerakhir_ratingMenjadiNol() {
        val r = RatingCalculator.removeRating(5.0, 1, 5.0)
        assertEquals(0.0, r.average, 1e-9)
        assertEquals(0, r.total)
    }
}
