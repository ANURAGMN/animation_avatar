package com.avatar.tutor.planner

import com.avatar.tutor.core.EmotionType
import com.avatar.tutor.core.GesturePlan
import com.avatar.tutor.core.HandGesture
import com.avatar.tutor.core.HeadMotion

object GesturePlanner {

    private data class KeywordRule(
        val keywords: List<String>,
        val gesture: HandGesture,
        val emotion: EmotionType = EmotionType.Neutral,
        val head: HeadMotion = HeadMotion.None,
        val eyebrowRaise: Boolean = false,
        val holdEmphasis: Boolean = false
    )

    private val rules = listOf(
        KeywordRule(
            listOf("excellent", "amazing", "perfect", "well done"),
            HandGesture.Clap, EmotionType.Celebrating, HeadMotion.Nod
        ),
        KeywordRule(
            listOf("great job", "good job", "nice work"),
            HandGesture.Clap, EmotionType.Happy, HeadMotion.SmallNod
        ),
        KeywordRule(
            listOf("look at this", "look here", "see here", "over here", "observe", "notice", "watch"),
            HandGesture.PointForward, EmotionType.Teaching, HeadMotion.SmallNod
        ),
        KeywordRule(
            listOf("think about", "think", "consider", "imagine"),
            HandGesture.Think, EmotionType.Neutral, HeadMotion.Tilt
        ),
        KeywordRule(
            listOf("?", "why", "how", "what"),
            HandGesture.None, EmotionType.Confused, HeadMotion.Shake, eyebrowRaise = true
        ),
        // Key teaching moment — lean/hold pose on gravity / earth statements.
        KeywordRule(
            listOf("gravity", "toward the earth", "toward earth"),
            HandGesture.OpenPalm, EmotionType.Teaching, HeadMotion.Emphasis,
            eyebrowRaise = true, holdEmphasis = true
        ),
        KeywordRule(
            listOf("down", "below", "ground"),
            HandGesture.PointDown, EmotionType.Teaching, HeadMotion.SmallNod
        ),
        KeywordRule(
            listOf("let's calculate", "calculate", "solve", "equation"),
            HandGesture.OpenPalm, EmotionType.Explaining, HeadMotion.Emphasis, holdEmphasis = true
        ),
        KeywordRule(
            listOf("let's", "we will", "together"),
            HandGesture.Wave, EmotionType.Happy, HeadMotion.SmallNod
        ),
        KeywordRule(
            listOf("explain", "because", "means", "therefore"),
            HandGesture.Explain, EmotionType.Explaining, HeadMotion.Emphasis
        )
    )

    fun plan(sentence: String): GesturePlan {
        val lower = sentence.lowercase()

        for (rule in rules) {
            if (rule.keywords.any { lower.contains(it) }) {
                return GesturePlan(
                    gesture = rule.gesture,
                    emotion = rule.emotion,
                    headMotion = rule.head,
                    eyebrowRaise = rule.eyebrowRaise,
                    holdEmphasis = rule.holdEmphasis
                )
            }
        }

        // Default: soft explain + small nod — not a constant big gesture.
        return GesturePlan(
            gesture = HandGesture.Explain,
            emotion = EmotionType.Teaching,
            headMotion = HeadMotion.SmallNod
        )
    }
}
