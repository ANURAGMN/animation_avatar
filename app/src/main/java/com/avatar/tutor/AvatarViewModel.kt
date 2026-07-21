package com.avatar.tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avatar.tutor.animation.AvatarAnimationEngine
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.dialogue.DialogueManager
import kotlinx.coroutines.delay
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.core.Viseme
import com.avatar.tutor.renderer.AvatarRendererMode
import com.avatar.tutor.renderer.RiveAvatarBridge
import com.avatar.tutor.renderer.RiveAvatarPresets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AvatarViewModel : ViewModel() {

    private val animationEngine = AvatarAnimationEngine()
    private val dialogueManager = DialogueManager(viewModelScope, animationEngine)

    private val _frame = MutableStateFlow(defaultFrame())
    val frame: StateFlow<AvatarFrame> = _frame.asStateFlow()

    val currentText = dialogueManager.currentText
    val spokenText = dialogueManager.spokenText
    val avatarState = dialogueManager.state
    val isProcessing = dialogueManager.isProcessing

    private val _rendererMode = MutableStateFlow(AvatarRendererMode.Portrait)
    val rendererMode: StateFlow<AvatarRendererMode> = _rendererMode.asStateFlow()

    private val _character = MutableStateFlow(TutorCharacter.Boy)
    val character: StateFlow<TutorCharacter> = _character.asStateFlow()

    // Free-avatar customization: a choice of outfit colors.
    private val _outfitVariant = MutableStateFlow(0)
    val outfitVariant: StateFlow<Int> = _outfitVariant.asStateFlow()

    private val _hairStyle = MutableStateFlow(0)
    val hairStyle: StateFlow<Int> = _hairStyle.asStateFlow()

    private val _glassesStyle = MutableStateFlow(0)
    val glassesStyle: StateFlow<Int> = _glassesStyle.asStateFlow()

    private val _hairColor = MutableStateFlow(0)
    val hairColor: StateFlow<Int> = _hairColor.asStateFlow()

    private val _glassesColor = MutableStateFlow(0)
    val glassesColor: StateFlow<Int> = _glassesColor.asStateFlow()

    private val _neckStyle = MutableStateFlow(0)
    val neckStyle: StateFlow<Int> = _neckStyle.asStateFlow()

    private val _underEyeLine = MutableStateFlow(false)
    val underEyeLine: StateFlow<Boolean> = _underEyeLine.asStateFlow()

    fun toggleUnderEyeLine() {
        _underEyeLine.value = !_underEyeLine.value
    }

    // Preview overrides: pick a mood (0 auto), a gesture (0 auto), and trigger a spin.
    private val _moodOverride = MutableStateFlow(0)
    val moodOverride: StateFlow<Int> = _moodOverride.asStateFlow()

    private val _gestureOverride = MutableStateFlow(0)
    val gestureOverride: StateFlow<Int> = _gestureOverride.asStateFlow()

    private val _spinTrigger = MutableStateFlow(0)
    val spinTrigger: StateFlow<Int> = _spinTrigger.asStateFlow()

    fun cycleMood() {
        _moodOverride.value = (_moodOverride.value + 1) % 6
    }

    fun cycleGestureOverride() {
        _gestureOverride.value = (_gestureOverride.value + 1) % 6
    }

    fun spin() {
        _spinTrigger.value += 1
    }

    fun toggleOutfit() {
        _outfitVariant.value = (_outfitVariant.value + 1) % 4
    }

    fun cycleHairStyle() {
        _hairStyle.value = (_hairStyle.value + 1) % 3
    }

    fun cycleGlasses() {
        _glassesStyle.value = (_glassesStyle.value + 1) % 3
    }

    fun cycleHairColor() {
        _hairColor.value = (_hairColor.value + 1) % 3
    }

    fun cycleGlassesColor() {
        _glassesColor.value = (_glassesColor.value + 1) % 3
    }

    fun cycleNeck() {
        _neckStyle.value = (_neckStyle.value + 1) % 3
    }

    val riveConfig = RiveAvatarPresets.Demo

    private var lastTimestamp = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val delta = now - lastTimestamp
                lastTimestamp = now
                _frame.value = animationEngine.update(now, delta)
                delay(16) // ~60 FPS
            }
        }
    }

    fun demoStream() {
        dialogueManager.startStream(
            "Gravity pulls objects toward the Earth. " +
                "It acts on everything with mass. " +
                "Let's see an experiment. " +
                "Great job observing!"
        )
    }

    fun customStream(text: String) {
        dialogueManager.startStream(text)
    }

    fun setListening(listening: Boolean) {
        dialogueManager.setListening(listening)
    }

    fun reset() {
        dialogueManager.reset()
        RiveAvatarBridge.resetGestureMemory()
    }

    fun toggleRenderer() {
        _rendererMode.value = when (_character.value) {
            TutorCharacter.Free, TutorCharacter.Orb -> when (_rendererMode.value) {
                AvatarRendererMode.Compose -> AvatarRendererMode.Rive
                AvatarRendererMode.Rive -> AvatarRendererMode.Compose
                else -> AvatarRendererMode.Compose
            }
            else -> when (_rendererMode.value) {
                AvatarRendererMode.Portrait -> AvatarRendererMode.Compose
                AvatarRendererMode.Compose -> AvatarRendererMode.Rive
                AvatarRendererMode.Rive -> AvatarRendererMode.Portrait
            }
        }
    }

    fun selectCharacter(character: TutorCharacter) {
        _character.value = character
        _rendererMode.value = when (character) {
            TutorCharacter.Free, TutorCharacter.Orb -> AvatarRendererMode.Compose
            TutorCharacter.Boy, TutorCharacter.Girl -> AvatarRendererMode.Portrait
        }
    }

    private fun defaultFrame() = AvatarFrame(
        state = AvatarState.Idle,
        mouthShape = com.avatar.tutor.core.MouthShape.Closed,
        viseme = Viseme.Rest,
        headRotationX = 0f,
        headRotationY = 0f,
        headRotationZ = 0f,
        eyeMotion = com.avatar.tutor.core.EyeMotion.Neutral,
        pupilOffsetX = 0f,
        pupilOffsetY = 0f,
        bodySway = 0f,
        bodyBreathing = 0f,
        bodyLean = 0f,
        leftArmAngle = 6f,
        rightArmAngle = 6f,
        leftHandGesture = com.avatar.tutor.core.HandGesture.Relaxed,
        rightHandGesture = com.avatar.tutor.core.HandGesture.Relaxed,
        eyebrowOffset = 0f,
        smileAmount = 0.35f,
        eyeSurprise = 0f
    )
}
