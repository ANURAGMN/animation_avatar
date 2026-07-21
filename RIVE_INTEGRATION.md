# Rive Integration Guide

This project uses the **Rive Compose API** (`app.rive:rive-android`) to render the tutor avatar at 60 FPS with state machines and data binding.

## Quick Start

1. Open in Android Studio and sync Gradle.
2. Run the app — **Rive** is the default renderer.
3. Tap **Demo: Gravity Lesson** to drive the animation engine.
4. Use **Switch to Compose** to compare the fallback vector renderer.

## Bundled Demo Asset

`app/src/main/res/raw/tutor_demo.riv` is a lightweight Rive mascot sample (~28 KB). It plays its built-in idle state machine out of the box.

Full data-binding control requires a custom `.riv` file (see schema below).

## Swap In Your Tutor Avatar

1. Design your avatar in [Rive Editor](https://rive.app) with independent parts (Head, Body, Eyes, Mouth, Arms, etc.).
2. Add a **State Machine** with states matching `Goal.md.txt`:
   - Idle, Listening, Thinking, Speaking, Happy, Confused, Celebrating, Explaining
3. Create a **View Model** with the properties listed in [View Model Schema](#view-model-schema).
4. Export as `.riv` and place it in `app/src/main/res/raw/tutor_avatar.riv`.
5. Update `RiveAvatarConfig.Default` in `RiveAvatarConfig.kt`:

```kotlin
val Default = RiveAvatarConfig(
    riveResource = R.raw.tutor_avatar,
    artboardName = "Tutor",           // optional — null uses default
    stateMachineName = "AvatarSM",    // optional — null uses default
    viewModelName = "TutorViewModel"  // optional — null uses artboard default
)
```

## Architecture

```
AvatarAnimationEngine
        │ AvatarFrame (60 FPS)
        ▼
RiveAvatarBridge          ← maps frame → ViewModelInstance properties
        │
        ▼
RiveAvatarRenderer        ← Rive() composable + rememberViewModelInstance
        │
        ▼
tutor_avatar.riv          ← State Machine + layered animations
```

The bridge uses **safe setters** (`runCatching`) so missing properties on demo assets never crash the app.

## View Model Schema

Create these properties in your Rive View Model and bind them to artboard elements:

| Property Path | Type | Source |
|---|---|---|
| `AvatarState` | Enum | Idle, Listening, Thinking, Speaking, Happy, Confused, Celebrating, Explaining |
| `MouthShape` | Enum | Closed, A, E, I, O, U, Smile |
| `IsSpeaking` | Boolean | true while Speaking / Explaining |
| `Head/RotationX` | Number | Nod / tilt (degrees) |
| `Head/RotationY` | Number | Turn |
| `Head/RotationZ` | Number | Lean |
| `Eyes/PupilX` | Number | Gaze offset |
| `Eyes/PupilY` | Number | Gaze offset |
| `Body/Breathing` | Number | Idle breathing amplitude |
| `Body/Sway` | Number | Idle sway |
| `Body/Lean` | Number | Posture lean |
| `Emotion/Smile` | Number | 0–1 |
| `Emotion/Eyebrow` | Number | 0–1 |
| `Emotion/Surprise` | Number | 0–1 |
| `Gesture` | Enum | None, PointDown, PointForward, PointLeft, Wave, Clap, Explain, ThumbsUp |

### Gesture Triggers (optional)

For one-shot gesture animations, add **Trigger** properties:

- `Gesture/Trigger/PointDown`
- `Gesture/Trigger/PointForward`
- `Gesture/Trigger/PointLeft`
- `Gesture/Trigger/Wave`
- `Gesture/Trigger/Clap`
- `Gesture/Trigger/Explain`
- `Gesture/Trigger/ThumbsUp`

The bridge fires these when the gesture changes during a sentence.

## Customizing Bindings

If your Rive file uses different property names, override in code:

```kotlin
AvatarDisplay(
    frame = frame,
    mode = AvatarRendererMode.Rive,
    riveConfig = RiveAvatarConfig(
        riveResource = R.raw.tutor_avatar,
        bindings = RiveAvatarBindings(
            avatarState = "State",
            mouthShape = "Lips/Shape",
            // ...
        )
    )
)
```

## Recommended Rive Marketplace Assets

Free CC-BY characters to remix for your tutor:

- [Assistant Character](https://rive.app/marketplace/20733-39021-assistant-character/) — waving, idle
- [My Avatar](https://rive.app/marketplace/554-1038-my-avatar/) — blink + state machine
- [Avatar Creator tutorial](https://rive.app/use-cases/avatar-creator-tutorial) — rigging walkthrough

## Performance

- Rive runs on a dedicated worker thread (`rememberRiveWorker`).
- The animation engine tick stays on the ViewModel coroutine (~16 ms).
- Property updates happen in `LaunchedEffect(frame)` — only when the frame changes.
- Target: < 5 ms bridge work per frame, < 50 MB memory (per Goal.md).

## Troubleshooting

| Issue | Fix |
|---|---|
| Blank Rive view | Check Logcat for load errors; verify `.riv` is in `res/raw/` |
| Idle plays but no lip sync | Add View Model bindings per schema above |
| Gestures don't fire | Add Trigger properties or use Enum + SM transitions |
| Trigger ignored when settled | Upgrade to `rive-android` 11.4+ (trigger dirtying fix) |
