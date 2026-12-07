package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class EnvelopeMotionTest {
    @Test fun startAndRestPosesAreExact() {
        for (p in listOf(0f, 0.15f, 0.30f)) {
            val pose = EnvelopeMotion.at(p)
            assertEquals(0.45f, pose.scale, 0f)
            assertEquals(0f, pose.riseDp, 0f)
            assertEquals(-8f, pose.rotationDeg, 0f)
            assertEquals(1f, pose.squashY, 0f)
            assertEquals(0f, pose.alpha, 0f)
            assertEquals(0, pose.frame)
            assertEquals(0f, pose.sparks, 0f)
        }

        for (p in listOf(0.86f, 0.92f, 1f)) {
            val pose = EnvelopeMotion.at(p)
            assertEquals(1f, pose.scale, 0f)
            assertEquals(45f, pose.riseDp, 0f)
            assertEquals(0f, pose.rotationDeg, 0f)
            assertEquals(1f, pose.squashY, 0f)
            assertEquals(1f, pose.alpha, 0f)
            assertEquals(2, pose.frame)
        }
        assertEquals(1f, EnvelopeMotion.at(0.92f).sparks, 0f)
        assertEquals(1f, EnvelopeMotion.at(1f).sparks, 0f)
    }

    @Test fun frameThresholdsMatch() {
        assertEquals(0, EnvelopeMotion.at(0f).frame)
        assertEquals(0, EnvelopeMotion.at(0.739f).frame)
        assertEquals(1, EnvelopeMotion.at(0.74f).frame)
        assertEquals(1, EnvelopeMotion.at(0.799f).frame)
        assertEquals(2, EnvelopeMotion.at(0.80f).frame)
        assertEquals(2, EnvelopeMotion.at(1f).frame)
    }

    @Test fun scaleOvershootsInDeliveryAndStaysBounded() {
        val lateDelivery = (550..700).map { EnvelopeMotion.at(it / 1000f).scale }
        assertTrue("Expected scale overshoot > 1 in 0.55..0.70", lateDelivery.any { it > 1f })

        for (i in 0..1000) {
            val s = EnvelopeMotion.at(i / 1000f).scale
            assertTrue("Scale $s exceeded 1.15 at p=${i / 1000f}", s <= 1.15f)
        }
    }

    @Test fun alphaNeverDecreasesDuringDelivery() {
        var prev = EnvelopeMotion.at(0.30f).alpha
        for (i in 301..700) {
            val cur = EnvelopeMotion.at(i / 1000f).alpha
            assertTrue("Alpha decreased at p=${i / 1000f}: $prev -> $cur", cur >= prev)
            prev = cur
        }
        assertEquals(1f, prev, 0f)
    }

    @Test fun scaleIsSmoothAcrossTimeline() {
        var prev = EnvelopeMotion.at(0f).scale
        for (i in 1..1000) {
            val cur = EnvelopeMotion.at(i / 1000f).scale
            val delta = abs(cur - prev)
            assertTrue("Scale jumped by $delta at p=${i / 1000f}", delta <= 0.02f)
            prev = cur
        }
    }

    @Test fun sparksStayWithinUnitRange() {
        assertEquals(0f, EnvelopeMotion.at(0.799f).sparks, 0f)
        assertEquals(0f, EnvelopeMotion.at(0.80f).sparks, 0f)
        assertTrue(EnvelopeMotion.at(0.86f).sparks in 0.45f..0.55f)
        assertEquals(1f, EnvelopeMotion.at(0.92f).sparks, 0f)
        for (i in 0..1000) {
            val sp = EnvelopeMotion.at(i / 1000f).sparks
            assertTrue("Sparks $sp out of 0..1 at p=${i / 1000f}", sp in 0f..1f)
        }
    }
}
