package com.example.gym.tuner

import kotlin.math.abs

/** One compared pair: how similar, and whether it really is the same person. */
data class Scored(val score: Float, val same: Boolean)

/** Error rates at one threshold. */
data class Point(val threshold: Float, val far: Float, val frr: Float)

/**
 * Pure maths, no Android, no SDK: sweep thresholds and report false accept (FAR) and false reject (FRR).
 * It lives in its own file so it can be unit tested on a laptop.
 */
object TunerMath {
    fun sweep(scored: List<Scored>, from: Float = 0.50f, to: Float = 0.99f, step: Float = 0.01f): List<Point> {
        val genuine = scored.filter { it.same }
        val impostor = scored.filter { !it.same }
        val points = ArrayList<Point>()
        var t = from
        while (t <= to + 1e-6f) {
            val far = if (impostor.isEmpty()) 0f else impostor.count { it.score >= t }.toFloat() / impostor.size
            val frr = if (genuine.isEmpty()) 0f else genuine.count { it.score < t }.toFloat() / genuine.size
            points += Point(t, far, frr)
            t += step
        }
        return points
    }

    /** Where false accepts and false rejects are closest to equal. A neutral starting value. */
    fun equalErrorPoint(points: List<Point>): Point? = points.minByOrNull { abs(it.far - it.frr) }

    /** The lowest threshold whose false accept rate is at or under [maxFar]. */
    fun lowestThresholdForFar(points: List<Point>, maxFar: Float): Point? = points.firstOrNull { it.far <= maxFar }
}
