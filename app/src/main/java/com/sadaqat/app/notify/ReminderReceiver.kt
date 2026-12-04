package com.sadaqat.app.notify

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sadaqat.app.MainActivity
import com.sadaqat.app.R
import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.util.daysUntil
import com.sadaqat.app.util.formatMoney
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** يفحص الالتزامات المستحقّة ويُظهر إشعاراً لكلٍّ منها. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = SadaqatDatabase.getInstance(context)
                val active = db.recurringDao().getActiveOnce()
                val due = active.filter { daysUntil(it.nextDueDate) <= 0 }
                if (due.isNotEmpty()) postNotifications(context, due)
            } finally {
                pending.finish()
            }
        }
    }

    private fun postNotifications(context: Context, due: List<com.sadaqat.app.data.model.RecurringDonation>) {
        Notifications.ensureChannel(context)
        val mgr = NotificationManagerCompat.from(context)
        if (!canNotify(context)) return

        due.forEach { r ->
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                context, r.id.toInt(), openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // «تسجيل الدفع» يفتح شاشة اختيار المتبرع لخصم الدفعة من رصيده
            val payIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("pay_recurring_id", r.id)
            }
            val payPi = PendingIntent.getActivity(
                context, 20000 + r.id.toInt(), payIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val days = daysUntil(r.nextDueDate)
            val whenText = if (days < 0) "متأخّر ${-days} يوم" else "مستحق اليوم"

            val notif = NotificationCompat.Builder(context, Notifications.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("تبرع مستحق: ${r.name}")
                .setContentText("$whenText · ${formatMoney(r.amount)}")
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(payPi)
                .addAction(0, "تسجيل الدفع", payPi)
                .build()

            // الإذن مفحوص في canNotify أعلاه؛ نحمي أيضاً من سحب الإذن أثناء التشغيل
            try {
                mgr.notify(10000 + r.id.toInt(), notif)
            } catch (_: SecurityException) {
                // لا إذن إشعارات — نتجاهل بهدوء
            }
        }
    }

    private fun canNotify(context: Context): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
    }
}
