package com.avatar.tutor.planner

import com.avatar.tutor.core.EmotionType
import com.avatar.tutor.core.HandGesture
import com.avatar.tutor.core.HeadMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GesturePlannerTest {

    @Test
    fun `celebratory keywords trigger a clap and celebrating emotion`() {
        val plan = GesturePlanner.plan("Excellent work today!")
        assertEquals(HandGesture.Clap, plan.gesture)
        assertEquals(EmotionType.Celebrating, plan.emotion)
        assertEquals(HeadMotion.Nod, plan.headMotion)
    }

    @Test
    fun `question keywords raise eyebrows and show confusion`() {
        val plan = GesturePlanner.plan("Why does this happen?")
        assertEquals(EmotionType.Confused, plan.emotion)
        assertTrue(plan.eyebrowRaise)
        assertEquals(HeadMotion.Shake, plan.headMotion)
    }

    @Test
    fun `gravity keyword opens palms with emphasis while teaching`() {
        val plan = GesturePlanner.plan("Gravity pulls objects toward the Earth.")
        assertEquals(HandGesture.OpenPalm, plan.gesture)
        assertEquals(EmotionType.Teaching, plan.emotion)
        assertTrue(plan.holdEmphasis)
        assertTrue(plan.eyebrowRaise)
    }

    @Test
    fun `unmatched sentence falls back to a generic explaining gesture`() {
        val plan = GesturePlanner.plan("Photosynthesis converts light into energy.")
        assertEquals(HandGesture.Explain, plan.gesture)
        assertEquals(EmotionType.Teaching, plan.emotion)
        assertEquals(HeadMotion.SmallNod, plan.headMotion)
    }
}
