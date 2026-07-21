package com.avatar.tutor.renderer

import com.avatar.tutor.R
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.core.HandGesture
import com.avatar.tutor.core.MouthShape

/**
 * Data-binding schema for a custom tutor .riv file.
 *
 * Replace [demoRiveResource] with your own artboard once the Rive file
 * exposes these View Model properties (see RIVE_INTEGRATION.md).
 */
data class RiveAvatarConfig(
    val riveResource: Int = demoRiveResource,
    val artboardName: String? = null,
    val stateMachineName: String? = null,
    val viewModelName: String? = null,
    val bindings: RiveAvatarBindings = RiveAvatarBindings.Default
) {
    companion object {
        /** Bundled mascot sample */
        val demoRiveResource = R.raw.tutor_demo

        /** @see RiveAvatarPresets.Tutor for production config */
        val Default = RiveAvatarConfig()
    }
}

data class RiveAvatarBindings(
    val avatarState: String = "AvatarState",
    val mouthShape: String = "MouthShape",
    val isSpeaking: String = "IsSpeaking",
    val headRotationX: String = "Head/RotationX",
    val headRotationY: String = "Head/RotationY",
    val headRotationZ: String = "Head/RotationZ",
    val pupilOffsetX: String = "Eyes/PupilX",
    val pupilOffsetY: String = "Eyes/PupilY",
    val bodyBreathing: String = "Body/Breathing",
    val bodySway: String = "Body/Sway",
    val bodyLean: String = "Body/Lean",
    val smileAmount: String = "Emotion/Smile",
    val eyebrowOffset: String = "Emotion/Eyebrow",
    val eyeSurprise: String = "Emotion/Surprise",
    val gesture: String = "Gesture",
    val gestureTriggerPrefix: String = "Gesture/Trigger/",
    val blinkTrigger: String = "Eyes/Trigger/Blink"
) {
    companion object {
        val Default = RiveAvatarBindings()

        /** Matches [TUTOR_AVATAR_RIVE_SPEC.md] exactly */
        val Tutor = RiveAvatarBindings()
    }

    fun gestureTrigger(gesture: HandGesture): String? = when (gesture) {
        HandGesture.None, HandGesture.Relaxed -> null
        HandGesture.PointDown -> "${gestureTriggerPrefix}PointDown"
        HandGesture.PointForward -> "${gestureTriggerPrefix}PointForward"
        HandGesture.PointLeft -> "${gestureTriggerPrefix}PointLeft"
        HandGesture.Wave -> "${gestureTriggerPrefix}Wave"
        HandGesture.Clap -> "${gestureTriggerPrefix}Clap"
        HandGesture.Explain, HandGesture.OpenPalm -> "${gestureTriggerPrefix}Explain"
        HandGesture.Think -> "${gestureTriggerPrefix}PointLeft"
        HandGesture.ThumbsUp -> "${gestureTriggerPrefix}ThumbsUp"
    }
}

fun AvatarState.toRiveEnum(): String = name

fun MouthShape.toRiveEnum(): String = name

fun HandGesture.toRiveEnum(): String = when (this) {
    HandGesture.None -> "None"
    else -> name
}
