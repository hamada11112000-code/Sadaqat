package com.sadaqat.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.CaseStatus
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar

/**
 * إضافة أو تعديل حالة/مستفيد داخل قسم.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCaseScreen(vm: AppViewModel, nav: NavController, sectionId: Long, editCaseId: Long = 0L) {
    val isEdit = editCaseId != 0L
    val caseState by (if (isEdit) vm.case(editCaseId) else vm.case(-1)).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(CaseStatus.OPEN) }
    var loaded by remember { mutableStateOf(!isEdit) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(caseState) {
        if (isEdit && !loaded && caseState != null) {
            caseState!!.let {
                name = it.name
                description = it.description
                phone = it.phone
                amount = if (it.amountNeeded > 0) (if (it.amountNeeded % 1.0 == 0.0) it.amountNeeded.toLong().toString() else it.amountNeeded.toString()) else ""
                status = it.status
            }
            loaded = true
        }
    }

    Scaffold(
        topBar = {
            SadaqatTopBar(
                if (isEdit) "تعديل حالة" else "حالة جديدة",
                onBack = { nav.popBackStack() },
                actions = {
                    if (isEdit) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("اسم الحالة") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("وصف الحالة") }, minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text("رقم الهاتف (اختياري)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount, onValueChange = { s -> amount = s.filter { it.isDigit() || it == '.' } },
                label = { Text("المبلغ المطلوب (اختياري)") }, suffix = { Text("ج") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text("الحالة", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CaseStatus.all.forEach { st ->
                    FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (isEdit) {
                            caseState?.let {
                                vm.updateCase(it.copy(name = name.trim(), description = description.trim(), phone = phone.trim(), amountNeeded = amt, status = status))
                            }
                        } else {
                            vm.addCase(sectionId, name, description, phone, amt, status)
                        }
                        nav.popBackStack()
                    }
                },
                enabled = name.isNotBlank() && loaded,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.size(8.dp))
                Text(if (isEdit) "حفظ التعديلات" else "حفظ الحالة")
            }
        }
    }

    if (showDelete && caseState != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف الحالة") },
            text = { Text("سيُحذف «${caseState!!.name}» نهائياً.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteCase(caseState!!)
                    showDelete = false
                    nav.popBackStack()
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}
