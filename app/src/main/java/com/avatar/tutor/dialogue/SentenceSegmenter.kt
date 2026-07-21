package com.avatar.tutor.dialogue

object SentenceSegmenter {

    private val sentenceEnd = Regex("(?<=[.!?])\\s+")

    fun extractCompleteSentences(buffer: String): Pair<List<String>, String> {
        if (buffer.isBlank()) return emptyList<String>() to buffer

        val parts = buffer.split(sentenceEnd)
        if (parts.size == 1) {
            val trimmed = buffer.trim()
            if (trimmed.endsWith('.') || trimmed.endsWith('!') || trimmed.endsWith('?')) {
                return listOf(trimmed) to ""
            }
            return emptyList<String>() to buffer
        }

        val complete = parts.dropLast(1).map { it.trim() }.filter { it.isNotEmpty() }
        val remainder = parts.last()
        return complete to remainder
    }

    fun estimateDurationMs(text: String, wordsPerMinute: Int = 160): Long {
        val wordCount = text.split(Regex("\\s+")).count { it.isNotBlank() }
        return ((wordCount.toFloat() / wordsPerMinute) * 60_000).toLong().coerceAtLeast(800)
    }
}
