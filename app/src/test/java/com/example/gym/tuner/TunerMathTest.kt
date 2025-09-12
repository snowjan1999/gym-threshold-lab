package com.example.gym.tuner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TunerMathTest {
    private val sample = listOf(
        Scored(0.95f, true), Scored(0.90f, true), Scored(0.85f, true), Scored(0.70f, true),
        Scored(0.30f, false), Scored(0.55f, false), Scored(0.62f, false), Scored(0.80f, false),
    )

    @Test
    fun strictThresholdRejectsAllImpostors() {
        val p = TunerMath.sweep(sample).first { it.threshold >= 0.89f }
        assertEquals(0f, p.far, 0.0001f)
    }

    @Test
    fun lowThresholdAcceptsAllGenuine() {
        val p = TunerMath.sweep(sample).first()
        assertEquals(0f, p.frr, 0.0001f)
    }

    @Test
    fun equalErrorPointIsInsideTheSweep() {
        val eer = TunerMath.equalErrorPoint(TunerMath.sweep(sample))
        assertNotNull(eer)
        assertTrue(eer!!.threshold in 0.50f..0.99f)
    }

    @Test
    fun emptyInputGivesZeroRates() {
        val p = TunerMath.sweep(emptyList()).first()
        assertEquals(0f, p.far, 0.0001f)
        assertEquals(0f, p.frr, 0.0001f)
    }
}
