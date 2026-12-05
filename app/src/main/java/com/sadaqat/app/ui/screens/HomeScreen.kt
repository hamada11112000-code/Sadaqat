package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.DonorWithBalance
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.components.SectionHeader
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.LocalGradient
import com.sadaqat.app.ui.theme.NegativeRed
import com.sadaqat.app.ui.theme.WarningAmber
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.daysUntil
import com.sadaqat.app.util.formatMoney

@Composable
fun HomeScreen(vm: AppViewModel, nav: NavController) {
    val balance by vm.availableBalance.collectAsState()
    val totalDonations by vm.totalDonations.collectAsState()
    val totalExpenses by vm.totalExpenses.collectAsState()
    val donors by vm.donorsWithBalance.collectAsState()
    val recurring by vm.allRecurring.collectAsState()
    val gradient = LocalGradient.current

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // الترويسة
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("صدقات", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "إدارة التبرعات والصرف",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { nav.navigate(Screen.Settings.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Settings, "الإعدادات", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // بطاقة الرصيد المتدرّجة
        item {
            BalanceCard(
                balance = balance,
                totalDonations = totalDonations,
                totalExpenses = totalExpenses,
                donorCount = donors.size,
                gradient = gradient
            )
        }

        // أزرار سريعة
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionButton(
                    text = "صرف جديد",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    primary = true,
                    gradient = gradient,
                    modifier = Modifier.weight(1f)
                ) { nav.navigate(Screen.AddExpense.route) }
                ActionButton(
                    text = "إضافة متبرع",
                    icon = Icons.Filled.PersonAdd,
                    primary = false,
                    gradient = gradient,
                    modifier = Modifier.weight(1f)
                ) { nav.navigate(Screen.AddDonor.route) }
            }
        }

        // القادم من الالتزامات الدورية (أقرب ميعاد مُفعّل)
        val nextRecurring = recurring.filter { it.active }.minByOrNull { it.nextDueDate }
        if (nextRecurring != null) {
            item { SectionHeader("القادم للدفع") }
            item {
                val days = daysUntil(nextRecurring.nextDueDate)
                val (badge, badgeColor) = when {
                    days < 0 -> "متأخّر" to NegativeRed
                    days == 0 -> "اليوم" to NegativeRed
                    days == 1 -> "غداً" to WarningAmber
                    days <= 3 -> "خلال $days أيام" to WarningAmber
                    else -> "باقي $days يوم" to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().clickable { nav.navigate(Screen.RecurringDetail.create(nextRecurring.id)) }
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).background(donorColor(nextRecurring.colorIndex).copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.Autorenew, null, tint = donorColor(nextRecurring.colorIndex)) }
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nextRecurring.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${com.sadaqat.app.data.model.Frequency.label(nextRecurring.frequency)} · ${formatMoney(nextRecurring.amount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        com.sadaqat.app.ui.components.Pill(badge, badgeColor.copy(alpha = 0.15f), textColor = badgeColor)
                    }
                }
            }
        }

        // اختصارات
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ShortcutCard("الدورية", Icons.Filled.Autorenew, Modifier.weight(1f)) { nav.navigate(Screen.Recurring.route) }
                ShortcutCard("الحالات", Icons.Filled.Folder, Modifier.weight(1f)) { nav.navigate(Screen.Sections.route) }
                ShortcutCard("التقارير", Icons.Filled.BarChart, Modifier.weight(1f)) { nav.navigate(Screen.Reports.route) }
            }
        }

        // أعلى المتبرعين رصيداً
        item { SectionHeader("أرصدة المتبرعين") }

        if (donors.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("لا يوجد متبرعون بعد", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "اضغط «إضافة متبرع» لتسجيل أول شخص",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(donors, key = { it.donor.id }) { d ->
                DonorBalanceRow(d) { nav.navigate(Screen.DonorDetail.create(d.donor.id)) }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun BalanceCard(
    balance: Double,
    totalDonations: Double,
    totalExpenses: Double,
    donorCount: Int,
    gradient: List<Color>
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(gradient))
                .padding(22.dp)
        ) {
            Text("الرصيد المتاح", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                formatMoney(balance),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 46.sp,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Visible
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "المتبقي من إجمالي التبرعات",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCell("التبرعات", formatMoney(totalDonations, false))
                    StatCell("المصروف", formatMoney(totalExpenses, false))
                    StatCell("المتبرعون", donorCount.toString())
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Boolean,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (primary) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = if (primary) Modifier.background(Brush.linearGradient(gradient)) else Modifier,
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    icon, null,
                    tint = if (primary) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text,
                    color = if (primary) Color.White else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun DonorBalanceRow(d: DonorWithBalance, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DonorAvatar(d.donor.name, donorColor(d.donor.colorIndex))
            Column(Modifier.weight(1f)) {
                Text(d.donor.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "تبرّع ${formatMoney(d.totalDonated, false)} · صُرف ${formatMoney(d.totalSpent, false)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    formatMoney(d.balance),
                    style = MaterialTheme.typography.titleMedium,
                    color = donorColor(d.donor.colorIndex),
                    fontWeight = FontWeight.Bold
                )
                Text("الرصيد", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
