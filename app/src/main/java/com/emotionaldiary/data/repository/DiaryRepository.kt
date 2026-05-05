package com.emotionaldiary.data.repository

import android.app.Application
import com.emotionaldiary.BuildConfig
import com.emotionaldiary.data.ai.AiService
import com.emotionaldiary.data.ai.MockAiService
import com.emotionaldiary.data.ai.OpenAiAiService
import com.emotionaldiary.data.local.DiaryDao
import com.emotionaldiary.data.local.DiaryEntity
import com.emotionaldiary.data.model.MeditationCatalog
import com.emotionaldiary.util.ImageStorage
import kotlinx.coroutines.flow.Flow

class DiaryRepository(
    private val app: Application,
    private val dao: DiaryDao,
) {

    private val ai: AiService =
        if (BuildConfig.OPENAI_API_KEY.isNotBlank()) {
            OpenAiAiService(BuildConfig.OPENAI_API_KEY)
        } else {
            MockAiService()
        }

    fun observeEntries(): Flow<List<DiaryEntity>> = dao.observeAll()

    suspend fun getEntry(id: String): DiaryEntity? = dao.getById(id)

    suspend fun saveDiary(
        userText: String,
        imageUri: android.net.Uri?,
    ): Result<String> = runCatching {
        val id = ImageStorage.newEntryId()
        val imagePath = ImageStorage.copyToInternalDir(app, imageUri, id)
        val aiResult = ai.analyzeDiary(userText.trim(), imagePath)
        val meditation = MeditationCatalog.forEmotion(aiResult.emotion)
        val entity = DiaryEntity(
            id = id,
            createdAtMillis = System.currentTimeMillis(),
            userText = userText.trim(),
            localImagePath = imagePath,
            emotionKey = aiResult.emotion.key,
            comfortMessage = aiResult.comfortMessage,
            meditationTitle = meditation.title,
            meditationNote = meditation.description,
            meditationUrl = meditation.listenUrl,
            snsCaption = null,
            snsHashtags = null,
        )
        dao.upsert(entity)
        id
    }

    /**
     * SNS용 캡션·해시태그 생성 후 엔티티에 저장한다.
     */
    suspend fun refreshSocialCopy(entryId: String): Result<DiaryEntity> = runCatching {
        val current = dao.getById(entryId) ?: error("일기를 찾을 수 없습니다.")
        val social = ai.generateSocialCopy(
            userText = current.userText,
            emotionKey = current.emotionKey,
            localImagePath = current.localImagePath,
        )
        val updated = current.copy(
            snsCaption = social.caption,
            snsHashtags = social.hashtags,
        )
        dao.update(updated)
        updated
    }
}
