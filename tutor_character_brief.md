# Tutor Mascot — Art Direction Brief (Flat Modern Mascot)

Goal: a friendly **flat-vector mascot** for the AI tutor — the Duolingo/Headspace school of
character design. Bold simple shapes, flat colors, minimal shading, instantly readable and
polished at small sizes. It will be driven by the app's portrait pipeline (blink, mouth /
lip-sync and gaze are animated **on top** of the static art), so the base must be a clean,
neutral, front-facing pose.

## Style
- **Flat vector**, bold clean shapes, **flat fills** (no realistic shading, no gradients-as-realism;
  at most one soft accent shadow). Thick friendly forms, rounded corners.
- Limited, confident palette (2–4 main colors) that fits the app's teal / indigo / purple accents.
- **Front-facing bust**, centered, symmetrical.
- **Flat solid background** (transparent PNG preferred, or a single flat color). No scenery.
- Canvas **1024 × 1024** (square suits a mascot better than the 2:3 student portraits). No text, no watermark.

## Subject — pick one (recommended: friendly robot)
- **Friendly robot** *(recommended for an "AI" tutor)* — rounded head/body, big simple expressive
  eyes, a small antenna or headset, soft "teacher" cue like glasses or a little graduation cap.
  Thematic, cute, and no uncanny human-face problem.
- **Simple stylized human** — very flat, mascot-proportioned (big head, tiny body), glasses,
  minimal features. Friendly, not realistic.
- **Cute creature/blob** — an original approachable character with a clear face.

## Pose (critical for the app overlays)
- Facing **straight forward**, upright, symmetrical.
- **Mouth closed / simple neutral mouth**, **eyes open** looking forward (app animates blinks & mouth).
- No raised arms; simple bust or full rounded body, hands resting.
- Keep the **face area clean and roomy** so overlaid mouth/eye shapes sit naturally.

## Copy-paste generation prompt (robot version)
> Flat vector mascot illustration of a friendly AI tutor robot, bold simple rounded shapes, flat
> colors, minimal soft shading, big expressive friendly eyes, small round glasses, tiny antenna,
> front-facing symmetrical bust, neutral closed mouth, looking straight at the viewer, teal and
> indigo palette, transparent or flat background, clean modern app-mascot style (Duolingo /
> Headspace vibe), centered, 1024x1024, high quality, no text, no watermark.

Avoid: `realistic, 3D, photorealistic, detailed shading, gradients, busy background, text,
watermark, open mouth, looking away, human anime style`.

## Deliverable
1. Base neutral mascot as a **PNG (1024×1024, transparent background preferred)**, name `avatar_tutor.png`.
2. Generate **3–4 variations**, pick the most symmetric/centered face.
3. Optional later: **expression variants** (happy, thinking, surprised) in the identical pose — I can
   map those to the tutor's emotional states.

Once you drop `avatar_tutor.png` into the project (or share it here), I'll wire it into the portrait
pipeline as the Tutor character and tune the mouth/eye overlay positions.
