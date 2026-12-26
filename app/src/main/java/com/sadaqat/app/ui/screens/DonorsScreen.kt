package com.sadaqat.app.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.DonorWithBalance
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.EmptyState
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.util.formatMoney

private enum class DonorFilter(val label: String) {
    ALL("الكل"), HAS_BALANCE("له رصيد"), NO_BALANCE("خلص رصيده")
}

private enum class DonorSort { BALANCE, NAME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorsScreen(vm: AppViewModel, nav: NavController) {
    val donors by vm.donorsWithBalance.collectAsState()

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(DonorFilter.ALL) }
    var sort by remember { mutableStateOf(DonorSort.BALANCE) }

    // تطبيق البحث + الفلتر + الترتيب
    val shown = remember(donors, query, filter, sort) {
        donors
            .filter { it.donor.name.contains(query.trim(), ignoreCase = true) }
            .filter {
                when (filter) {
                    DonorFilter.ALL -> true
                    DonorFilter.HAS_BALANCE -> it.balance > 0.001
                    DonorFilter.NO_BALANCE -> it.balance <= 0.001
                }
            }
            .let { list ->
                when (sort) {
                    DonorSort.BALANCE -> list.sortedByDescending { it.balance }
                    DonorSort.NAME -> list.sortedBy { it.donor.name }
                }
            }
    }

    // إجماليات الفلتر الحالي
    val totalShownBalance = shown.sumOf { it.balance }

    Scaffold(
        topBar = { SadaqatTopBar("المتبرعون") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Screen.AddDonor.route) },
                icon = { Icon(Icons.Filled.PersonAdd, null) },
                text = { Text("متبرع جديد") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // البحث
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم المتبرع") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Clear, "مسح") }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // الفلتر + الترتيب
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonorFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) }
                    )
                }
                Spacer(Modifier.height(1.dp))
                FilterChip(
                    selected = sort == DonorSort.BALANCE,
                    onClick = { sort = if (sort == DonorSort.BALANCE) DonorSort.NAME else DonorSort.BALANCE },
                    leadingIcon = {
                        Icon(
                            if (sort == DonorSort.BALANCE) Icons.Filled.TrendingUp else Icons.Filled.SortByAlpha,
                            null, modifier = Modifier.height(18.dp)
                        )
                    },
                    label = { Text(if (sort == DonorSort.BALANCE) "الأعلى رصيداً" else "أبجدي") }
                )
            }

            // شريط ملخّص
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${shown.size} متبرع", style = MaterialTheme.typography.labelLarge)
                    Text("إجمالي الأرصدة: ${formatMoney(totalShownBalance)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }

            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Filled.Groups,
                        title = if (donors.isEmpty()) "لا يوجد متبرعون" else "لا نتائج مطابقة",
                        subtitle = if (donors.isEmpty())
                            "ابدأ بتسجيل المتبرعين لمتابعة أرصدتهم وكشف حساب كل شخص"
                        else "جرّب تعديل البحث أو الفلتر"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.donor.id }) { d ->
                        DonorBalanceRow(d) { nav.navigate(Screen.DonorDetail.create(d.donor.id)) }
                    }
                }
            }
        }
    }
}
