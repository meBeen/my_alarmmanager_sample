package com.example.my_alarmmanager_sample
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import java.util.Calendar

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "기기가 재부팅되었습니다. 알람을 다시 설정합니다.")

            // 저장된 알람 정보를 읽어와서 다시 설정
            val prefs = context.getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
            val alarmHour = prefs.getInt("alarm_hour", -1)
            val alarmMinute = prefs.getInt("alarm_minute", -1)

            if (alarmHour != -1 && alarmMinute != -1) {
                // 알람 재설정
                rescheduleAlarm(context, alarmHour, alarmMinute)
            }
        }
    }

    private fun rescheduleAlarm(context: Context, hour: Int, minute: Int) {
        // MainActivity의 setAlarm과 같은 로직
        // 여기서 알람을 다시 설정합니다
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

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
}