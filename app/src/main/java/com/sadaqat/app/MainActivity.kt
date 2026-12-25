package com.sadaqat.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.sadaqat.app.ui.AppViewModel
import com.sadaqat.app.ui.navigation.Screen
import com.sadaqat.app.ui.navigation.bottomItems
import com.sadaqat.app.ui.screens.AddCaseScreen
import com.sadaqat.app.ui.screens.AddDonationScreen
import com.sadaqat.app.ui.screens.AddDonorScreen
import com.sadaqat.app.ui.screens.AddExpenseScreen
import com.sadaqat.app.ui.screens.AddRecurringScreen
import com.sadaqat.app.ui.screens.DonorDetailScreen
import com.sadaqat.app.ui.screens.DonorsScreen
import com.sadaqat.app.ui.screens.ExpensesScreen
import com.sadaqat.app.ui.screens.HomeScreen
import com.sadaqat.app.ui.screens.LockScreen
import com.sadaqat.app.ui.screens.MonthDetailScreen
import com.sadaqat.app.ui.screens.RecurringDetailScreen
import com.sadaqat.app.ui.screens.RecurringScreen
import com.sadaqat.app.ui.screens.ReportsScreen
import com.sadaqat.app.ui.screens.SectionDetailScreen
import com.sadaqat.app.ui.screens.SectionsScreen
import com.sadaqat.app.ui.screens.SettingsScreen
import com.sadaqat.app.ui.theme.SadaqatTheme

class MainActivity : ComponentActivity() {

    /** يضبط خلفية النافذة فوراً حسب الثيم المحفوظ (قبل رسم Compose) لمنع الوميض. */
    private fun applyBootBackground() {
        val sp = getSharedPreferences("theme_boot", MODE_PRIVATE)
        val darkMode = sp.getInt("dark_mode", 0)
        val paletteIdx = sp.getInt("palette", 0)
        val nightMask = resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK
        val isDark = when (darkMode) {
            1 -> false
            2 -> true
            else -> nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
        val p = com.sadaqat.app.ui.theme.paletteAt(paletteIdx)
        val bg = if (isDark) p.darkBackground else p.lightBackground
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(bg.toArgb()))
    }

    private val notifPermissionLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyBootBackground()   // منع وميض الخلفية البيضاء قبل رسم Compose
        enableEdgeToEdge()
        val app = application as SadaqatApp

        // تنبيه التبرعات الدورية + طلب إذن الإشعار
        com.sadaqat.app.notify.ReminderScheduler.ensureDailyAlarm(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val vm: AppViewModel = viewModel(factory = AppViewModel.factory(app))
            val darkMode by vm.darkMode.collectAsState()
            val palette by vm.palette.collectAsState()
            val font by vm.font.collectAsState()
            val currency by vm.currency.collectAsState()
            val arabicDigits by vm.arabicDigits.collectAsState()

            androidx.compose.runtime.LaunchedEffect(vm) {
                vm.reminderScheduler = { com.sadaqat.app.notify.ReminderScheduler.ensureDailyAlarm(this@MainActivity) }
            }
            androidx.compose.runtime.LaunchedEffect(currency) {
                com.sadaqat.app.util.AppCurrency.symbol = currency
            }
            androidx.compose.runtime.LaunchedEffect(arabicDigits) {
                com.sadaqat.app.util.AppNumberStyle.useArabicDigits = arabicDigits
            }

            SadaqatTheme(darkMode = darkMode, paletteIndex = palette, fontIndex = font) {
                // اللغة العربية RTL لكل التطبيق
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppRoot(vm, intent?.getLongExtra("pay_recurring_id", 0L) ?: 0L)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRoot(vm: AppViewModel, deepLinkPayId: Long = 0L) {
    val lockEnabled by vm.lockEnabled.collectAsState()
    var unlocked by remember { mutableStateOf(false) }

    // نسخة احتياطية تلقائية عند فتح التطبيق (إن كانت مفعّلة)
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.triggerAutoBackup() }

    // عرض استعادة إن وُجدت نسخة داخلية والقاعدة فارغة (شبكة أمان)
    val recoverable by vm.recoverable.collectAsState()
    if (recoverable) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { },
            title = { androidx.compose.material3.Text("استعادة بياناتك") },
            text = {
                androidx.compose.material3.Text(
                    "وجدنا نسخة احتياطية داخلية لبياناتك. يبدو أنها فُقدت من القاعدة — هل تريد استعادتها الآن؟"
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { vm.restoreRecoverable() }) {
                    androidx.compose.material3.Text("استعادة")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { vm.dismissRecoverable() }) {
                    androidx.compose.material3.Text("ليس الآن")
                }
            }
        )
    }

