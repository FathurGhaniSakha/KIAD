package com.example.kiad.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HaversineUtilsTest {

    @Test
    fun jarakTitikYangSama_adalahNol() {
        val d = HaversineUtils.calculateDistance(-7.9542, 112.6143, -7.9542, 112.6143)
        assertEquals(0.0, d, 1e-9)
    }

    @Test
    fun jarakMonasKeStasiunGambir_sekitar0_4Km() {
        // Monas (-6.1754, 106.8272) -> Stasiun Gambir (-6.1767, 106.8306)
        val d = HaversineUtils.calculateDistance(-6.1754, 106.8272, -6.1767, 106.8306)
        assertTrue("jarak = $d", d in 0.3..0.5)
    }

    @Test
    fun jarakMalangKeJakarta_sekitar670Km() {
        val d = HaversineUtils.calculateDistance(-7.9542, 112.6143, -6.1754, 106.8272)
        assertTrue("jarak = $d", d in 640.0..680.0)
    }

    @Test
    fun jarakBersifatSimetris() {
        val ab = HaversineUtils.calculateDistance(-7.95, 112.61, -7.98, 112.63)
        val ba = HaversineUtils.calculateDistance(-7.98, 112.63, -7.95, 112.61)
        assertEquals(ab, ba, 1e-9)
    }
}
