package com.avatar.tutor.dialogue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SentenceSegmenterTest {

    @Test
    fun `blank buffer yields nothing`() {
        val (complete, remainder) = SentenceSegmenter.extractCompleteSentences("")
        assertTrue(complete.isEmpty())
        assertEquals("", remainder)
    }

    @Test
    fun `extracts finished sentences and keeps the trailing partial one buffered`() {
        val (complete, remainder) = SentenceSegmenter.extractCompleteSentences(
            "Gravity pulls objects. It acts toward Earth. Let's see an exper"
        )
        assertEquals(listOf("Gravity pulls objects.", "It acts toward Earth."), complete)
        assertEquals("Let's see an exper", remainder)
    }

    @Test
    fun `a single finished sentence with no trailing text is returned whole`() {
        val (complete, remainder) = SentenceSegmenter.extractCompleteSentences("Great job observing!")
        assertEquals(listOf("Great job observing!"), complete)
        assertEquals("", remainder)
    }

    @Test
    fun `longer text takes proportionally longer to speak at the same rate`() {
        val short = SentenceSegmenter.estimateDurationMs("Hello there")
        val long = SentenceSegmenter.estimateDurationMs(
            "This is a much longer sentence with many more words in it"
        )
        assertTrue(long > short)
    }

    @Test
    fun `duration never drops below the floor even for a single short word`() {
        assertEquals(800L, SentenceSegmenter.estimateDurationMs("Hi"))
    }
}
