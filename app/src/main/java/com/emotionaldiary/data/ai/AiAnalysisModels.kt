package com.emotionaldiary.data.ai

import com.emotionaldiary.data.model.Emotion

data class DiaryAiResult(
    val emotion: Emotion,
    val comfortMessage: String,
)

data class SocialAiResult(
    val caption: String,
    val hashtags: String,
)
