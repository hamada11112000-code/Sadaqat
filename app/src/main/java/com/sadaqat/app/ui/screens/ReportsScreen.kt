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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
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
import com.sadaqat.app.data.model.MonthlyTotal
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.EmptyState
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.LocalGradient
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.monthName

@Composable
fun ReportsScreen(vm: AppViewModel, nav: NavController) {
    val monthly by vm.monthlyTotals.collectAsState()
    val totalDonations by vm.totalDonations.collectAsState()
    val totalExpenses by vm.totalExpenses.collectAsState()
    val balance by vm.availableBalance.collectAsState()
    val gradient = LocalGradient.current

    androidx.compose.material3.Scaffold(
        topBar = { SadaqatTopBar("التقارير", onBack = { nav.popBackStack() }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // الملخّص الإجمالي
            item {
                Surface(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.background(Brush.linearGradient(gradient)).padding(20.dp)
                    ) {
                        Text("الملخّص الإجمالي", color = Color.White.copy(0.85f), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(10.dp))
                        SummaryRow("إجمالي التبرعات المجمّعة", formatMoney(totalDonations, false))
                        SummaryRow("إجمالي ما تم صرفه", formatMoney(totalExpenses, false))
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.25f)))
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("المتبقّي لكل المتبرعين", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text(formatMoney(balance), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                    }
                }
            }

            // الرسم البياني
            if (monthly.isNotEmpty()) {
                item { MonthlyBarChart(monthly, gradient) }
            }

            item {
                Text("الكشف الشهري", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            }

            if (monthly.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.BarChart,
                        title = "لا توجد مصروفات بعد",
                        subtitle = "سيظهر هنا تقرير شهري لكل ما تم صرفه"
                    )
                }
            } else {
                items(monthly) { m ->
                    MonthRow(m) { nav.navigate(Screen.MonthDetail.create(m.year, m.month)) }
                }
            }
        }
    }
}

/** رسم بياني لآخر 6 أشهر صرفاً. */
@Composable
private fun MonthlyBarChart(monthly: List<MonthlyTotal>, gradient: List<Color>) {
    // آخر 6 أشهر بترتيب زمني (الأقدم يساراً)
    val data = monthly.take(6).reversed()
    val maxVal = (data.maxOfOrNull { it.total } ?: 0.0).coerceAtLeast(1.0)
    val chartHeight = 130.dp

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("الصرف الشهري (آخر ٦ أشهر)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                data.forEach { m ->
                    val frac = (m.total / maxVal).toFloat().coerceIn(0.04f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            formatMoney(m.total, false),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartHeight * frac)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(Brush.verticalGradient(gradient.reversed()))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            monthName(m.month).take(4),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(0.85f), style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun MonthRow(m: MonthlyTotal, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${monthName(m.month)} ${m.year}", style = MaterialTheme.typography.titleSmall)
                Text("${m.count} عملية صرف", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(formatMoney(m.total, false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
