package com.avatar.tutor.animation

import com.avatar.tutor.core.EmotionType
import com.avatar.tutor.core.HandGesture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmotionControllerTest {

    @Test
    fun `smile eases toward the target rather than jumping instantly`() {
        val controller = EmotionController()
        controller.setEmotion(EmotionType.Happy)

        val firstTick = controller.update(deltaMs = 16f)
        assertTrue(
            "should not jump straight to the Happy target of 0.7, was ${firstTick.smileAmount}",
            firstTick.smileAmount < 0.3f
        )

        var last = firstTick
        repeat(60) { last = controller.update(deltaMs = 16f) }
        assertTrue(
            "should have eased close to the Happy target of 0.7, was ${last.smileAmount}",
            last.smileAmount > 0.65f
        )
    }

    @Test
    fun `confused emotion raises eyebrows and adds a touch of surprise`() {
        val controller = EmotionController()
        controller.setEmotion(EmotionType.Confused)

        var last = controller.update(deltaMs = 16f)
        repeat(60) { last = controller.update(deltaMs = 16f) }

        assertTrue(last.eyebrowOffset > 0.4f)
        assertTrue(last.eyeSurprise > 0.1f)
    }
}

class HandGestureControllerTest {

    @Test
    fun `no gesture triggered stays relaxed`() {
        val controller = HandGestureController()
        val result = controller.update(timestampMs = 0)
        assertEquals(HandGesture.Relaxed, result.leftGesture)
        assertEquals(HandGesture.Relaxed, result.rightGesture)
    }

    @Test
    fun `a triggered single-hand gesture is active then relaxes after its duration`() {
        val controller = HandGestureController()
        controller.trigger(HandGesture.ThumbsUp, timestampMs = 0)

        // Note: single-hand gestures (point/thumbs-up) currently drive the LEFT hand slot.
        val mid = controller.update(timestampMs = 400)
        assertEquals(HandGesture.ThumbsUp, mid.leftGesture)
        assertEquals(HandGesture.None, mid.rightGesture)

        val after = controller.update(timestampMs = 1300)
        assertEquals(HandGesture.Relaxed, after.leftGesture)
        assertEquals(HandGesture.Relaxed, after.rightGesture)
    }

    @Test
    fun `wave animates both hands together`() {
        val controller = HandGestureController()
        controller.trigger(HandGesture.Wave, timestampMs = 0)

        val mid = controller.update(timestampMs = 300)
        assertEquals(HandGesture.Wave, mid.leftGesture)
        assertEquals(HandGesture.Wave, mid.rightGesture)
    }
}
