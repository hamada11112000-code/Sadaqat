package com.sadaqat.app.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * يضبط تنبيهاً يومياً (تقريبياً) الساعة 9 صباحاً يفحص الالتزامات
 * الدورية المستحقّة ويُظهر إشعاراً لكل منها.
 */
object ReminderScheduler {
    private const val REQUEST_CODE = 7001
    const val ACTION_DAILY_CHECK = "com.sadaqat.app.DAILY_CHECK"

    fun ensureDailyAlarm(context: Context) {
        Notifications.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_DAILY_CHECK }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pi = PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)

        // أول موعد: الساعة 9 صباحاً القادمة
        val first = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

        // تنبيه متكرّر يومي (غير دقيق لتفادي أذونات الإنذار الدقيق)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            first,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }
}
