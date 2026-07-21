# Free Avatar Options (No Rive Subscription)

You do **not** need to pay for Rive to ship this tutor app. Here is what costs money vs what is free.

## Rive pricing (why it looked paid)

| Thing | Cost |
|---|---|
| **Rive Editor** (learn & design) | Free tier exists |
| **Export `.riv` for production apps** | Paid plan (~$9/seat/month) — [rive.app/pricing](https://rive.app/pricing) |
| **Marketplace "For Hire" assets** | Paid to creator |
| **Marketplace CC BY + Download** | Free to remix in editor — but custom export still needs paid plan |
| **Rive Android runtime** (`rive-android`) | Free, open source (MIT) |
| **Sample `.riv` in this repo** (`tutor_demo.riv`) | Free — from [rive-android GitHub](https://github.com/rive-app/rive-android) |

So: marketplace characters can show a price, and **custom Rive export for your own app** needs a subscription. That is optional for this project.

---

## Recommended: Jetpack Compose (100% free) — already built

**Default renderer in the app.** No subscription, no asset store.

Includes everything from `Goal.md.txt`:

- 6 animation layers (lip sync, head, eyes, body, hands, emotion)
- Phoneme lip sync v2
- Keyword gestures
- 60 FPS idle (blink, breathing, sway)
- All avatar states

Use **Demo: Gravity Lesson** with renderer set to **Compose** (default).

Code: `app/.../renderer/AvatarRenderer.kt`

To improve the look for free: replace colors, add PNG/SVG parts in Compose Canvas, or import free vector assets (see below).

---

## Option 2: Bundled Rive demo (free, limited)

`tutor_demo.riv` is an open-source sample mascot. It plays idle animation only — no custom lip sync bindings.

Toggle **Switch to Rive** in the app to preview. Good for testing the Rive pipeline, not required for production.

---

## Option 3: Lottie (free library + free animations)

| Pros | Cons |
|---|---|
| Free runtime ([airbnb/lottie](https://github.com/airbnb/lottie)) | Hard to drive 6 real-time layers |
| Thousands of free files on [LottieFiles](https://lottiefiles.com/free-animations) | Lip sync needs many pre-made mouth JSONs or remapping |
| Easy to drop one animation | Less suited than Compose for live AI tutor |

Best for: loading a single idle loop or celebration animation, not full conversational avatar control.

---

## Option 4: Free art you can use with Compose

All free for app use (check each license):

| Source | Use for |
|---|---|
| [Open Peeps](https://www.openpeeps.com/) (CC0) | Character illustrations → trace in Compose |
| [Humaaans](https://humaaans.com/) (free mix) | Modular body parts |
| [SVG Repo](https://www.svgrepo.com/) | Mouth/eye SVGs as Compose paths |
| Android Vector Drawable (XML) | Import into Compose `ImageVector` |

Wire them to the same `AvatarFrame` fields the Compose renderer already uses.

---

## Option 5: Paid Rive (only if you want designer workflow later)

If you later pay for Rive export, follow `TUTOR_AVATAR_RIVE_SPEC.md`. The Android bridge is already implemented.

---

## What we recommend for you

```
Production (free)  →  Compose renderer  (default)
Optional preview   →  Rive demo mascot  (bundled, free OSS)
Skip for now       →  Marketplace paid characters / Rive export plan
```

Your animation engine is **renderer-agnostic** — swapping Rive for Compose (or Lottie later) does not change dialogue, lip sync, or gestures.
