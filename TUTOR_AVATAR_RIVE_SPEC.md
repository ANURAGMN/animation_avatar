# Tutor Avatar — Rive Editor Build Spec

> **Cost note:** Custom `.riv` export for production apps requires a [paid Rive plan](https://rive.app/pricing).  
> For a **100% free** path, use the built-in **Compose renderer** instead — see [FREE_AVATAR_OPTIONS.md](FREE_AVATAR_OPTIONS.md).

Build this file in [Rive Editor](https://editor.rive.app) and export as:

`app/src/main/res/raw/tutor_avatar.riv`

The Android app is already wired: `RiveAvatarPresets.Tutor` + phoneme lip sync v2 + gesture triggers.

---

## 1. Artboard Setup

| Setting | Value |
|---|---|
| Artboard name | `Tutor` |
| Size | 400 × 500 px |
| Default state machine | `AvatarSM` |

### Layer hierarchy (independent parts — no sprite sheets)

```
Tutor (artboard)
├── Body          ← breathing, sway, lean
├── Head          ← rotation X/Y/Z
│   ├── Hair
│   ├── Face
│   ├── Eyes      ← pupil X/Y, blink
│   ├── Eyebrows  ← emotion raise
│   └── Mouth     ← lip sync shapes
├── LeftArm       ← gestures
└── RightArm      ← gestures
```

Use **bones + constraints** so head, arms, and mouth move independently (Goal.md Layer 1–6).

---

## 2. Mouth Shapes (Layer 1 — Lip Sync)

Create **7 mouth keyframes** (separate shapes or nested artboard `Mouth`):

| Enum value | Visual |
|---|---|
| `Closed` | Lips together, rest pose |
| `A` | Open wide (ah) |
| `E` | Medium open (eh) |
| `I` | Wide smile stretch (ee) |
| `O` | Round open (oh) |
| `U` | Pursed (oo) |
| `Smile` | Closed happy curve |

Bind `MouthShape` enum (View Model) to a **Blend State 1D** or **direct enum transitions** on the mouth group.

The app sends phoneme timelines (v2): e.g. "Hello" → `Closed → A → E → Closed → A → O`.

---

## 3. State Machine — `AvatarSM`

### Top-level states (AvatarState enum)

```
                    ┌─────────────┐
         ┌─────────►│    Idle     │◄────────┐
         │          └──────┬──────┘         │
         │                 │                 │
    ┌────▼────┐      ┌─────▼─────┐     ┌─────▼──────┐
    │Listening│      │ Thinking  │     │ Celebrating│
    └────┬────┘      └─────┬─────┘     └────────────┘
         │                 │
         │           ┌─────▼─────┐
         │           │ Speaking  │◄── IsSpeaking = true
         │           └─────┬─────┘
         │           ┌─────▼─────┐
         └───────────│Explaining │
                     └───────────┘

    ┌────────┐   ┌──────────┐
    │ Happy  │   │ Confused │
    └────────┘   └──────────┘
```

| State | Animation behavior |
|---|---|
| **Idle** | Breathing loop, random blink, micro head sway |
| **Listening** | Slight forward lean, attentive eyes |
| **Thinking** | Head tilt up, slower blink |
| **Speaking** | Lip sync active, subtle head nod |
| **Explaining** | Lip sync + explain gesture ready |
| **Happy** | Smile morph, relaxed posture |
| **Confused** | Eyebrows up, head tilt |
| **Celebrating** | Bounce, big smile, clap-ready |

**Transition rule:** bind `AvatarState` enum (View Model) → each enum value triggers transition to matching state.

---

## 4. Gesture Layer (Layer 5 — Hands)

### Enum property: `Gesture`

Values: `None`, `PointDown`, `PointForward`, `PointLeft`, `Wave`, `Clap`, `Explain`, `ThumbsUp`

### One-shot triggers (parallel to enum)

| Trigger path | When fired |
|---|---|
| `Gesture/Trigger/PointDown` | "gravity", "earth", "down" |
| `Gesture/Trigger/PointForward` | "observe", "watch" |
| `Gesture/Trigger/PointLeft` | "look here" |
| `Gesture/Trigger/Wave` | "let's", "together" |
| `Gesture/Trigger/Clap` | "excellent", "perfect" |
| `Gesture/Trigger/Explain` | "because", "means" |
| `Gesture/Trigger/ThumbsUp` | "great job" |

Each trigger plays a **400–800 ms** one-shot animation on the arm layer, then blends back to idle arm pose.

---

## 5. View Model — `TutorViewModel`

Create one View Model, bind to `AvatarSM`, assign as artboard default.

### Root properties

| Path | Type | Range / values |
|---|---|---|
| `AvatarState` | Enum | Idle, Listening, Thinking, Speaking, Happy, Confused, Celebrating, Explaining |
| `MouthShape` | Enum | Closed, A, E, I, O, U, Smile |
| `IsSpeaking` | Boolean | — |
| `Gesture` | Enum | None, PointDown, PointForward, PointLeft, Wave, Clap, Explain, ThumbsUp |

### Nested: `Head`

| Path | Type | Bind to |
|---|---|---|
| `Head/RotationX` | Number | -15 … 15 (nod) |
| `Head/RotationY` | Number | -20 … 20 (turn) |
| `Head/RotationZ` | Number | -10 … 10 (tilt) |

### Nested: `Eyes`

| Path | Type | Bind to |
|---|---|---|
| `Eyes/PupilX` | Number | -5 … 5 |
| `Eyes/PupilY` | Number | -3 … 3 |
| `Eyes/Trigger/Blink` | Trigger | One-shot blink animation |

### Nested: `Body`

| Path | Type | Bind to |
|---|---|---|
| `Body/Breathing` | Number | -5 … 5 (Y scale or chest) |
| `Body/Sway` | Number | -5 … 5 (rotation) |
| `Body/Lean` | Number | -5 … 5 (X offset) |

### Nested: `Emotion`

| Path | Type | Bind to |
|---|---|---|
| `Emotion/Smile` | Number | 0 … 1 |
| `Emotion/Eyebrow` | Number | 0 … 1 |
| `Emotion/Surprise` | Number | 0 … 1 |

### Nested: `Gesture/Trigger/*`

Seven **Trigger** properties (see gesture table above).

---

## 6. Animation Priority (inside state machine)

Highest → lowest (Goal.md):

1. **Lip Sync** — `MouthShape` always wins on mouth layer
2. **Gesture** — arm one-shots overlay body
3. **Emotion** — eyebrows + smile blend
4. **Head** — rotation numbers additive
5. **Idle** — breathing + sway always running in background

Use **nested state machines** or **layered blend states** so lip sync never cancels arm gestures.

---

## 7. Recommended Build Order

1. Draw modular character (head, body, arms separate)
2. Rig with bones (head bone, jaw bone, left/right arm)
3. Animate 7 mouth shapes
4. Animate idle breathing + blink
5. Animate 8 gesture one-shots
6. Create `TutorViewModel` with all properties above
7. Build `AvatarSM` with enum-driven state transitions
8. Bind every View Model property to artboard elements
9. Export → replace `tutor_avatar.riv`
10. Update `RiveAvatarPresets.Tutor`:

```kotlin
artboardName = "Tutor"
stateMachineName = "AvatarSM"
viewModelName = "TutorViewModel"
```

---

## 8. Quick Start from Marketplace

Remix a CC-BY character instead of drawing from scratch:

1. [Assistant Character](https://rive.app/marketplace/20733-39021-assistant-character/) — idle + wave
2. [My Avatar](https://rive.app/marketplace/554-1038-my-avatar/) — blink + SM
3. [Avatar Creator tutorial](https://rive.app/use-cases/avatar-creator-tutorial)

Then add: 7 mouth shapes, `TutorViewModel` properties, rename artboard to `Tutor`.

---

## 9. Verify on Device

1. Replace `tutor_avatar.riv` in `res/raw/`
2. Update preset artboard/SM names (step 10)
3. Run app → **Demo: Gravity Lesson**
4. Check Logcat tag `RiveTutor` for binding debug (if enabled)

Expected: mouth moves per word phonemes, arms gesture on keywords, never frozen idle.

---

## 10. File Size Target

- Keep under **500 KB** (Goal.md: tiny asset size)
- Avoid embedded raster images; use vectors
- Single artboard + one state machine
