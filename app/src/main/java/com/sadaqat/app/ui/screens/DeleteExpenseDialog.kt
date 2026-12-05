package com.sadaqat.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReplyAll
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney

/**
 * نافذة حذف صرف مع خيار إرجاع المبلغ لأرصدة المتبرعين:
 * إرجاع الكل، إرجاع جزئي (تحديد لكل متبرع)، أو حذف بدون إرجاع.
 */
@Composable
fun DeleteExpenseDialog(
    vm: AppViewModel,
    expense: Expense,
    shares: List<ExpenseShare>,
    donorMap: Map<Long, Donor>,
    onDismiss: () -> Unit,
    onActionDone: () -> Unit = {}
) {
    var partialMode by remember { mutableStateOf(false) }
    // المبلغ المُرجَع لكل سهم (نص) — الافتراضي كامل السهم
    val returned = remember {
        mutableStateMapOf<Long, String>().apply {
            shares.forEach { put(it.id, trimNum(it.amount)) }
        }
    }

    if (!partialMode) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("حذف «${expense.title}»") },
            text = {
                Column {
                    Text(
                        "هذا الصرف مخصوم من ${shares.size} متبرع. ماذا تريد أن تفعل بالمبلغ؟",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    OptionRow(
                        icon = Icons.AutoMirrored.Filled.ReplyAll,
                        color = PositiveGreen,
                        title = "إرجاع المبلغ بالكامل",
                        subtitle = "تُعاد الأسهم لأرصدة المتبرعين ويُحذف الصرف"
                    ) { vm.deleteExpense(expense); onActionDone(); onDismiss() }
                    Spacer(Modifier.height(8.dp))
                    OptionRow(
                        icon = Icons.Filled.Tune,
                        color = MaterialTheme.colorScheme.primary,
                        title = "إرجاع جزئي",
                        subtitle = "تحدّد كم يُرجَع لكل متبرع، والباقي يبقى مصروفاً"
                    ) { partialMode = true }
                    Spacer(Modifier.height(8.dp))
                    OptionRow(
                        icon = Icons.Filled.DeleteSweep,
                        color = NegativeRed,
                        title = "حذف بدون إرجاع",
                        subtitle = "يُخفى من القائمة ويبقى المبلغ مخصوماً (مصروف فعلي)"
                    ) { vm.archiveExpense(expense.id); onActionDone(); onDismiss() }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
        )
    } else {
        val totalReturn = shares.sumOf { (returned[it.id]?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, it.amount) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("إرجاع جزئي") },
            text = {
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        "حدّد المبلغ المُرجَع لكل متبرع (الباقي يبقى مصروفاً).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    shares.forEach { s ->
                        val donor = donorMap[s.donorId]
                        val retVal = (returned[s.id]?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, s.amount)
                        val over = (returned[s.id]?.toDoubleOrNull() ?: 0.0) > s.amount + 0.001
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DonorAvatar(donor?.name ?: "؟", donorColor(donor?.colorIndex ?: 0), 34)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(donor?.name ?: "متبرع", style = MaterialTheme.typography.titleSmall)
                                Text("نصيبه: ${formatMoney(s.amount)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedTextField(
                                value = returned[s.id] ?: "",
                                onValueChange = { v -> returned[s.id] = v.filter { it.isDigit() || it == '.' } },
                                label = { Text("يُرجَع") },
                                isError = over,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("إجمالي المُرجَع", style = MaterialTheme.typography.bodyMedium)
                            Text(formatMoney(totalReturn), style = MaterialTheme.typography.titleSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    // المتبقّي مخصوماً لكل سهم = نصيبه − المُرجَع
                    val keptByShareId = shares.associate { s ->
                        val ret = (returned[s.id]?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, s.amount)
                        s.id to (s.amount - ret)
                    }
                    vm.partialReturnExpense(expense.id, keptByShareId)
                    onActionDone()
                    onDismiss()
                }) { Text("تأكيد الإرجاع", color = PositiveGreen) }
            },
            dismissButton = { TextButton(onClick = { partialMode = false }) { Text("رجوع") } }
        )
    }
}

@Composable
private fun OptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.10f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = color)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun trimNum(v: Double): String =
    if (v % 1.0 == 0.0) v.toLong().toString() else (Math.round(v * 100) / 100.0).toString()
