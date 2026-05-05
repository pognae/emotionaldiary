# 감정 일기 (Emotional Diary)

사진·음성으로 하루를 남기면 **AI가 감정을 반영한 위로**를 건네고, **명상·ambient 스타일 듣기 링크**를 추천합니다. 저장된 사진은 **인스타그램·X(트위터) 등**으로 공유할 때, AI가 **캡션과 해시태그** 초안을 만들어 줍니다.

## 요구 사항

- Android Studio **Ladybug** 이상 권장 (AGP 8.7, Kotlin 2.0, Compose)  
- JDK **17**  
- 테스트 기기: **API 26+**

## 실행 방법

1. 저장소를 연 뒤 Gradle 동기화를 실행합니다.  
2. (선택) 프로젝트 루트 `local.properties`에 OpenAI 키를 넣습니다.

```properties
sdk.dir=C:\\Users\\YOU\\AppData\\Local\\Android\\Sdk
OPENAI_API_KEY=sk-...
```

키가 없으면 **Mock AI**로 동작합니다 (키워드 기반 감정 추정 + 고정 스타일 문구).

3. **Run** `app`.

## 주요 기능

| 기능 | 설명 |
|------|------|
| 일기 작성 | 텍스트, **한국어 음성 인식**, 갤러리 사진 |
| AI 분석 | 감정 라벨 + 위로 문장 (OpenAI 또는 Mock) |
| 명상 추천 | 감정별 제목·설명·검색/듣기 링크 (`MeditationCatalog`) |
| SNS | AI 캡션·해시태그 생성 후 시스템 공유 시트로 이미지+글 전달 |

## 프로젝트 구조 (요약)

- `app/src/main/java/com/emotionaldiary/` — UI, ViewModel, Repository, Room, AI  
- `data/ai/` — `MockAiService`, `OpenAiAiService`  
- `util/` — 이미지 내부 저장, 공유 Intent  

자세한 규약은 [`skills.md`](skills.md), 디자인은 [`design.md`](design.md)를 참고하세요.

## 변경 이력

| 날짜 | 내용 |
|------|------|
| 2026-05-05 | 초기 버전: Compose UI, Room, 선택적 OpenAI, 음성·사진 일기, SNS 공유 |

## 라이선스

프로젝트 루트에 라이선스 파일이 없으면 기본적으로 전용 사용으로 두었습니다. 공개 시 라이선스를 추가하세요.






주요 경로
구분	경로
앱 진입
app/src/main/java/com/emotionaldiary/MainActivity.kt
네비게이션
ui/navigation/DiaryNavHost.kt
AI
data/ai/MockAiService.kt, OpenAiAiService.kt
저장소
data/repository/DiaryRepository.kt






빌드 안내
현재 gradlew는 포함하지 않았습니다. Android Studio에서 프로젝트를 열면 Gradle이 동기화되며, 필요 시 Gradle wrapper가 생성됩니다. local.properties 예시는 README.md에 적어 두었습니다.

이후에 앱 내 음악 재생(ExoPlayer), 알림·위젯, 백엔드로 키 숨기기 같은 확장을 원하시면 범위만 알려 주시면 됩니다.