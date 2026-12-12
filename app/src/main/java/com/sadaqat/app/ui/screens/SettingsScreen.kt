package com.sadaqat.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.components.SadaqatTopBar
import com.sadaqat.app.ui.theme.Palettes
import com.sadaqat.app.ui.theme.paletteAt
import com.sadaqat.app.util.backupFileName
import com.sadaqat.app.util.formatDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavController) {
    val darkMode by vm.darkMode.collectAsState()
    val palette by vm.palette.collectAsState()
    val font by vm.font.collectAsState()
    val currency by vm.currency.collectAsState()
    val arabicDigits by vm.arabicDigits.collectAsState()
    val lockEnabled by vm.lockEnabled.collectAsState()
    val autoBackup by vm.autoBackupEnabled.collectAsState()
    val lastBackupAt by vm.lastBackupAt.collectAsState()
    val periodicDays by vm.periodicDays.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var message by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showSnapshots by remember { mutableStateOf(false) }

    val autoBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            vm.enableAutoBackup(uri.toString())
            message = "تم تفعيل النسخ التلقائي في المجلد المختار"
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            message = if (vm.exportBackup(uri)) "تم حفظ النسخة الاحتياطية بنجاح" else "فشل حفظ النسخة"
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            val n = vm.importBackup(uri)
            message = if (n >= 0) "تم استرجاع البيانات ($n متبرع)" else "فشل الاسترجاع: الملف غير صالح"
        }
    }

    Scaffold(
        topBar = { SadaqatTopBar("الإعدادات", onBack = { nav.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // المظهر
            SettingCard(icon = Icons.Filled.SettingsBrightness, title = "المظهر") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeChip("النظام", Icons.Filled.SettingsBrightness, darkMode == 0, Modifier.weight(1f)) { vm.setDarkMode(0) }
                    ModeChip("فاتح", Icons.Filled.LightMode, darkMode == 1, Modifier.weight(1f)) { vm.setDarkMode(1) }
                    ModeChip("داكن", Icons.Filled.DarkMode, darkMode == 2, Modifier.weight(1f)) { vm.setDarkMode(2) }
                }
            }

            // درجة الألوان
            SettingCard(icon = Icons.Filled.Palette, title = "درجة الألوان") {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Palettes.forEach { p ->
                        val selected = p.id == palette
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(p.gradient))
                                    .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { vm.setPalette(p.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Icon(Icons.Filled.Check, null, tint = Color.White)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(p.name, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // الخط
            SettingCard(icon = Icons.Filled.TextFields, title = "الخط") {
                com.sadaqat.app.ui.theme.AppFonts.forEach { f ->
                    val selected = f.id == font
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { vm.setFont(f.id) }
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(f.name, style = MaterialTheme.typography.titleSmall.copy(fontFamily = f.family))
                                Text("أبجد هوز ١٢٣٤٥", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = f.family), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // العملة
            SettingCard(icon = Icons.Filled.Payments, title = "العملة") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.sadaqat.app.util.CurrencyOptions.forEach { c ->
                        androidx.compose.material3.FilterChip(
                            selected = currency == c,
                            onClick = { vm.setCurrency(c) },
                            label = { Text(c) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "مثال: ${com.sadaqat.app.util.formatMoney(2260.0)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))
                Text("نمط الأرقام", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.material3.FilterChip(
                        selected = arabicDigits,
                        onClick = { vm.setArabicDigits(true) },
                        label = { Text("عربية ١٢٣") }
                    )
                    androidx.compose.material3.FilterChip(
                        selected = !arabicDigits,
                        onClick = { vm.setArabicDigits(false) },
                        label = { Text("إنجليزية 123") }
                    )
                }
            }

            // القفل
            SettingCard(icon = Icons.Filled.Lock, title = "قفل التطبيق") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("حماية برمز دخول (4 أرقام)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (lockEnabled) "القفل مفعّل" else "القفل غير مفعّل",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = lockEnabled,
                        onCheckedChange = { on ->
                            if (on) showPinDialog = true else vm.disableLock()
                        }
                    )
                }
            }

            // النسخ الاحتياطي
            SettingCard(icon = Icons.Filled.Backup, title = "النسخ الاحتياطي") {
                Text(
                    "احفظ نسخة من كل البيانات في ملف (يمكن رفعه على درايف أو واتساب)، واسترجعها لو حُذف التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("حفظ نسخة", Icons.Filled.Backup, Modifier.weight(1f)) {
                        exportLauncher.launch(backupFileName())
                    }
                    BigButton("استرجاع", Icons.Filled.Restore, Modifier.weight(1f)) {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))

                // نسخ احتياطي تلقائي
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("نسخة احتياطية تلقائية", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            when {
                                !autoBackup -> "تُحفظ تلقائياً بعد كل تعديل في مجلد تختاره"
                                lastBackupAt > 0L -> "آخر حفظ: ${formatDate(lastBackupAt)}"
                                else -> "مفعّل · في انتظار أول حفظ"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoBackup,
                        onCheckedChange = { on ->
                            if (on) autoBackupLauncher.launch(null) else vm.disableAutoBackup()
                        }
                    )
                }

                // نسخة دورية مؤرّخة (تحتاج تفعيل المجلد)
                if (autoBackup) {
                    Spacer(Modifier.height(12.dp))
                    Text("نسخة دورية مؤرّخة (محفوظة بتاريخها)", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "تُحفظ نسخة جديدة في المجلد كل فترة دون حذف السابقة (آخر 12 نسخة).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0 to "معطّل", 1 to "يومي", 3 to "كل 3 أيام", 7 to "أسبوعي", 30 to "شهري").forEach { (d, label) ->
                            androidx.compose.material3.FilterChip(
                                selected = periodicDays == d,
                                onClick = { vm.setPeriodicDays(d) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))

                // النسخ الداخلية التلقائية (شبكة أمان)
                val snapshots = remember { vm.listSnapshots() }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("نسخ أمان داخلية", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (snapshots.isEmpty()) "تُحفظ تلقائياً داخل التطبيق لحمايتك"
                            else "${snapshots.size} نسخة محفوظة داخل التطبيق",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (snapshots.isNotEmpty()) {
                        androidx.compose.material3.OutlinedButton(onClick = { showSnapshots = true }) {
                            Text("استعادة")
                        }
                    }
                }
            }

            Text(
                "صدقات · كل البيانات محفوظة على جهازك فقط",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
    }

    if (showSnapshots) {
        val snaps = remember { vm.listSnapshots() }
        AlertDialog(
            onDismissRequest = { showSnapshots = false },
            title = { Text("استعادة نسخة داخلية") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        "اختر نسخة للرجوع إليها (ستستبدل البيانات الحالية).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    snaps.forEach { f ->
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                                scope.launch {
                                    val n = vm.restoreSnapshot(f)
                                    showSnapshots = false
                                    message = if (n >= 0) "تم استرجاع البيانات ($n متبرع)" else "تعذّر الاسترجاع"
                                }
                            }
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Restore, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        if (f.name == "latest.json") "الأحدث" else "نسخة",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(formatDate(f.lastModified()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showSnapshots = false }) { Text("إغلاق") } }
        )
    }

    if (showPinDialog) {
        SetPinDialog(
            onConfirm = { pin -> vm.setPin(pin); showPinDialog = false; message = "تم تفعيل القفل" },
            onDismiss = { showPinDialog = false }
        )
    }

    message?.let {
        AlertDialog(
            onDismissRequest = { message = null },
            confirmButton = { TextButton(onClick = { message = null }) { Text("حسناً") } },
            text = { Text(it) }
        )
    }
}

@Composable
private fun SettingCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ModeChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun BigButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.height(52.dp).clickable { onClick() }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SetPinDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعيين رمز الدخول") },
        text = {
            Column {
                Text("أدخل رمزاً من 4 أرقام ثم أعد إدخاله.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                PinInput("الرمز الجديد", pin) { if (it.length <= 4) { pin = it; error = "" } }
                Spacer(Modifier.height(8.dp))
                PinInput("تأكيد الرمز", confirm) { if (it.length <= 4) { confirm = it; error = "" } }
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    pin.length != 4 -> error = "الرمز يجب أن يكون 4 أرقام"
                    pin != confirm -> error = "الرمزان غير متطابقين"
                    else -> onConfirm(pin)
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun PinInput(label: String, value: String, onChange: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = { s -> onChange(s.filter { it.isDigit() }) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
