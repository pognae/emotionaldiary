# Emotional Diary — 디자인 / UX

감정을 **부드럽고 안전하게** 담는 톤을 목표로 합니다. 과한 장식보다 **읽기 쉬운 타이포·넉넉한 여백**을 우선합니다.

## 브랜드 톤

- **키워드**: 안전함, 공감, 고요, 따뜻한 블루·티얼  
- **플레이스홀더**: “적지 않아도 괜찮아요”, “음성으로만 남겨도 돼요”처럼 **강요하지 않는** 문장.

## 색상 (Compose `Color.kt`)

| 토큰 | HEX | 용도 |
|------|-----|------|
| DeepBlue | `#1E3A5F` | Primary, 앱 아이콘 배경과 통일 |
| MistBlue | `#E8F4FC` | 컨테이너·밝은 강조 |
| SoftTeal | `#4A9B9E` | Secondary |
| WarmSand | `#F5EFE6` | 라이트 테마 배경 |
| TextPrimary / TextMuted | `#1A2B3C` / `#5C6B7A` | 본문·보조 |

다크 모드는 시스템 설정을 따르며(`EmotionalDiaryTheme`), 배경·서피스만 어둡게 하고 **포인트 컬러는 MistBlue/SoftTeal**을 유지합니다.

## 타이포그래피

- Material 3 기본 `Typography` 사용.  
- 일기 본문: `bodyLarge`, 날짜·메타: `labelMedium`, 감정 라벨: `titleMedium`, AI 위로 카드 제목: `titleSmall`.

## 화면 구성

1. **홈 (`HomeScreen`)**  
   - 일기 목록 카드: 날짜 → 감정 한글 라벨 → 본문 3줄 말줄임.  
   - FAB `+` 로 새 일기.

2. **작성 (`ComposeEntryScreen`)**  
   - 큰 멀티라인 입력.  
   - 보조 액션: **음성(한국어)** → **사진 첨부**.  
   - 주 버튼: “저장하고 위로 받기” (저장 중 로딩).

3. **상세 (`DetailScreen`)**  
   - 상단: 날짜·감정·(있으면) 사진.  
   - **AI 위로** 카드: `primaryContainer` 배경으로 시각적 고정.  
   - **추천 명상**: 제목·설명·“듣기 링크 열기” (외부 브라우저).  
   - **SNS**: “캡션·해시태그 만들기” 후 “앱 선택해서 공유” (인스타/X 등 설치된 앱으로 `ACTION_SEND`).

## 접근성·권한

- 음성: `RECORD_AUDIO` 런타임 요청, 거부 시 안내 다이얼로그.  
- 공유 이미지: `FileProvider`로 읽기 권한 부여.

## 향후 디자인 과제 (선택)

- 명상을 **앱 내 재생**(ExoPlayer + 라이선스 명확한 스트림)으로 바꿀 경우 별도 재생 UI 정의.  
- 감정별 일러스트나 미세 애니메이션은 브랜드 확정 후 추가.
