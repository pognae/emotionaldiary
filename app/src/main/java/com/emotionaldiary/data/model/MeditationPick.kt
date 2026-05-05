package com.emotionaldiary.data.model

/**
 * 감정별 명상·ambient 스타일 추천(저작권 안내용 링크는 일반적으로 검색/스트리밍 서비스 연동 시 교체).
 */
data class MeditationPick(
    val title: String,
    val description: String,
    val listenUrl: String,
)

object MeditationCatalog {
    fun forEmotion(emotion: Emotion): MeditationPick = when (emotion) {
        Emotion.JOY -> MeditationPick(
            title = "밝은 호흡 명상",
            description = "가벼운 리듬과 호흡에 집중해 기쁨을 조용히 느껴보세요.",
            listenUrl = "https://www.youtube.com/results?search_query=joyful+breathing+meditation",
        )
        Emotion.CALM -> MeditationPick(
            title = "고요한 바디 스캔",
            description = "몸의 긴장을 내려놓고 안정감을 찾는 짧은 안내입니다.",
            listenUrl = "https://www.youtube.com/results?search_query=calm+body+scan+meditation",
        )
        Emotion.SADNESS -> MeditationPick(
            title = "자기 연민 명상",
            description = "슬픔을 부정하지 않고 스스로를 위로하는 시간입니다.",
            listenUrl = "https://www.youtube.com/results?search_query=self+compassion+meditation+korean",
        )
        Emotion.ANXIETY -> MeditationPick(
            title = "땅에 발 붙이기",
            description = "불안이 올라올 때 호흡과 감각으로 지금 이곳에 머무릅니다.",
            listenUrl = "https://www.youtube.com/results?search_query=grounding+meditation+anxiety",
        )
        Emotion.ANGER -> MeditationPick(
            title = "냉각 호흡",
            description = "급한 열기를 가라앉히고 마음의 속도를 늦춥니다.",
            listenUrl = "https://www.youtube.com/results?search_query=cool+down+breathing+meditation",
        )
        Emotion.NEUTRAL -> MeditationPick(
            title = "균형 잡힌 호흡",
            description = "특별한 목표 없이 호흡만 따라가며 하루를 정리합니다.",
            listenUrl = "https://www.youtube.com/results?search_query=balanced+breath+meditation",
        )
    }
}
