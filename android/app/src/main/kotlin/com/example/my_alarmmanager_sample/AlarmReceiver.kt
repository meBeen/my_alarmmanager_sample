package com.example.my_alarmmanager_sample

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import io.flutter.plugin.common.MethodChannel

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "알람이 울렸습니다!")
        // 화면을 띄우는 Intent 생성
        val activityIntent = Intent(context, MainActivity::class.java).apply {
            // 새로운 태스크로 시작
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            // Flutter로 전달할 데이터
            putExtra("alarm_triggered", true)
            putExtra("trigger_time", System.currentTimeMillis())
        }

        // 액티비티 시작
        context.startActivity(activityIntent)
    }
}