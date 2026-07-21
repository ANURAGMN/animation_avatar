package com.avatar.tutor.renderer

import com.avatar.tutor.R

/**
 * Preset configs for bundled and production Rive assets.
 */
object RiveAvatarPresets {

    /** Demo mascot — idle only, no data bindings */
    val Demo = RiveAvatarConfig(
        riveResource = R.raw.tutor_demo,
        artboardName = "mascot"
    )

    /**
     * Production tutor avatar — export from Rive Editor using TUTOR_AVATAR_RIVE_SPEC.md.
     * Placeholder uses tutor_demo copy; replace tutor_avatar.riv after export.
     */
    val Tutor = RiveAvatarConfig(
        riveResource = R.raw.tutor_avatar,
        artboardName = "mascot",       // → "Tutor" after Rive export
        stateMachineName = null,       // → "AvatarSM" after Rive export
        viewModelName = null,          // → "TutorViewModel" after Rive export
        bindings = RiveAvatarBindings.Tutor
    )
}
