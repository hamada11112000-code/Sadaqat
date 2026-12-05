package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.WarningAmber
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(vm: AppViewModel, nav: NavController, recurringId: Long = 0L) {
    val isRecurringPay = recurringId != 0L
    val donors by vm.donorsWithBalance.collectAsState()

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var prefilled by remember { mutableStateOf(!isRecurringPay) }

    // عند دفع التزام دوري: نملأ الاسم والمبلغ تلقائياً من الالتزام
    androidx.compose.runtime.LaunchedEffect(recurringId) {
        if (isRecurringPay && !prefilled) {
            vm.recurringNameAndAmount(recurringId)?.let { (name, amt) ->
                title = name
                amountText = if (amt % 1.0 == 0.0) amt.toLong().toString() else amt.toString()
            }
            prefilled = true
        }
    }

    // الأشخاص المختارون ومبلغ كل واحد (نص)
    val selected = remember { mutableStateMapOf<Long, Boolean>() }
    val shares = remember { mutableStateMapOf<Long, String>() }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val selectedIds = selected.filterValues { it }.keys
    val sharesSum = selectedIds.sumOf { shares[it]?.toDoubleOrNull() ?: 0.0 }
    val remaining = amount - sharesSum
    val balanced = amount > 0 && abs(remaining) < 0.01 && selectedIds.isNotEmpty()

    fun distributeEqually() {
        if (amount <= 0 || selectedIds.isEmpty()) return
        val n = selectedIds.size
        val base = (amount / n)
        // تقريب لمنزلتين وتصحيح الفرق على أول شخص
        val rounded = selectedIds.associateWith { (Math.round(base * 100) / 100.0) }
        val diff = amount - rounded.values.sum()
        selectedIds.forEachIndexed { i, id ->
            val v = rounded[id]!! + if (i == 0) diff else 0.0
            shares[id] = trimNum(v)
        }
    }

    Scaffold(
        topBar = { SadaqatTopBar(if (isRecurringPay) "تسجيل دفعة دورية" else "صرف جديد", onBack = { nav.popBackStack() }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isRecurringPay) "اسم الالتزام" else "بند الصرف (مثال: ميكروفون مسجد)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { s -> amountText = s.filter { it.isDigit() || it == '.' } },
                    label = { Text("إجمالي المبلغ") },
                    suffix = { Text("ج") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { DatePickerField("تاريخ الصرف", date) { date = it } }
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات (اختياري)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("من يشارك في الصرف؟", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { distributeEqually() },
                        enabled = amount > 0 && selectedIds.isNotEmpty()
                    ) { Text("توزيع بالتساوي") }
                }
            }

            if (donors.isEmpty()) {
                item {
                    Text(
                        "أضف متبرعين أولاً لتوزيع الصرف عليهم.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            items(donors, key = { it.donor.id }) { d ->
                val id = d.donor.id
                val isSel = selected[id] == true
                val shareText = shares[id] ?: ""
                val shareVal = shareText.toDoubleOrNull() ?: 0.0
                val overBalance = shareVal > d.balance + 0.001
                ExpenseDonorRow(
                    name = d.donor.name,
                    colorIndex = d.donor.colorIndex,
                    balance = d.balance,
                    selected = isSel,
                    shareText = shareText,
                    overBalance = overBalance,
                    onToggle = {
                        selected[id] = !isSel
                        if (isSel) shares.remove(id)
                    },
                    onShareChange = { s -> shares[id] = s.filter { it.isDigit() || it == '.' } }
                )
            }

            // ملخّص التوزيع
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        SummaryLine("إجمالي المبلغ", formatMoney(amount, false))
                        SummaryLine("مجموع الأسهم", formatMoney(sharesSum, false))
                        val (txt, col) = when {
                            amount <= 0 -> "أدخل المبلغ" to MaterialTheme.colorScheme.onSurfaceVariant
                            abs(remaining) < 0.01 -> "متوازن ✓" to PositiveGreen
                            remaining > 0 -> "متبقٍّ ${formatMoney(remaining, false)}" to WarningAmber
                            else -> "زائد ${formatMoney(-remaining, false)}" to NegativeRed
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(txt, color = col, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                // لو خانة البند فاضية نستخدم الملاحظات كبند (راحة للمستخدم)
                val effectiveTitle = title.trim().ifBlank { notes.trim() }
                val canSave = balanced && effectiveTitle.isNotBlank()
                // سبب تعطيل الزر (لتوضيح الناقص للمستخدم)
                val reason = when {
                    effectiveTitle.isBlank() -> "اكتب بند الصرف أولاً (مثل: ميكروفون مسجد)"
                    amount <= 0 -> "أدخل إجمالي المبلغ"
                    selectedIds.isEmpty() -> "اختر مَن يشارك في الصرف"
                    remaining > 0.01 -> "باقي ${formatMoney(remaining)} — وزّعه على المشاركين أو اضغط «توزيع بالتساوي»"
                    remaining < -0.01 -> "مجموع الأسهم أكبر من المبلغ بـ ${formatMoney(-remaining)}"
                    else -> null
                }
                if (!canSave && reason != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarningAmber.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Text(
                            reason,
                            color = WarningAmber,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        val map = selectedIds.associateWith { (shares[it]?.toDoubleOrNull() ?: 0.0) }
                            .filterValues { it > 0 }
                        if (isRecurringPay) vm.payRecurring(recurringId, amount, notes, date, map)
                        else vm.addExpense(effectiveTitle, amount, notes, date, map)
                        nav.popBackStack()
                    },
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.Check, null)
                    Spacer(Modifier.size(8.dp))
                    Text(if (isRecurringPay) "تسجيل الدفع وخصمه من الأرصدة" else "تسجيل الصرف")
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ExpenseDonorRow(
    name: String,
    colorIndex: Int,
    balance: Double,
    selected: Boolean,
    shareText: String,
    overBalance: Boolean,
    onToggle: () -> Unit,
    onShareChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Checkbox(checked = selected, onCheckedChange = { onToggle() })
                DonorAvatar(name, donorColor(colorIndex), 40)
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "الرصيد: ${formatMoney(balance, false)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shareText,
                    onValueChange = onShareChange,
                    label = { Text("نصيبه من الصرف") },
                    suffix = { Text("ج") },
                    isError = overBalance,
                    supportingText = if (overBalance) {
                        { Text("أكبر من رصيده المتاح", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

private fun trimNum(v: Double): String =
    if (v % 1.0 == 0.0) v.toLong().toString() else (Math.round(v * 100) / 100.0).toString()
