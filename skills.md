# Emotional Diary — 프로젝트 스킬 / 규약

이 파일은 에이전트·개발자가 **항상 같은 방식으로** 이 저장소를 다루도록 정리한 참고 문서입니다. 기능을 추가·수정할 때 아래를 따르고, **작업이 끝나면 이 파일과 `README.md`, `design.md`에 변경 요약을 남깁니다.**

## 기술 스택

- **언어**: Kotlin  
- **UI**: Jetpack Compose, Material 3  
- **비동기**: Kotlin Coroutines, Flow, `StateFlow`  
- **로컬 DB**: Room (`DiaryEntity`, `DiaryDao`, `DiaryDatabase`)  
- **이미지**: Coil  
- **네트워크 (선택)**: OkHttp → OpenAI Chat Completions (`gpt-4o-mini`)  
- **권한**: `INTERNET`, `RECORD_AUDIO` (음성 인식)

## AI 동작 방식

- `local.properties`에 `OPENAI_API_KEY`가 있으면 `OpenAiAiService`가 호출됩니다.  
- 키가 비어 있으면 `MockAiService`로 **오프라인 휴리스틱** 위로·SNS 문구가 동작합니다.  
- 사진이 있으면 OpenAI 멀티모달(텍스트+`image_url` base64)로 분석합니다. 대용량 이미지는 6MB 미만만 전송합니다.

## 소스에서 건드릴 위치 (빠른 맵)

| 영역 | 경로 |
|------|------|
| 앱 진입 / 테마 | `MainActivity.kt`, `ui/theme/` |
| 화면·네비 | `ui/navigation/DiaryNavHost.kt`, `ui/home|compose|detail/` |
| 일기 저장·AI | `data/repository/DiaryRepository.kt`, `data/ai/` |
| Room | `data/local/` |
| 공유·파일 | `util/ShareHelper.kt`, `util/ImageStorage.kt`, `res/xml/file_paths.xml` |

## 작업 기록 규칙

1. **기능 추가/버그 수정** 시: `README.md`의 “변경 이력”에 날짜·한 줄 요약.  
2. **UI/톤앤매너 변경** 시: `design.md`의 색·타이포·화면 목록 갱신.  
3. **새 의존성·빌드 옵션** 시: `README.md` 설치/실행 절차가 여전히 맞는지 확인.

## 작업 이력 (요약)

| 날짜 | 내용 |
|------|------|
| 2026-05-05 | 초기 구현: 일기 작성(사진·음성), AI 위로·명상 링크, SNS 공유·AI 캡션, Room, 선택적 OpenAI 연동 |
