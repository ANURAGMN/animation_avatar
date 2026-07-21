package com.avatar.tutor.dialogue

import com.avatar.tutor.animation.AvatarAnimationEngine
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.core.SentencePlan
import com.avatar.tutor.planner.GesturePlanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Orchestrates streamed text from Gemini (simulated here) into
 * sentence-level TTS + animation triggers.
 */
class DialogueManager(
    private val scope: CoroutineScope,
    private val animationEngine: AvatarAnimationEngine
) {
    private val _currentText = MutableStateFlow("")
    val currentText: StateFlow<String> = _currentText.asStateFlow()

    private val _spokenText = MutableStateFlow("")
    val spokenText: StateFlow<String> = _spokenText.asStateFlow()

    private val _state = MutableStateFlow(AvatarState.Idle)
    val state: StateFlow<AvatarState> = _state.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private var streamJob: Job? = null
    private var speakJob: Job? = null
    private val sentenceQueue = ArrayDeque<SentencePlan>()
    private var textBuffer = ""

    fun onStreamChunk(chunk: String) {
        textBuffer += chunk
        _currentText.value = textBuffer

        val (sentences, remainder) = SentenceSegmenter.extractCompleteSentences(textBuffer)
        textBuffer = remainder

        sentences.forEach { sentence ->
            val plan = GesturePlanner.plan(sentence)
            sentenceQueue.add(
                SentencePlan(
                    text = sentence,
                    gesturePlan = plan,
                    estimatedDurationMs = SentenceSegmenter.estimateDurationMs(sentence)
                )
            )
        }

        if (sentences.isNotEmpty() && speakJob?.isActive != true) {
            processQueue()
        }
    }

    fun startStream(fullResponse: String, wordsPerChunk: Int = 2, chunkDelayMs: Long = 120) {
        streamJob?.cancel()
        reset()

        streamJob = scope.launch {
            _isProcessing.value = true
            animationEngine.setThinking()
            _state.value = AvatarState.Thinking
            delay(200)

            val words = fullResponse.split(Regex("\\s+")).filter { it.isNotBlank() }
            var buffer = StringBuilder()

            words.forEachIndexed { index, word ->
                buffer.append(word)
                if (index < words.lastIndex) buffer.append(' ')
                onStreamChunk(word + if (index < words.lastIndex) " " else "")
                delay(chunkDelayMs)
            }

            if (textBuffer.isNotBlank()) {
                onStreamChunk(if (textBuffer.endsWith('.')) "" else ".")
            }

            while (speakJob?.isActive == true || sentenceQueue.isNotEmpty()) {
                delay(50)
            }

            _isProcessing.value = false
        }
    }

    private fun processQueue() {
        speakJob = scope.launch {
            while (sentenceQueue.isNotEmpty()) {
                val sentence = sentenceQueue.removeFirst()
                speakSentence(sentence)
            }
        }
    }

    private suspend fun speakSentence(plan: SentencePlan) {
        val startMs = System.currentTimeMillis()
        animationEngine.beginSpeaking(plan.gesturePlan, startMs, plan.text, plan.estimatedDurationMs)
        _state.value = animationEngine.update(startMs, 0).state
        _spokenText.value = plan.text

        delay(plan.estimatedDurationMs)

        animationEngine.endSpeaking()
        _state.value = AvatarState.Idle
        _spokenText.value = ""
        delay(150)
    }

    fun setListening(listening: Boolean) {
        if (listening) {
            animationEngine.setListening()
            _state.value = AvatarState.Listening
        } else if (!_isProcessing.value) {
            animationEngine.endSpeaking()
            _state.value = AvatarState.Idle
        }
    }

    fun reset() {
        streamJob?.cancel()
        speakJob?.cancel()
        sentenceQueue.clear()
        textBuffer = ""
        _currentText.value = ""
        _spokenText.value = ""
        _isProcessing.value = false
        animationEngine.endSpeaking()
        _state.value = AvatarState.Idle
    }
}
