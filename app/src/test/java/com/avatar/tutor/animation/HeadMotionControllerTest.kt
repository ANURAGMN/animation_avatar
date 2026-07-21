package com.avatar.tutor.animation

import com.avatar.tutor.core.HeadMotion
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class HeadMotionControllerTest {

    @Test
    fun `no motion eases toward the base offset`() {
        val controller = HeadMotionController()
        var result = HeadRotation(0f, 0f, 0f)
        repeat(30) {
            result = controller.update(timestampMs = it * 40L, baseOffset = 5f, isSpeaking = false, deltaMs = 40)
        }
        assertTrue(abs(result.x - 5f) < 0.35f)
        assertTrue(abs(result.y) < 0.35f)
        assertTrue(abs(result.z) < 0.35f)
    }

    @Test
    fun `nod rotates on the x axis while active`() {
        val controller = HeadMotionController()
        controller.trigger(HeadMotion.Nod, timestampMs = 0)

        // Warm the lerp across the nod peak (~350ms of a 720ms nod).
        var mid = HeadRotation(0f, 0f, 0f)
        for (t in 0..350 step 16) {
            mid = controller.update(timestampMs = t.toLong(), baseOffset = 0f, isSpeaking = false, deltaMs = 16)
        }
        assertTrue("expected a forward nod rotation, was ${mid.x}", mid.x > 0.3f)
    }

    @Test
    fun `speaking adds continuous head bob`() {
        val controller = HeadMotionController()
        var maxAbs = 0f
        for (t in 0..800 step 16) {
            val r = controller.update(timestampMs = t.toLong(), baseOffset = 0f, isSpeaking = true, deltaMs = 16)
            maxAbs = maxOf(maxAbs, abs(r.x) + abs(r.y) + abs(r.z))
        }
        assertTrue("speaking should produce some head motion, maxAbs=$maxAbs", maxAbs > 0.15f)
    }

    @Test
    fun `tilt rotates on the z axis`() {
        val controller = HeadMotionController()
        controller.trigger(HeadMotion.Tilt, timestampMs = 0)

        var mid = HeadRotation(0f, 0f, 0f)
        for (t in 0..450 step 16) {
            mid = controller.update(timestampMs = t.toLong(), baseOffset = 0f, isSpeaking = false, deltaMs = 16)
        }
        assertTrue("expected a tilt on Z, was ${mid.z}", mid.z > 0.3f)
    }

    @Test
    fun `shake moves primarily on the y axis`() {
        val controller = HeadMotionController()
        controller.trigger(HeadMotion.Shake, timestampMs = 0)

        var result = HeadRotation(0f, 0f, 0f)
        for (t in 0..200 step 16) {
            result = controller.update(timestampMs = t.toLong(), baseOffset = 0f, isSpeaking = false, deltaMs = 16)
        }
        assertTrue(abs(result.y) > abs(result.z))
    }

    @Test
    fun `triggering None is a no-op`() {
        val controller = HeadMotionController()
        controller.trigger(HeadMotion.Nod, timestampMs = 0)
        controller.trigger(HeadMotion.None, timestampMs = 10)

        var mid = HeadRotation(0f, 0f, 0f)
        for (t in 0..350 step 16) {
            mid = controller.update(timestampMs = t.toLong(), baseOffset = 0f, isSpeaking = false, deltaMs = 16)
        }
        assertTrue(mid.x > 0.3f)
    }
}
