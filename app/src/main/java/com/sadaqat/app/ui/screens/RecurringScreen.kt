package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.Frequency
import com.sadaqat.app.data.model.RecurringDonation
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.EmptyState
import com.sadaqat.app.ui.components.Pill
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.WarningAmber
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.formatShortDate
import com.sadaqat.app.util.daysUntil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringScreen(vm: AppViewModel, nav: NavController) {
    val items by vm.allRecurring.collectAsState()

    Scaffold(
        topBar = { SadaqatTopBar("التبرعات الدورية", onBack = { nav.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Screen.AddRecurring.route) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("التزام دوري") }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.Autorenew,
                    title = "لا توجد التزامات دورية",
                    subtitle = "سجّل تبرعاً يتكرر (أسبوعي/نصف شهري/شهري) لمؤسسة، وذكّرك بمواعيده"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 90.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { r ->
                    RecurringCard(
                        r,
                        onClick = { nav.navigate(Screen.RecurringDetail.create(r.id)) },
                        onPaid = { amt, notes, date -> vm.markRecurringPaid(r.id, amt, notes, date) }
                    )
                }
            }
        }
    }
}

@Composable
fun RecurringCard(
    r: RecurringDonation,
    onClick: () -> Unit,
    onPaid: (Double, String, Long) -> Unit
) {
    val color = donorColor(r.colorIndex)
    val days = daysUntil(r.nextDueDate)
    var showPaid by remember { mutableStateOf(false) }

    val (dueText, dueColor) = when {
        !r.active -> "موقوف" to MaterialTheme.colorScheme.onSurfaceVariant
        days < 0 -> "متأخّر ${-days} يوم" to NegativeRed
        days == 0 -> "مستحق اليوم" to NegativeRed
        days == 1 -> "غداً" to WarningAmber
        days <= 3 -> "خلال $days أيام" to WarningAmber
        else -> "باقي $days يوم" to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Autorenew, null, tint = color) }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${Frequency.label(r.frequency)} · ${formatShortDate(r.nextDueDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(formatMoney(r.amount), style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(dueText, dueColor.copy(alpha = 0.15f), textColor = dueColor)
                Spacer(Modifier.weight(1f))
                if (r.active) {
                    androidx.compose.material3.FilledTonalButton(onClick = { showPaid = true }) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("تم الدفع")
                    }
                }
            }
        }
    }

    if (showPaid) {
        MarkPaidDialog(
            defaultAmount = r.amount,
            onConfirm = { amt, notes, date -> onPaid(amt, notes, date); showPaid = false },
            onDismiss = { showPaid = false }
        )
    }
}

/** نافذة تسجيل دفعة دورية مع إمكانية تعديل القيمة والتاريخ. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkPaidDialog(
    defaultAmount: Double,
    onConfirm: (amount: Double, notes: String, date: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember {
        mutableStateOf(if (defaultAmount % 1.0 == 0.0) defaultAmount.toLong().toString() else defaultAmount.toString())
    }
    var notes by remember { mutableStateOf("") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val amt = amount.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل دفعة") },
        text = {
            Column {
                Text("عدّل قيمة الدفعة إن اختلفت عن المعتاد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { s -> amount = s.filter { it.isDigit() || it == '.' } },
                    label = { Text("المبلغ المدفوع") }, suffix = { Text("ج") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                DatePickerField("تاريخ الدفع", date) { date = it }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("ملاحظات (اختياري)") }, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(enabled = amt > 0, onClick = { onConfirm(amt, notes, date) }) { Text("تأكيد الدفع", color = PositiveGreen) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
