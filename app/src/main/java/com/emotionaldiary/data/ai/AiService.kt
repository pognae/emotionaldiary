package com.emotionaldiary.data.ai

interface AiService {
    suspend fun analyzeDiary(
        userText: String,
        localImagePath: String?,
    ): DiaryAiResult

    suspend fun generateSocialCopy(
        userText: String,
        emotionKey: String,
        localImagePath: String?,
    ): SocialAiResult
}
