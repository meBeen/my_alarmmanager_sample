package com.example.my_alarmmanager_sample

import android.app.AlarmManager
import android.app.AlertDialog
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.util.Calendar
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.core.net.toUri

class MainActivity : FlutterActivity() {
    companion object {
        // 권한 요청 코드들
        private const val OVERLAY_PERMISSION_REQUEST = 1234
        private const val NOTIFICATION_PERMISSION_REQUEST = 1235
    }
    private val CHANNEL = "com.my_alarmmanager_sample/alarm"
    private lateinit var methodChannel: MethodChannel

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        checkOverlayPermission()
        // Android O_MR1 (API 27) 이상
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            // 키가드 해제도 필요하다면
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            // 구버전용 window 플래그
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        methodChannel = MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            CHANNEL
        )
        methodChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "setAlarm" -> {
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.SECOND, 5)
                    val hour = calendar.get(Calendar.HOUR_OF_DAY)
                    val minute = calendar.get(Calendar.MINUTE)
                    val second = calendar.get(Calendar.SECOND)
                    setAlarm(hour, minute, second)
                    result.success(true)
                }

                "cancelAlarm" -> {
                    cancelAlarm()
                    result.success(true)
                }

                else -> result.notImplemented()
            }
        }
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        handleAlarmIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleAlarmIntent(intent)
    }//aaa

    private fun handleAlarmIntent(intent: Intent) {
        if (intent.getBooleanExtra("alarm_triggered", false)) {
            // trigger_time 값 읽기
            val triggerTime = intent.getLongExtra("trigger_time", System.currentTimeMillis())
            
            // Flutter로 알람 트리거 메시지와 시간 정보 전송
            val data = mapOf(
                "trigger_time" to triggerTime,
                "message" to "알람이 울렸습니다!"
            )
            
            if (::methodChannel.isInitialized) {
                methodChannel.invokeMethod("alarmTriggered", data)
                Log.d("MainActivity", "알람 트리거 메시지를 Flutter로 전송했습니다. trigger_time: $triggerTime")
            }
        }
    }

    private fun setAlarm(hour: Int, minute: Int, second: Int) {
        Log.d("MainActivity", "setAlarm 실행!!!=============================")
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,   // Context: 현재 MainActivity
            0,      // Request Code: 고유 식별자 (0번)
            intent, // Intent: AlarmReceiver로 향하는 Intent
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 알람 시간 설정
        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)

            // 만약 설정한 시간이 이미 지났다면 다음 날로 설정
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        // 정확한 알람 설정 (Android 12 이상에서는 권한 필요)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAlarm() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        //MainActivity에서 AlarmReceiver로 향하는 Intent를 생성
        //PendingIntent: 미래에 실행될 작업을 예약하는 객체
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,   // Context: 현재 MainActivity
            0,      // Request Code: 고유 식별자 (0번)
            intent, // Intent: AlarmReceiver로 향하는 Intent
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE // 플래그
        )
        alarmManager.cancel(pendingIntent)
    }
    // MainActivity.kt
    private fun checkOverlayPermission() {
        //현재 SDK 버전이 23(마시멜로우) 이상일 때
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // 앱의 오버레이 권한이 허용되어 있는지 확인
            if (!Settings.canDrawOverlays(this)) {
                // 권한 요청 다이얼로그
                AlertDialog.Builder(this)
                    .setTitle("권한 필요")
                    .setMessage("알람을 다른 앱 위에 표시하기 위해 권한이 필요합니다.")
                    .setPositiveButton("설정으로 이동") { _, _ ->
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:$packageName".toUri()
                        )
                        startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST)
                    }
                    .setNegativeButton("취소", null)
                    .show()
            }
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // 요청 코드로 어떤 권한 요청이었는지 구분
        when (requestCode) {
            OVERLAY_PERMISSION_REQUEST -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (Settings.canDrawOverlays(this)) {
                        Toast.makeText(this, "오버레이 권한이 허용되었습니다", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "오버레이 권한이 거부되었습니다", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            NOTIFICATION_PERMISSION_REQUEST -> {
                // 다른 권한 처리
            }
        }
    }
}