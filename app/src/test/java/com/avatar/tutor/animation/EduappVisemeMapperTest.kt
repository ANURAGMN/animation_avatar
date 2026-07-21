package com.avatar.tutor.animation

import com.avatar.tutor.core.Viseme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EduappVisemeMapperTest {

    @Test
    fun `blank text yields no viseme frames`() {
        assertTrue(EduappVisemeMapper.visemeTimelineForText("").isEmpty())
    }

    @Test
    fun `bilabial and vowel letters map to closed or round visemes`() {
        val frames = EduappVisemeMapper.visemeTimelineForText("mom")
        assertTrue(frames.all { it.viseme == Viseme.Closed || it.viseme == Viseme.Round })
    }

    @Test
    fun `consecutive frames with the same viseme are merged into one`() {
        val frames = EduappVisemeMapper.visemeTimelineForText("aaa")
        assertEquals(1, frames.size)
        assertEquals(Viseme.Open, frames.first().viseme)
    }

    @Test
    fun `a faster speech rate produces a shorter total duration for the same text`() {
        val slow = EduappVisemeMapper.visemeTimelineForText("hello there", speechRate = 0.5f)
        val fast = EduappVisemeMapper.visemeTimelineForText("hello there", speechRate = 1.5f)

        val slowTotal = slow.sumOf { it.durationMs }
        val fastTotal = fast.sumOf { it.durationMs }

        assertTrue("expected faster speech to take less time ($fastTotal >= $slowTotal)", fastTotal < slowTotal)
    }
}
