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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAddAlt
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.data.model.BeneficiaryCase
import com.sadaqat.app.data.model.CaseStatus
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.theme.PositiveGreen
import com.sadaqat.app.ui.theme.donorColor
import com.sadaqat.app.util.formatMoney

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDetailScreen(vm: AppViewModel, nav: NavController, sectionId: Long) {
    val section by vm.section(sectionId).collectAsState(initial = null)
    val subs by vm.subSections(sectionId).collectAsState(initial = emptyList())
    val cases by vm.casesForSection(sectionId).collectAsState(initial = emptyList())

    var showAddSub by remember { mutableStateOf(false) }
    var showEditSection by remember { mutableStateOf(false) }
    var showDeleteSection by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SadaqatTopBar(
                title = section?.name ?: "القسم",
                onBack = { nav.popBackStack() },
                actions = {
                    IconButton(onClick = { showEditSection = true }) {
                        Icon(Icons.Filled.Edit, "تعديل", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { showDeleteSection = true }) {
                        Icon(Icons.Filled.Delete, "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { showAddSub = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.CreateNewFolder, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("قسم فرعي")
                    }
                    OutlinedButton(onClick = { nav.navigate(Screen.AddCase.create(sectionId)) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PersonAddAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("حالة جديدة")
                    }
                }
            }

            if (subs.isNotEmpty()) {
                item { Text("الأقسام الفرعية", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp)) }
                items(subs, key = { "s${it.id}" }) { s ->
                    SectionCard(vm, s) { nav.navigate(Screen.SectionDetail.create(s.id)) }
                }
            }

            item {
                Text("الحالات", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            }
            if (cases.isEmpty()) {
                item {
                    Text(
                        "لا توجد حالات في هذا القسم بعد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            } else {
                items(cases, key = { "c${it.id}" }) { c ->
                    CaseCard(c) { nav.navigate(Screen.EditCase.create(sectionId, c.id)) }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddSub) {
        SectionDialog(
            title = "قسم فرعي جديد",
            onConfirm = { name, color, notes ->
                vm.addSection(name, sectionId, color, notes)
                showAddSub = false
            },
            onDismiss = { showAddSub = false }
        )
    }

    if (showEditSection) {
        section?.let { s ->
            SectionDialog(
                title = "تعديل القسم",
                initialName = s.name,
                initialColor = s.colorIndex,
                initialNotes = s.notes,
                onConfirm = { name, color, notes ->
                    vm.updateSection(s.copy(name = name, colorIndex = color, notes = notes))
                    showEditSection = false
                },
                onDismiss = { showEditSection = false }
            )
        }
    }

    if (showDeleteSection) {
        AlertDialog(
            onDismissRequest = { showDeleteSection = false },
            title = { Text("حذف القسم") },
            text = { Text("سيُحذف «${section?.name}» وكل أقسامه الفرعية وحالاته. لا يمكن التراجع.") },
            confirmButton = {
                TextButton(onClick = {
                    section?.let { vm.deleteSection(it) }
                    showDeleteSection = false
                    nav.popBackStack()
                }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteSection = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun CaseCard(case: BeneficiaryCase, onClick: () -> Unit) {
    val color = donorColor(case.id.toInt())
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Person, null, tint = color) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(case.name, style = MaterialTheme.typography.titleSmall)
                if (case.description.isNotBlank()) {
                    Text(
                        case.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                val open = case.status == CaseStatus.OPEN
                AssistChip(
                    onClick = onClick,
                    label = { Text(case.status, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = null,
                    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                        containerColor = if (open) PositiveGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = if (open) PositiveGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (case.amountNeeded > 0) {
                    Spacer(Modifier.height(2.dp))
                    Text(formatMoney(case.amountNeeded), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
