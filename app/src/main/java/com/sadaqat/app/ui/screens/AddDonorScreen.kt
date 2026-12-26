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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.DonorAvatar
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.theme.DonorColors

/**
 * شاشة إضافة أو تعديل متبرع.
 * @param editId معرّف المتبرع للتعديل، أو 0 للإضافة.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDonorScreen(vm: AppViewModel, nav: NavController, editId: Long = 0L) {
    val isEdit = editId != 0L
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var colorIndex by remember { mutableIntStateOf(0) }
    var loaded by remember { mutableStateOf(!isEdit) }

    LaunchedEffect(editId) {
        if (isEdit) {
            vm.getDonorOnce(editId)?.let {
                name = it.name
                notes = it.notes
                colorIndex = it.colorIndex
            }
            loaded = true
        }
    }

    Scaffold(
        topBar = { SadaqatTopBar(if (isEdit) "تعديل متبرع" else "متبرع جديد", onBack = { nav.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                DonorAvatar(name.ifBlank { "؟" }, DonorColors[colorIndex], 64)
                Column {
                    Text(
                        name.ifBlank { "اسم المتبرع" },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (name.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (isEdit) "تعديل بيانات المتبرع" else "سيُضاف برصيد مبدئي صفر",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ColorPicker(selected = colorIndex, onSelect = { colorIndex = it })

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم المتبرع") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات (اختياري)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        if (isEdit) {
                            vm.getDonorOnceThenUpdate(editId, name.trim(), notes.trim(), colorIndex)
                        } else {
                            vm.addDonor(name, notes, colorIndex)
                        }
                        nav.popBackStack()
                    }
                },
                enabled = name.isNotBlank() && loaded,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.size(8.dp))
                Text(if (isEdit) "حفظ التعديلات" else "حفظ المتبرع")
            }
        }
    }
}

@Composable
fun ColorPicker(selected: Int, onSelect: (Int) -> Unit) {
    Column {
        Text("لون المتبرع", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DonorColors.forEachIndexed { i, c ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(c)
                        .then(
                            if (i == selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            else Modifier
                        )
                        .clickable { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    if (i == selected) Icon(Icons.Filled.Check, null, tint = Color.White)
                }
            }
        }
    }
}
