package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.Frequency
import com.sadaqat.app.data.model.RecurringPayment
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.formatDate
import com.sadaqat.app.util.formatShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringDetailScreen(vm: AppViewModel, nav: NavController, id: Long) {
    val item by vm.recurring(id).collectAsState(initial = null)
    val payments by vm.recurringPayments(id).collectAsState(initial = emptyList())
    val totalPaid by vm.recurringTotalPaid(id).collectAsState(initial = 0.0)
    val donors by vm.donorsWithBalance.collectAsState()
    val donorMap = donors.associate { it.donor.id to it.donor }

    var showDelete by remember { mutableStateOf(false) }

    val r = item
    val color = if (r != null) donorColor(r.colorIndex) else MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            SadaqatTopBar(
                title = r?.name ?: "التزام دوري",
                onBack = { nav.popBackStack() },
                actions = {
                    IconButton(onClick = { nav.navigate(Screen.EditRecurring.create(id)) }) {
                        Icon(Icons.Filled.Edit, "تعديل", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (r != null) {
                item {
                    Surface(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.72f)))).padding(20.dp)) {
                            Text(Frequency.label(r.frequency), color = Color.White.copy(0.85f), style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(formatMoney(r.amount), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 40.sp, maxLines = 1, softWrap = false)
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(0.18f)).padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column { Text("الميعاد القادم", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall); Text(formatShortDate(r.nextDueDate), color = Color.White, style = MaterialTheme.typography.titleMedium) }
                                Column(horizontalAlignment = Alignment.End) { Text("إجمالي المدفوع", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall); Text(formatMoney(totalPaid, false), color = Color.White, style = MaterialTheme.typography.titleMedium) }
                            }
                        }
                    }
                }
                if (r.notes.isNotBlank()) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("ملاحظات", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(r.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                if (r.active) {
                    item {
                        Button(onClick = { nav.navigate(Screen.PayRecurring.create(id)) }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Icon(Icons.Filled.CheckCircle, null); Spacer(Modifier.size(8.dp)); Text("تسجيل دفعة (خصم من الأرصدة)")
                        }
                    }
                }
            }

            item { Text("سجل الدفعات", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp)) }

            if (payments.isEmpty()) {
                item {
                    Text("لا توجد دفعات مسجّلة بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(4.dp))
                }
            } else {
                items(payments, key = { it.id }) { p -> PaymentRow(vm, p, donorMap) { vm.deleteRecurringPayment(p) } }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showDelete && r != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف الالتزام") },
            text = { Text("سيُحذف «${r.name}» وكل سجل دفعاته.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteRecurring(r); showDelete = false; nav.popBackStack() }) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun PaymentRow(
    vm: AppViewModel,
    p: RecurringPayment,
    donorMap: Map<Long, com.sadaqat.app.data.model.Donor>,
    onDelete: () -> Unit
) {
    var confirm by remember { mutableStateOf(false) }
    // عند وجود صرف مرتبط، نُحمّله مع أسهمه لعرض خيارات الإرجاع
    var linkedExpense by remember { mutableStateOf<com.sadaqat.app.data.model.Expense?>(null) }
    var linkedShares by remember { mutableStateOf<List<com.sadaqat.app.data.model.ExpenseShare>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(PositiveGreen.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.CheckCircle, null, tint = PositiveGreen, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(formatMoney(p.amount), style = MaterialTheme.typography.titleSmall)
                Text(formatDate(p.date) + if (p.notes.isNotBlank()) " · ${p.notes}" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { confirm = true }) {
                Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }

    // لو في صرف مرتبط، نحمّله عند بدء الحذف
    androidx.compose.runtime.LaunchedEffect(confirm) {
        if (confirm && p.expenseId > 0 && linkedExpense == null && !loading) {
            loading = true
            linkedExpense = vm.getExpenseOnce(p.expenseId)
            linkedShares = vm.getSharesOnceForExpense(p.expenseId)
            loading = false
        }
    }

    if (confirm) {
        val exp = linkedExpense
        if (p.expenseId > 0 && exp != null) {
            // نفس خيارات حذف الصرف + حذف سجل الدفعة
            DeleteExpenseDialog(
                vm = vm,
                expense = exp,
                shares = linkedShares,
                donorMap = donorMap,
                onDismiss = { confirm = false },
                onActionDone = { onDelete() }
            )
        } else if (p.expenseId <= 0) {
            // دفعة قديمة بدون ربط
            AlertDialog(
                onDismissRequest = { confirm = false },
                title = { Text("حذف الدفعة") },
                text = { Text("سيُحذف سجل هذه الدفعة فقط.") },
                confirmButton = { TextButton(onClick = { onDelete(); confirm = false }) { Text("حذف", color = MaterialTheme.colorScheme.error) } },
                dismissButton = { TextButton(onClick = { confirm = false }) { Text("إلغاء") } }
            )
        }
    }
}