    // لو القفل مفعّل ولسه ما اتفتحش -> شاشة القفل
    if (lockEnabled && !unlocked) {
        LockScreen(vm = vm, onUnlocked = { unlocked = true })
        return
    }

    MainScaffold(vm, deepLinkPayId)
}

@Composable
private fun MainScaffold(vm: AppViewModel, deepLinkPayId: Long = 0L) {
    val navController = rememberNavController()

    // فتح شاشة دفع الالتزام مباشرة عند القدوم من الإشعار
    androidx.compose.runtime.LaunchedEffect(deepLinkPayId) {
        if (deepLinkPayId > 0L) navController.navigate(Screen.PayRecurring.create(deepLinkPayId))
    }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in bottomItems.map { it.screen.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val dest = backStack?.destination
                    bottomItems.forEach { item ->
                        val selected = dest?.hierarchy?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) { HomeScreen(vm, navController) }
            composable(Screen.Donors.route) { DonorsScreen(vm, navController) }
            composable(Screen.Expenses.route) { ExpensesScreen(vm, navController) }
            composable(Screen.Reports.route) { ReportsScreen(vm, navController) }
            composable(Screen.Sections.route) { SectionsScreen(vm, navController) }
            composable(Screen.Recurring.route) { RecurringScreen(vm, navController) }
            composable(Screen.Settings.route) { SettingsScreen(vm, navController) }
            composable(Screen.AddDonor.route) { AddDonorScreen(vm, navController) }
            composable(Screen.AddExpense.route) { AddExpenseScreen(vm, navController) }
            composable(
                Screen.EditDonor.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                AddDonorScreen(vm, navController, id)
            }

            composable(
                Screen.DonorDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                DonorDetailScreen(vm, navController, id)
            }
            composable(
                Screen.AddDonation.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                AddDonationScreen(vm, navController, id)
            }
            composable(
                Screen.EditDonation.route,
                arguments = listOf(
                    navArgument("donorId") { type = NavType.LongType },
                    navArgument("donationId") { type = NavType.LongType }
                )
            ) {
                val donorId = it.arguments?.getLong("donorId") ?: 0L
                val donationId = it.arguments?.getLong("donationId") ?: 0L
                AddDonationScreen(vm, navController, donorId, donationId)
            }
            composable(
                Screen.MonthDetail.route,
                arguments = listOf(
                    navArgument("year") { type = NavType.IntType },
                    navArgument("month") { type = NavType.IntType }
                )
            ) {
                val year = it.arguments?.getInt("year") ?: 0
                val month = it.arguments?.getInt("month") ?: 0
                MonthDetailScreen(vm, navController, year, month)
            }

            composable(
                Screen.SectionDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                SectionDetailScreen(vm, navController, id)
            }
            composable(
                Screen.AddCase.route,
                arguments = listOf(navArgument("sectionId") { type = NavType.LongType })
            ) {
                val sid = it.arguments?.getLong("sectionId") ?: 0L
                AddCaseScreen(vm, navController, sid)
            }
            composable(
                Screen.EditCase.route,
                arguments = listOf(
                    navArgument("sectionId") { type = NavType.LongType },
                    navArgument("caseId") { type = NavType.LongType }
                )
            ) {
                val sid = it.arguments?.getLong("sectionId") ?: 0L
                val cid = it.arguments?.getLong("caseId") ?: 0L
                AddCaseScreen(vm, navController, sid, cid)
            }

            composable(Screen.AddRecurring.route) { AddRecurringScreen(vm, navController) }
            composable(
                Screen.EditRecurring.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                AddRecurringScreen(vm, navController, id)
            }
            composable(
                Screen.RecurringDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                RecurringDetailScreen(vm, navController, id)
            }
            composable(
                Screen.PayRecurring.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                val id = it.arguments?.getLong("id") ?: 0L
                AddExpenseScreen(vm, navController, recurringId = id)
            }
        }
    }
}
