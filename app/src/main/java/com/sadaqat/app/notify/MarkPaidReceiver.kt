package com.sadaqat.app.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.data.model.RecurringPayment
import com.sadaqat.app.util.nextDueDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** يسجّل دفعة بالمبلغ المعتاد ويقدّم الميعاد، عند ضغط «تم الدفع» من الإشعار. */
class MarkPaidReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_PAID) return
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id <= 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = SadaqatDatabase.getInstance(context)
                val dao = db.recurringDao()
                val r = dao.getByIdOnce(id) ?: return@launch
                dao.insertPayment(RecurringPayment(recurringId = id, amount = r.amount, notes = "من الإشعار"))
                dao.update(r.copy(nextDueDate = nextDueDate(r.nextDueDate, r.frequency)))
                NotificationManagerCompat.from(context).cancel(10000 + id.toInt())
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_PAID = "com.sadaqat.app.MARK_PAID"
        const val EXTRA_ID = "recurring_id"
    }
}
