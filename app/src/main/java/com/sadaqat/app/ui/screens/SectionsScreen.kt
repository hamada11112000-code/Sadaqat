package com.sadaqat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.sadaqat.app.data.model.Section
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.EmptyState
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.DonorColors
import com.sadaqat.app.ui.theme.donorColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionsScreen(vm: AppViewModel, nav: NavController) {
    val sections by vm.rootSections.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { SadaqatTopBar("الأقسام والحالات") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Filled.CreateNewFolder, null) },
                text = { Text("قسم جديد") }
            )
        }
    ) { padding ->
        if (sections.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.Folder,
                    title = "لا توجد أقسام",
                    subtitle = "أنشئ قسماً (مثل: حالات وسط البلد) وبداخله أقسام فرعية وحالات"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 90.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sections, key = { it.id }) { s ->
                    SectionCard(vm, s) { nav.navigate(Screen.SectionDetail.create(s.id)) }
                }
            }
        }
    }

    if (showDialog) {
        SectionDialog(
            title = "قسم جديد",
            onConfirm = { name, color, notes ->
                vm.addSection(name, null, color, notes)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
fun SectionCard(vm: AppViewModel, section: Section, onClick: () -> Unit) {
    val subCount by vm.countSubSections(section.id).collectAsState(initial = 0)
    val caseCount by vm.countCases(section.id).collectAsState(initial = 0)
    val color = donorColor(section.colorIndex)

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
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Folder, null, tint = color) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(section.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    buildString {
                        if (subCount > 0) append("$subCount قسم فرعي")
                        if (subCount > 0 && caseCount > 0) append(" · ")
                        if (caseCount > 0) append("$caseCount حالة")
                        if (subCount == 0 && caseCount == 0) append("فارغ")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** نافذة إنشاء/تعديل قسم. */
@Composable
fun SectionDialog(
    title: String,
    initialName: String = "",
    initialColor: Int = 0,
    initialNotes: String = "",
    onConfirm: (name: String, color: Int, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var color by remember { mutableIntStateOf(initialColor) }
    var notes by remember { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم القسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DonorColors.forEachIndexed { i, c ->
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(c)
                                .then(if (i == color) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { color = i },
                            contentAlignment = Alignment.Center
                        ) { if (i == color) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات (اختياري)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim(), color, notes.trim()) }) {
                Text("حفظ")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
