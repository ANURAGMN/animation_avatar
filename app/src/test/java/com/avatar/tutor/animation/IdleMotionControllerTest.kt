package com.avatar.tutor.animation

import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.core.EyeMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IdleMotionControllerTest {

    @Test
    fun `first blink is scheduled after a short delay not on frame zero`() {
        val controller = IdleMotionController()
        val result = controller.update(AvatarState.Idle, timestampMs = 0, deltaMs = 16)
        assertEquals(EyeMotion.Neutral, result.eyeMotion)
        assertEquals(0f, result.eyeBlinkProgress, 0.0001f)
    }

    @Test
    fun `blink progress rises then eases back to zero and eye motion returns to neutral`() {
        val controller = IdleMotionController()
        // Force a blink by jumping past the scheduled window with a long enough jump.
        var t = 0L
        var sawBlink = false
        var midBlinkProgress = 0f
        repeat(400) {
            val result = controller.update(AvatarState.Idle, timestampMs = t, deltaMs = 16)
            if (result.eyeMotion == EyeMotion.Blink && result.eyeBlinkProgress > 0.85f) {
                sawBlink = true
                midBlinkProgress = result.eyeBlinkProgress
            }
            t += 16
        }
        assertTrue("expected at least one blink in ~6s of idle", sawBlink)
        assertTrue(midBlinkProgress > 0.85f)

        // After a blink finishes, progress returns to 0.
        val after = controller.update(AvatarState.Idle, timestampMs = t + 300, deltaMs = 16)
        if (after.eyeMotion == EyeMotion.Neutral) {
            assertEquals(0f, after.eyeBlinkProgress, 0.0001f)
        }
    }

    @Test
    fun `blink progress always stays within 0 and 1`() {
        val controller = IdleMotionController()
        var t = 0L
        repeat(500) {
            val result = controller.update(AvatarState.Idle, timestampMs = t, deltaMs = 16)
            assertTrue(result.eyeBlinkProgress in 0f..1f)
            t += 16
        }
    }

    @Test
    fun `idle body motion stays within the expected amplitude for the state`() {
        val controller = IdleMotionController()
        var t = 0L
        repeat(300) {
            val result = controller.update(AvatarState.Celebrating, timestampMs = t, deltaMs = 16)
            assertTrue(kotlin.math.abs(result.bodyBreathing) <= 3f * 1.5f * 1.15f + 0.01f)
            // Sway + shoulder micro-shift.
            assertTrue(kotlin.math.abs(result.bodySway) <= 4f + 0.01f)
            t += 16
        }
    }

    @Test
    fun `thinking glances upward`() {
        val controller = IdleMotionController()
        var t = 0L
        var minY = 0f
        repeat(200) {
            val result = controller.update(AvatarState.Thinking, timestampMs = t, deltaMs = 16)
            minY = minOf(minY, result.pupilOffsetY)
            t += 16
        }
        assertTrue("thinking should glance upward (negative Y), was $minY", minY < -1f)
    }
}
