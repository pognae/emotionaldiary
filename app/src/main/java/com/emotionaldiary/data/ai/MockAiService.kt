package com.emotionaldiary.data.ai

import com.emotionaldiary.data.model.Emotion

/**
 * API 키가 없을 때 동작하는 오프라인 휴리스틱 + 고정 문구.
 */
class MockAiService : AiService {

    override suspend fun analyzeDiary(userText: String, localImagePath: String?): DiaryAiResult {
        val text = userText.lowercase()
        val emotion = guessEmotion(text)
        val comfort = buildComfort(emotion, userText)
        return DiaryAiResult(emotion = emotion, comfortMessage = comfort)
    }

    override suspend fun generateSocialCopy(
        userText: String,
        emotionKey: String,
        localImagePath: String?,
    ): SocialAiResult {
        val emotion = Emotion.fromKey(emotionKey)
        val caption = buildCaption(emotion, userText)
        val tags = buildHashtags(emotion)
        return SocialAiResult(caption = caption, hashtags = tags)
    }

    private fun guessEmotion(text: String): Emotion {
        val sad = listOf("슬프", "우울", "눈물", "힘들", "외로", "허전")
        val anxious = listOf("불안", "초조", "걱정", "두려", "긴장")
        val angry = listOf("화", "짜증", "열받", "분노", "억울")
        val joy = listOf("행복", "기쁘", "좋았", "설렘", "웃", "감사")
        val calm = listOf("평온", "차분", "고요", "편안")
        return when {
            sad.any { text.contains(it) } -> Emotion.SADNESS
            anxious.any { text.contains(it) } -> Emotion.ANXIETY
            angry.any { text.contains(it) } -> Emotion.ANGER
            joy.any { text.contains(it) } -> Emotion.JOY
            calm.any { text.contains(it) } -> Emotion.CALM
            else -> Emotion.NEUTRAL
        }
    }

    private fun buildComfort(emotion: Emotion, original: String): String {
        val tail = if (original.isBlank()) "오늘의 기록" else "말해준 하루"
        return when (emotion) {
            Emotion.JOY ->
                "$tail 덕분에 따뜻한 기운이 전해졌어요. 그 순간을 소중히 간직해도 좋아요."
            Emotion.CALM ->
                "지금의 여유로운 호흡이 당신을 지키고 있어요. 천천히, 오늘도 잘 버텼어요."
            Emotion.SADNESS ->
                "슬픔은 억지로 지우지 않아도 돼요. 당신의 감정은 충분히 이유가 있어요. 여기 함께 있을게요."
            Emotion.ANXIETY ->
                "불안이 커질 땐 호흡 세 번만 맞춰볼까요? 지금 이 순간, 당신은 안전할 수 있어요."
            Emotion.ANGER ->
                "화가 난 건 당연할 수 있어요. 감정을 눌러담지 말고, 천천히 이름 붙여줘도 돼요."
            Emotion.NEUTRAL ->
                "무난한 하루도 의미 있어요. 작은 변화 하나에 마음을 두어도 좋아요."
        }
    }

    private fun buildCaption(emotion: Emotion, userText: String): String {
        val snippet = userText.trim().take(80).let { if (it.length < userText.length) "$it…" else it }
        val mood = when (emotion) {
            Emotion.JOY -> "오늘은 마음이 조금 더 가벼운 날."
            Emotion.CALM -> "조용히 숨 고르기 좋은 하루."
            Emotion.SADNESS -> "무거운 마음도 괜찮다고, 스스로에게 말해준 날."
            Emotion.ANXIETY -> "조금은 불안해도, 발 아래 땅은 단단했던 하루."
            Emotion.ANGER -> "감정을 숨기지 않고 마주한 하루의 기록."
            Emotion.NEUTRAL -> "평범한 하루의 작은 순간."
        }
        return if (snippet.isBlank()) mood else "$mood\n\n「$snippet」"
    }

    private fun buildHashtags(emotion: Emotion): String {
        val base = listOf("#감정일기", "#일상기록", "#selfcare", "#mindfulness")
        val extra = when (emotion) {
            Emotion.JOY -> listOf("#오늘의기쁨", "#gratitude")
            Emotion.CALM -> listOf("#평온", "#rest")
            Emotion.SADNESS -> listOf("#위로", "#healing")
            Emotion.ANXIETY -> listOf("#불안케어", "#breath")
            Emotion.ANGER -> listOf("#감정케어", "#emotion")
            Emotion.NEUTRAL -> listOf("#daily", "#routine")
        }
        return (base + extra).joinToString(" ")
    }
}
