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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.LedgerEntry
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.util.PdfExporter
import com.sadaqat.app.util.sharePdf
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.formatShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDetailScreen(vm: AppViewModel, nav: NavController, donorId: Long) {
    val donorState by vm.donorWithBalance(donorId).collectAsState(initial = null)
    val ledger by vm.ledgerForDonor(donorId).collectAsState(initial = emptyList())
    var showDelete by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val dwb = donorState
    val color = if (dwb != null) donorColor(dwb.donor.colorIndex) else MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            SadaqatTopBar(
                title = dwb?.donor?.name ?: "كشف الحساب",
                onBack = { nav.popBackStack() },
                actions = {
                    IconButton(onClick = {
                        val d = dwb
                        if (d != null) {
                            val file = PdfExporter.exportDonorStatement(
                                context, d.donor.name, d.totalDonated, d.totalSpent, d.balance, ledger
                            )
                            sharePdf(context, file, "كشف حساب ${d.donor.name}")
                        }
                    }) {
                        Icon(Icons.Filled.Share, "مشاركة PDF", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { nav.navigate(Screen.EditDonor.create(donorId)) }) {
                        Icon(Icons.Filled.Edit, "تعديل", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Screen.AddDonation.create(donorId)) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("إضافة تبرع") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (dwb != null) {
                item {
                    LedgerHeaderCard(
                        name = dwb.donor.name,
                        colorIndex = dwb.donor.colorIndex,
                        donated = dwb.totalDonated,
                        spent = dwb.totalSpent,
                        balance = dwb.balance
                    )
                }
                if (dwb.donor.notes.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("ملاحظات", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(dwb.donor.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "كشف الحساب",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            if (ledger.isEmpty()) {
                item {
                    Text(
                        "لا توجد حركات بعد. أضف تبرعاً ليبدأ الكشف.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                items(ledger) { entry ->
                    LedgerRow(
                        entry,
                        onDeleteDonation = { vm.deleteDonationById(entry.refId) },
                        onEditDonation = { nav.navigate(Screen.EditDonation.create(donorId, entry.refId)) }
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showDelete && dwb != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف المتبرع") },
            text = { Text("سيُحذف «${dwb.donor.name}» وكل تبرعاته ومشاركاته في الصرف. لا يمكن التراجع.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteDonor(dwb.donor)
                    showDelete = false
                    nav.popBackStack()
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun LedgerHeaderCard(
    name: String,
    colorIndex: Int,
    donated: Double,
    spent: Double,
    balance: Double
) {
    val color = donorColor(colorIndex)
    Surface(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.75f))))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DonorAvatar(name, Color.White.copy(alpha = 0.25f), 52)
                Column {
                    Text(name, color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text("الرصيد الحالي", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(formatMoney(balance), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 44.sp, maxLines = 1, softWrap = false)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column { Text("إجمالي التبرع", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall); Text(formatMoney(donated, false), color = Color.White, style = MaterialTheme.typography.titleMedium) }
                Column(horizontalAlignment = Alignment.End) { Text("إجمالي المصروف", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall); Text(formatMoney(spent, false), color = Color.White, style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

@Composable
private fun LedgerRow(entry: LedgerEntry, onDeleteDonation: () -> Unit, onEditDonation: () -> Unit) {
    val isDonation = entry.type == "donation"
    val color = if (isDonation) PositiveGreen else NegativeRed
    var showDelete by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isDonation) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    null, tint = color, modifier = Modifier.size(22.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (isDonation) "تبرع" else entry.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    buildString {
                        append(formatShortDate(entry.date))
                        if (isDonation && entry.method.isNotBlank()) append(" · ${entry.method}")
                        if (entry.notes.isNotBlank()) append(" · ${entry.notes}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                (if (isDonation) "+ " else "− ") + formatMoney(entry.amount, false),
                color = color,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            // تعديل/حذف تبرع مفرد فقط (المصروف يُدار من شاشة المصروفات لأنه يخص عدّة أشخاص)
            if (isDonation) {
                IconButton(onClick = onEditDonation) {
                    Icon(Icons.Filled.Edit, "تعديل التبرع", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Filled.Delete, "حذف التبرع", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف التبرع") },
            text = { Text("سيُحذف هذا التبرع بقيمة ${formatMoney(entry.amount)} من كشف الحساب.") },
            confirmButton = {
                TextButton(onClick = { onDeleteDonation(); showDelete = false }) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}
