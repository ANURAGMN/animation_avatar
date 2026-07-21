package com.avatar.tutor.core

data class GesturePlan(
    val gesture: HandGesture,
    val emotion: EmotionType,
    val headMotion: HeadMotion,
    val eyebrowRaise: Boolean = false,
    /** Hold the final pose briefly for key teaching moments. */
    val holdEmphasis: Boolean = false
)

data class SentencePlan(
    val text: String,
    val gesturePlan: GesturePlan,
    val estimatedDurationMs: Long
)

data class AvatarFrame(
    val state: AvatarState,
    val mouthShape: MouthShape,
    val viseme: Viseme,
    val headRotationX: Float,
    val headRotationY: Float,
    val headRotationZ: Float,
    val eyeMotion: EyeMotion,
    val eyeBlinkProgress: Float = 0f,
    val pupilOffsetX: Float,
    val pupilOffsetY: Float,
    val bodySway: Float,
    val bodyBreathing: Float,
    val bodyLean: Float,
    val bodyBounce: Float = 0f,
    val leftArmAngle: Float,
    val rightArmAngle: Float,
    val leftHandGesture: HandGesture,
    val rightHandGesture: HandGesture,
    val eyebrowOffset: Float,
    val smileAmount: Float,
    val eyeSurprise: Float,
    val eyeSquint: Float = 0f
)
