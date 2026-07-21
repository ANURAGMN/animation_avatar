package com.avatar.tutor.animation

import com.avatar.tutor.core.MouthShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhonemeMapperTest {

    @Test
    fun `blank text maps to a single closed mouth shape`() {
        assertEquals(listOf(MouthShape.Closed), PhonemeMapper.mouthShapesForText(""))
        assertEquals(listOf(MouthShape.Closed), PhonemeMapper.mouthShapesForText("   "))
    }

    @Test
    fun `adjacent duplicate shapes are collapsed`() {
        val shapes = PhonemeMapper.mouthShapesForText("aa")
        assertEquals(listOf(MouthShape.A), shapes)
    }

    @Test
    fun `open vowels map to A or O`() {
        assertTrue(PhonemeMapper.mouthShapesForText("a").contains(MouthShape.A))
        assertTrue(PhonemeMapper.mouthShapesForText("o").contains(MouthShape.O))
    }

    @Test
    fun `labial consonants close the mouth`() {
        assertEquals(listOf(MouthShape.Closed), PhonemeMapper.mouthShapesForText("m"))
        assertEquals(listOf(MouthShape.Closed), PhonemeMapper.mouthShapesForText("b"))
    }

    @Test
    fun `a real word produces more than one mouth shape`() {
        val shapes = PhonemeMapper.mouthShapesForText("hello")
        assertTrue("expected multiple distinct shapes, got $shapes", shapes.size > 1)
    }
}
