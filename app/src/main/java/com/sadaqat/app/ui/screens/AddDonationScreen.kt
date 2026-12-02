package com.sadaqat.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar

/**
 * إضافة تبرع لمتبرع، أو تعديل تبرع موجود.
 * @param donorId معرّف المتبرع (للإضافة).
 * @param editDonationId معرّف التبرع للتعديل، أو 0 للإضافة.
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AddDonationScreen(vm: AppViewModel, nav: NavController, donorId: Long, editDonationId: Long = 0L) {
    val isEdit = editDonationId != 0L
    val donor by vm.donorWithBalance(donorId).collectAsState(initial = null)
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(com.sadaqat.app.data.model.PaymentMethods.CASH) }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var loaded by remember { mutableStateOf(!isEdit) }

    LaunchedEffect(editDonationId) {
        if (isEdit) {
            vm.getDonationOnce(editDonationId)?.let {
                amount = if (it.amount % 1.0 == 0.0) it.amount.toLong().toString() else it.amount.toString()
                notes = it.notes
                method = it.method
                date = it.date
            }
            loaded = true
        }
    }

    val amountValue = amount.toDoubleOrNull() ?: 0.0

    Scaffold(
        topBar = { SadaqatTopBar(if (isEdit) "تعديل تبرع" else "إضافة تبرع", onBack = { nav.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            donor?.let {
                Text("تبرع باسم: ${it.donor.name}", style = MaterialTheme.typography.titleMedium)
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { s -> amount = s.filter { it.isDigit() || it == '.' } },
                label = { Text("المبلغ") },
                suffix = { Text("ج") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // طريقة الدفع
            Text("طريقة الاستلام", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                com.sadaqat.app.data.model.PaymentMethods.all.forEach { m ->
                    androidx.compose.material3.FilterChip(
                        selected = method == m,
                        onClick = { method = m },
                        label = { Text(m) }
                    )
                }
            }

            DatePickerField(label = "تاريخ التبرع", date = date, onDateChange = { date = it })

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات (اختياري)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    if (amountValue > 0) {
                        if (isEdit) vm.updateDonation(editDonationId, amountValue, notes, method, date)
                        else vm.addDonation(donorId, amountValue, notes, method, date)
                        nav.popBackStack()
                    }
                },
                enabled = amountValue > 0 && loaded,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.size(8.dp))
                Text(if (isEdit) "حفظ التعديلات" else "حفظ التبرع")
            }
        }
    }
}
