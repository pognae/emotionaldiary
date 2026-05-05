package com.emotionaldiary.data.ai

import android.util.Base64
import com.emotionaldiary.data.model.Emotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class OpenAiAiService(
    private val apiKey: String,
) : AiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    override suspend fun analyzeDiary(
        userText: String,
        localImagePath: String?,
    ): DiaryAiResult = withContext(Dispatchers.IO) {
        val system =
            "너는 공감형 심리 코치다. 반드시 JSON만 출력한다. 키: emotion(joy|calm|sadness|anxiety|anger|neutral), comfort(한국어 위로 2~4문장). 글과 사진 분위기를 함께 고려한다."
        val user = buildUserMessage(
            "아래는 사용자가 오늘을 기록한 글이다. 감정을 분류하고 따뜻하게 위로하라.\n\n" +
                userText.ifBlank { "(글 없음)" },
            localImagePath,
        )
        val raw = chatCompletion(system, user)
        val parsed = parseDiaryJson(raw)
        DiaryAiResult(
            emotion = Emotion.fromKey(parsed.optString("emotion", "neutral")),
            comfortMessage = parsed.optString("comfort").ifBlank { "오늘도 여기까지 온 당신을 응원해요." },
        )
    }

    override suspend fun generateSocialCopy(
        userText: String,
        emotionKey: String,
        localImagePath: String?,
    ): SocialAiResult = withContext(Dispatchers.IO) {
        val system =
            "너는 SNS 카피라이터다. 인스타그램·X(트위터)에 어울리는 짧은 문구와 해시태그를 쓴다. 반드시 JSON만 출력. 키: caption(한국어, 줄바꿈 가능), hashtags(공백으로 구분된 해시태그 문자열, # 포함)."
        val user = buildUserMessage(
            "감정 키: $emotionKey\n일기: ${userText.ifBlank { "(없음)" }}\n사진 분위기를 반영해 캡션과 해시태그를 제안하라.",
            localImagePath,
        )
        val raw = chatCompletion(system, user)
        val parsed = parseSocialJson(raw)
        SocialAiResult(
            caption = parsed.optString("caption").ifBlank { "오늘의 한 장." },
            hashtags = parsed.optString("hashtags").ifBlank { "#일상 #기록" },
        )
    }

    private fun buildUserMessage(userPrompt: String, localImagePath: String?): JSONObject {
        val parts = JSONArray()
        parts.put(JSONObject().put("type", "text").put("text", userPrompt))
        val path = localImagePath?.takeIf { it.isNotBlank() }
        if (path != null) {
            val file = File(path)
            if (file.exists() && file.length() < 6L * 1024 * 1024) {
                val bytes = file.readBytes()
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val mime = when {
                    path.lowercase().endsWith(".png") -> "image/png"
                    path.lowercase().endsWith(".webp") -> "image/webp"
                    else -> "image/jpeg"
                }
                val dataUrl = "data:$mime;base64,$b64"
                parts.put(
                    JSONObject().put("type", "image_url")
                        .put("image_url", JSONObject().put("url", dataUrl)),
                )
            }
        }
        return JSONObject().put("role", "user").put("content", parts)
    }

    private fun chatCompletion(system: String, userMessage: JSONObject): String {
        val messages = JSONArray()
        messages.put(JSONObject().put("role", "system").put("content", system))
        messages.put(userMessage)

        val body = JSONObject()
        body.put("model", "gpt-4o-mini")
        body.put("temperature", 0.7)
        body.put("messages", messages)

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonMedia))
            .build()

        client.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("OpenAI 오류: HTTP ${response.code} — ${payload.take(500)}")
            }
            val root = JSONObject(payload)
            val choice = root.getJSONArray("choices").getJSONObject(0)
            val message = choice.getJSONObject("message")
            return message.getString("content").trim()
        }
    }

    private fun parseDiaryJson(raw: String): JSONObject {
        val cleaned = stripMarkdownFence(raw)
        return try {
            JSONObject(cleaned)
        } catch (_: Exception) {
            JSONObject().apply {
                put("emotion", "neutral")
                put("comfort", cleaned.take(500))
            }
        }
    }

    private fun parseSocialJson(raw: String): JSONObject {
        val cleaned = stripMarkdownFence(raw)
        return try {
            JSONObject(cleaned)
        } catch (_: Exception) {
            JSONObject().apply {
                put("caption", cleaned.take(500))
                put("hashtags", "#일상 #기록")
            }
        }
    }

    private fun stripMarkdownFence(s: String): String {
        var t = s.trim()
        if (t.startsWith("```")) {
            t = t.removePrefix("```json").removePrefix("```").trim()
            if (t.endsWith("```")) {
                t = t.removeSuffix("```").trim()
            }
        }
        return t
    }
}
