package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.theme.LocalGradient
import com.sadaqat.app.util.formatMoney
import com.sadaqat.app.util.formatShortDate
import com.sadaqat.app.util.monthName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthDetailScreen(vm: AppViewModel, nav: NavController, year: Int, month: Int) {
    val expenses by vm.expensesForMonth(year, month).collectAsState(initial = emptyList())
    val total = expenses.sumOf { it.amount }

    val donors by vm.donorsWithBalance.collectAsState()
    val donorMap = donors.associate { it.donor.id to it.donor }
    val gradient = LocalGradient.current

    Scaffold(
        topBar = { SadaqatTopBar("${monthName(month)} $year", onBack = { nav.popBackStack() }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.background(Brush.linearGradient(gradient)).padding(20.dp)) {
                        Text("إجمالي صرف الشهر", color = Color.White.copy(0.85f), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(formatMoney(total), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 40.sp, maxLines = 1, softWrap = false)
                        Text("${expenses.size} عملية صرف", color = Color.White.copy(0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Text("تفاصيل الصرف", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            }
            items(expenses, key = { it.id }) { e ->
                ExpenseCard(vm, e, donorMap)
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
