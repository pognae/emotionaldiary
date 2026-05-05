package com.emotionaldiary.data.model

enum class Emotion(val displayKo: String, val key: String) {
    JOY("기쁨", "joy"),
    CALM("평온", "calm"),
    SADNESS("슬픔", "sadness"),
    ANXIETY("불안", "anxiety"),
    ANGER("분노", "anger"),
    NEUTRAL("중립", "neutral");

    companion object {
        fun fromKey(key: String): Emotion =
            entries.find { it.key.equals(key, ignoreCase = true) } ?: NEUTRAL
    }
}
