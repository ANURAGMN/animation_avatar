package com.avatar.tutor.renderer

import app.rive.ViewModelInstance
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.HandGesture

/**
 * Maps [AvatarFrame] from the animation engine onto Rive View Model properties.
 * Missing properties are ignored so demo assets still render.
 */
object RiveAvatarBridge {

    private var lastLeftGesture: HandGesture = HandGesture.None
    private var lastRightGesture: HandGesture = HandGesture.None
    private var lastBlinkFrame: Boolean = false

    fun applyFrame(
        vmi: ViewModelInstance,
        frame: AvatarFrame,
        config: RiveAvatarConfig = RiveAvatarConfig.Default
    ) {
        val b = config.bindings

        vmi.setEnumSafe(b.avatarState, frame.state.toRiveEnum())
        vmi.setEnumSafe(b.mouthShape, frame.mouthShape.toRiveEnum())
        vmi.setBooleanSafe(b.isSpeaking, frame.state == com.avatar.tutor.core.AvatarState.Speaking ||
            frame.state == com.avatar.tutor.core.AvatarState.Explaining)

        vmi.setNumberSafe(b.headRotationX, frame.headRotationX)
        vmi.setNumberSafe(b.headRotationY, frame.headRotationY)
        vmi.setNumberSafe(b.headRotationZ, frame.headRotationZ)
        vmi.setNumberSafe(b.pupilOffsetX, frame.pupilOffsetX)
        vmi.setNumberSafe(b.pupilOffsetY, frame.pupilOffsetY)
        vmi.setNumberSafe(b.bodyBreathing, frame.bodyBreathing)
        vmi.setNumberSafe(b.bodySway, frame.bodySway)
        vmi.setNumberSafe(b.bodyLean, frame.bodyLean)
        vmi.setNumberSafe(b.smileAmount, frame.smileAmount)
        vmi.setNumberSafe(b.eyebrowOffset, frame.eyebrowOffset)
        vmi.setNumberSafe(b.eyeSurprise, frame.eyeSurprise)

        vmi.setEnumSafe(b.gesture, frame.leftHandGesture.toRiveEnum())

        if (frame.eyeMotion == com.avatar.tutor.core.EyeMotion.Blink && !lastBlinkFrame) {
            vmi.fireTriggerSafe(b.blinkTrigger)
        }
        lastBlinkFrame = frame.eyeMotion == com.avatar.tutor.core.EyeMotion.Blink

        fireGestureIfChanged(vmi, frame.leftHandGesture, lastLeftGesture, b)
        if (frame.rightHandGesture != frame.leftHandGesture) {
            fireGestureIfChanged(vmi, frame.rightHandGesture, lastRightGesture, b)
        }
        lastLeftGesture = frame.leftHandGesture
        lastRightGesture = frame.rightHandGesture
    }

    fun resetGestureMemory() {
        lastLeftGesture = HandGesture.None
        lastRightGesture = HandGesture.None
        lastBlinkFrame = false
    }

    private fun fireGestureIfChanged(
        vmi: ViewModelInstance,
        current: HandGesture,
        previous: HandGesture,
        bindings: RiveAvatarBindings
    ) {
        if (current == previous || current == HandGesture.None) return
        bindings.gestureTrigger(current)?.let { vmi.fireTriggerSafe(it) }
    }

    private fun ViewModelInstance.setNumberSafe(path: String, value: Float) {
        runCatching { setNumber(path, value) }
    }

    private fun ViewModelInstance.setBooleanSafe(path: String, value: Boolean) {
        runCatching { setBoolean(path, value) }
    }

    private fun ViewModelInstance.setEnumSafe(path: String, value: String) {
        runCatching { setEnum(path, value) }
    }

    private fun ViewModelInstance.fireTriggerSafe(path: String) {
        runCatching { fireTrigger(path) }
    }
}
