# Avatar Tutor — Real-Time Animation System



Android implementation of the architecture described in `Goal.md.txt`.



## Architecture



```

Gemini (stream) → Dialogue Manager → Gesture Planner + TTS timing

                                   → Avatar Animation Engine (6 layers)

                                   → Compose Renderer (default, free) OR Rive (optional)

```



## What's Implemented



| Goal.md Section | Status |

|---|---|

| Avatar states (Idle, Listening, Thinking, Speaking, etc.) | Done |

| 6 animation layers (Lip Sync, Head, Eyes, Body, Hands, Emotion) | Done |

| Sentence segmentation from streamed text | Done |

| Keyword-based gesture planner | Done |

| Lip sync v2 (phoneme mapping from spoken text) | Done |

| Idle motion (breathing, blink, sway, eye movement) | Done |

| 60 FPS animation loop (~16ms tick) | Done |

| Streaming demo (simulates Gemini chunks) | Done |

| Rive renderer (optional, bundled OSS demo) | Done |



**Free production path:** [FREE_AVATAR_OPTIONS.md](FREE_AVATAR_OPTIONS.md)  

**Optional Rive custom asset:** [TUTOR_AVATAR_RIVE_SPEC.md](TUTOR_AVATAR_RIVE_SPEC.md) (requires Rive export subscription)



## Run



1. Open the project in Android Studio (Hedgehog or newer).

2. Sync Gradle and run on an emulator or device (API 26+).

3. Tap **Demo: Gravity Lesson** — default **Compose** renderer (free, full lip sync + gestures).

4. Toggle **Switch to Rive** to preview the bundled open-source mascot demo.



## Project Structure



```

app/src/main/java/com/avatar/tutor/

├── core/           AvatarState, animation types, AvatarFrame

├── dialogue/       DialogueManager, SentenceSegmenter

├── planner/        GesturePlanner (keyword rules)

├── animation/      AvatarAnimationEngine + PhonemeMapper

├── renderer/       AvatarDisplay, Compose + optional Rive

├── AvatarViewModel.kt

└── MainActivity.kt



app/src/main/res/raw/

├── tutor_demo.riv     Free OSS Rive sample (optional preview)

└── tutor_avatar.riv   Placeholder (replace only if using paid Rive export)

```



## Next Steps (from Goal.md)



- Wire real Gemini streaming API

- Integrate TTS engine (ExoPlayer / Android TTS)

- Improve Compose character art (free SVG / vector assets)

- Emotion detection from LLM structured output



## Performance Targets



- Animation update: ~16ms frame budget (target < 5ms per layer)

- Compose renderer: lightweight vector drawing, no sprite sheets

- Memory: minimal allocations per frame (reuse controllers)


