package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.components.EmptyState
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.formatShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(vm: AppViewModel, nav: NavController) {
    val expenses by vm.allExpenses.collectAsState()
    val donors by vm.donorsWithBalance.collectAsState()
    val donorMap = donors.associate { it.donor.id to it.donor }

    Scaffold(
        topBar = { SadaqatTopBar("المصروفات") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Screen.AddExpense.route) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("صرف جديد") }
            )
        }
    ) { padding ->
        if (expenses.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "لا توجد مصروفات",
                    subtitle = "سجّل أول عملية صرف ووزّعها على المتبرعين"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(expenses, key = { it.id }) { e ->
                    ExpenseCard(vm, e, donorMap)
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
internal fun ExpenseCard(
    vm: AppViewModel,
    expense: Expense,
    donorMap: Map<Long, com.sadaqat.app.data.model.Donor>
) {
    val shares by vm.sharesForExpense(expense.id).collectAsState(initial = emptyList())
    var showDelete by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(NegativeRed.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, tint = NegativeRed)
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(expense.title, style = MaterialTheme.typography.titleSmall)
                    Text(formatShortDate(expense.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    "− ${formatMoney(expense.amount, false)}",
                    color = NegativeRed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                }
            }

            if (expense.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(expense.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (shares.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Groups, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("المشاركون", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                shares.forEach { s ->
                    val donor = donorMap[s.donorId]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DonorAvatar(donor?.name ?: "؟", donorColor(donor?.colorIndex ?: 0), 28)
                        Spacer(Modifier.size(8.dp))
                        Text(donor?.name ?: "متبرع محذوف", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(formatMoney(s.amount, false), style = MaterialTheme.typography.titleSmall, color = donorColor(donor?.colorIndex ?: 0))
                    }
                }
            }
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف الصرف") },
            text = { Text("سيُحذف «${expense.title}» وتُعاد الأسهم إلى أرصدة المتبرعين.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteExpense(expense); showDelete = false }) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}
