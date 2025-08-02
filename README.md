# Flutter AlarmManager Sample

Android AlarmManager를 활용한 Flutter 백그라운드 알람 샘플 애플리케이션입니다.

## 📱 주요 기능

- **백그라운드 알람**: 앱이 백그라운드에 있거나 화면이 꺼져있어도 정확한 시간에 알람 실행
- **간편한 알람 설정**: 5초 후 알람을 쉽게 설정하고 취소 가능
- **부팅 후 복구**: 기기 재부팅 후 설정된 알람 자동 복구
- **화면 활성화**: 알람 발생 시 화면 자동 켜기 및 잠금 해제
- **오버레이 권한**: 다른 앱 위에 알람 표시를 위한 권한 관리

## 🛠 기술 스택

- **Flutter**: 크로스 플랫폼 앱 개발 프레임워크
- **Android AlarmManager**: 정확한 시간 기반 백그라운드 작업 스케줄링
- **MethodChannel**: Flutter와 Android 네이티브 코드 간 통신
- **BroadcastReceiver**: 시스템 이벤트 수신 (알람, 부팅 완료)

## 🏗 주요 파일 구조

```
lib/
├── main.dart                          # Flutter 메인 앱 코드

android/app/src/main/kotlin/com/example/my_alarmmanager_sample/
├── MainActivity.kt                    # 메인 액티비티 (MethodChannel 처리)
├── AlarmReceiver.kt                   # 알람 수신 및 앱 활성화
└── BootReceiver.kt                    # 부팅 후 알람 복구
```

## 🚀 설치 및 실행

### 사전 요구사항
- Flutter SDK (3.8.1 이상)
- Android Studio 또는 VS Code
- Android 기기 또는 에뮬레이터

### 설치 및 실행
```bash
# 저장소 클론
git clone https://github.com/meBeen/my_alarmmanager_sample.git
cd my_alarmmanager_sample

# 의존성 설치
flutter pub get

# 앱 실행
flutter run
```

## 📱 사용법

1. **앱 실행**: 앱을 실행하면 현재 시간이 표시됩니다
2. **권한 허용**: 최초 실행 시 오버레이 권한 요청 다이얼로그가 나타나면 허용해주세요
3. **알람 설정**: "5초 뒤 알람 설정" 버튼을 눌러 알람을 설정합니다
4. **백그라운드 테스트**: 홈 버튼을 눌러 앱을 백그라운드로 보내거나 화면을 끄고 대기합니다
5. **알람 확인**: 5초 후 알람이 울리며 앱이 자동으로 화면에 나타납니다
6. **알람 취소**: 필요시 "알람 취소" 버튼으로 설정된 알람을 취소할 수 있습니다

## ⚙️ 주요 구현 사항

### Android 권한 설정
```xml
<!-- android/app/src/main/AndroidManifest.xml -->
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
```

### AlarmManager 사용
- `setExactAndAllowWhileIdle()`: Android 6.0+ 배터리 최적화 상황에서도 정확한 알람 실행
- `RTC_WAKEUP`: 기기가 슬립 모드여도 알람 시간에 깨우기

### 부팅 후 복구
- `BOOT_COMPLETED` 브로드캐스트 수신
- SharedPreferences에 저장된 알람 정보로 재설정

## 🔧 개발 시 주의사항

1. **배터리 최적화**: Android 기기의 배터리 최적화 설정에서 앱을 제외해야 정상 동작
2. **권한 확인**: Android 12+ 에서는 `SCHEDULE_EXACT_ALARM` 권한 필요
3. **테스트 환경**: 실제 기기에서 테스트하는 것을 권장 (에뮬레이터에서는 일부 기능 제한)

## 📝 참고자료

- [Android AlarmManager 공식 문서](https://developer.android.com/reference/android/app/AlarmManager)
- [Flutter MethodChannel 가이드](https://docs.flutter.dev/development/platform-integration/platform-channels)
- [Android 배터리 최적화 가이드](https://developer.android.com/training/monitoring-device-state/doze-standby)

## 📄 라이선스

이 프로젝트는 학습 및 참고 목적으로 제작된 샘플 애플리케이션입니다.