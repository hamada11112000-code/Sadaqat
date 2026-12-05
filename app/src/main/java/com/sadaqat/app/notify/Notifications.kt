package com.sadaqat.app.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object Notifications {
    const val CHANNEL_ID = "recurring_reminders"
    const val GROUP_KEY = "sadaqat_recurring"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "تذكير التبرعات الدورية",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تنبيه بمواعيد التبرعات الدورية المستحقّة"
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }
}
