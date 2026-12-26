package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.Frequency
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.theme.DonorColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecurringScreen(vm: AppViewModel, nav: NavController, editId: Long = 0L) {
    val isEdit = editId != 0L
    val existing by (if (isEdit) vm.recurring(editId) else vm.recurring(-1)).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf(Frequency.MONTHLY) }
    var nextDue by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var colorIndex by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(!isEdit) }

    LaunchedEffect(existing) {
        if (isEdit && !loaded && existing != null) {
            existing!!.let {
                name = it.name
                amount = if (it.amount % 1.0 == 0.0) it.amount.toLong().toString() else it.amount.toString()
                frequency = it.frequency
                nextDue = it.nextDueDate
                colorIndex = it.colorIndex
                notes = it.notes
                active = it.active
            }
            loaded = true
        }
    }

    val amt = amount.toDoubleOrNull() ?: 0.0

    Scaffold(
        topBar = { SadaqatTopBar(if (isEdit) "تعديل التزام دوري" else "التزام دوري جديد", onBack = { nav.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("اسم الجهة (مثل: مؤسسة الإصلاح)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount, onValueChange = { s -> amount = s.filter { it.isDigit() || it == '.' } },
                label = { Text("المبلغ المعتاد") }, suffix = { Text("ج") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text("التكرار", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Frequency.all.forEach { f ->
                    FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(Frequency.label(f)) })
                }
            }

            DatePickerField(if (isEdit) "الميعاد القادم" else "أول ميعاد استحقاق", nextDue) { nextDue = it }

            Text("اللون", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DonorColors.forEachIndexed { i, c ->
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(c)
                            .then(if (i == colorIndex) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { colorIndex = i },
                        contentAlignment = Alignment.Center
                    ) { if (i == colorIndex) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                }
            }

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("ملاحظات (اختياري)") }, modifier = Modifier.fillMaxWidth()
            )

            if (isEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مُفعّل", style = MaterialTheme.typography.bodyMedium)
                        Text("إيقافه يلغي التذكير دون حذف السجل", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && amt > 0) {
                        if (isEdit) vm.updateRecurringInfo(editId, name, amt, frequency, nextDue, colorIndex, notes, active)
                        else vm.addRecurring(name, amt, frequency, nextDue, colorIndex, notes)
                        nav.popBackStack()
                    }
                },
                enabled = name.isNotBlank() && amt > 0 && loaded,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.size(8.dp))
                Text(if (isEdit) "حفظ التعديلات" else "حفظ")
            }
        }
    }
}
