# EngWordMobileApp

오프라인 영어 단어 학습용 Android 앱입니다. 주차별 ZIP 패키지를 기기에 복사하면 메인 화면에서 자동으로 인식하고 `단어장`/`테스트` 모드로 학습할 수 있습니다.

## 주요 기능
- 완전 오프라인 동작 (네트워크 호출 없음)
- `getExternalFilesDir("weeks")` 폴더에서 `*_week.zip` 자동 스캔
- ZIP을 캐시에 자동 추출 (`cacheDir/weeks/{weekId}`)
- ZIP의 수정 시각 변경 감지 시 재추출
- 단어장
  - 시작 시 1회 랜덤 셔플 (고정 순서)
  - 이미지(상단 75% 크롭) ↔ 텍스트 전환 탭
  - 이전/다음, 진행률 표시, 완료 후 Retry/Main Menu
- 테스트
  - 시작 시 1회 랜덤 셔플 (고정 순서)
  - 이미지 상단 75% 크롭 고정 표시
  - 힌트: 첫 글자 + 밑줄 + 글자 수
  - 철자(+1), 뜻(+1) 부분 점수
  - 결과 요약/오답 리스트/Retry/Main Menu

## ZIP 배치 경로
디바이스 경로 (예시):

`/Android/data/com.example.engwordmobileapp/files/weeks/`

여기에 `YYYY-MM-DD_week.zip` 파일을 복사합니다.

예:
- `2026-02-23_week.zip`
- `2026-03-02_week.zip`

## ZIP 구조
```text
YYYY-MM-DD_week.zip
├── manifest.json
└── images/
    ├── 001.webp
    ├── 002.webp
    └── ...
```

`manifest.json` 예시:

```json
{
  "weekId": "2026-02-23_week",
  "createdAt": "2026-02-20T12:00:00Z",
  "items": [
    {
      "id": "001",
      "word": "apple",
      "pos": "n.",
      "meaning": "사과",
      "example": "I ate an apple.",
      "image": "images/001.webp"
    }
  ]
}
```

## 빌드 방법
1. Android Studio로 프로젝트를 엽니다.
2. Gradle Sync 완료 후 `Build > Build APK(s)` 실행
3. 또는 CLI에서:
   ```bash
   gradle assembleDebug
   ```
4. 결과 APK:
   - `app/build/outputs/apk/debug/app-debug.apk`

## 실행 전 준비
1. 앱 설치 후 1회 실행 (앱 전용 external files 폴더 생성)
2. PC에서 주차 ZIP을 `.../files/weeks/` 경로에 복사
3. 앱 재실행 또는 메인 화면으로 복귀하여 목록 갱신

## 기술 스택
- Kotlin
- XML Views
- RecyclerView
- Gson
- ZipInputStream
- BitmapFactory (WebP 디코딩)
