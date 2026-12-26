package com.sadaqat.app.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sadaqat.app.SadaqatApp
import com.sadaqat.app.data.model.BeneficiaryCase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.data.model.RecurringDonation
import com.sadaqat.app.data.model.RecurringPayment
import com.sadaqat.app.data.model.Section
import com.sadaqat.app.data.repository.BackupManager
import com.sadaqat.app.data.repository.SadaqatRepository
import com.sadaqat.app.data.repository.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val repo: SadaqatRepository,
    val settings: SettingsManager,
    private val backup: BackupManager
) : ViewModel() {

    // ---- الإعدادات ----
    // القيم الأولية من التخزين المتزامن لمنع وميض الثيم عند البدء
    val darkMode = settings.darkMode.stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootDarkMode())
    val palette = settings.palette.stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootPalette())
    val font = settings.font.stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootFont())
    val currency = settings.currency.stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootCurrency())
    val arabicDigits = settings.arabicDigits.stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootArabicDigits())
    val lockEnabled = settings.lockEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setDarkMode(mode: Int) = viewModelScope.launch { settings.setDarkMode(mode) }
    fun setPalette(index: Int) = viewModelScope.launch { settings.setPalette(index) }
    fun setFont(index: Int) = viewModelScope.launch { settings.setFont(index) }
    fun setCurrency(symbol: String) = viewModelScope.launch {
        settings.setCurrency(symbol)
        com.sadaqat.app.util.AppCurrency.symbol = symbol
    }
    fun setArabicDigits(enabled: Boolean) = viewModelScope.launch {
        settings.setArabicDigits(enabled)
        com.sadaqat.app.util.AppNumberStyle.useArabicDigits = enabled
    }

    fun hasPin() = settings.hasPin()
    fun checkPin(pin: String) = settings.checkPin(pin)
    fun setPin(pin: String) = viewModelScope.launch {
        settings.savePin(pin)
        settings.setLockEnabled(true)
    }
    fun disableLock() = viewModelScope.launch {
        settings.clearPin()
        settings.setLockEnabled(false)
    }

    // ---- الملخّصات ----
    // يعرض آخر رصيد معروف فوراً (يُخزَّن متزامناً) لمنع وميض الصفر عند البدء
    val availableBalance = repo.availableBalance
        .onEach { settings.setBootBalance(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, settings.bootBalance())
    val totalDonations = repo.totalDonations
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
    val totalExpenses = repo.totalExpenses
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    // ---- المتبرعون ----
    val donorsWithBalance = repo.donorsWithBalance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addDonor(name: String, notes: String, colorIndex: Int) = viewModelScope.launch {
        repo.addDonor(Donor(name = name.trim(), notes = notes.trim(), colorIndex = colorIndex))
        triggerAutoBackup()
    }

    fun updateDonor(donor: Donor) = viewModelScope.launch { repo.updateDonor(donor); triggerAutoBackup() }
    fun getDonorOnceThenUpdate(id: Long, name: String, notes: String, colorIndex: Int) =
        viewModelScope.launch {
            repo.getDonorOnce(id)?.let {
                repo.updateDonor(it.copy(name = name, notes = notes, colorIndex = colorIndex))
                triggerAutoBackup()
            }
        }
    fun deleteDonor(donor: Donor) = viewModelScope.launch { repo.deleteDonor(donor); triggerAutoBackup() }
    fun deleteDonationById(id: Long) = viewModelScope.launch { repo.deleteDonationById(id); triggerAutoBackup() }

    fun donorWithBalance(id: Long) = repo.donorWithBalance(id)
    fun ledgerForDonor(id: Long) = repo.ledgerForDonor(id)
    suspend fun getDonorOnce(id: Long) = repo.getDonorOnce(id)

    // ---- التبرعات ----
    fun addDonation(donorId: Long, amount: Double, notes: String, method: String, date: Long) =
        viewModelScope.launch {
            repo.addDonation(Donation(donorId = donorId, amount = amount, notes = notes.trim(), method = method, date = date))
            triggerAutoBackup()
        }

    suspend fun getDonationOnce(id: Long) = repo.getDonationOnce(id)

    fun updateDonation(id: Long, amount: Double, notes: String, method: String, date: Long) =
        viewModelScope.launch {
            repo.getDonationOnce(id)?.let {
                repo.updateDonation(it.copy(amount = amount, notes = notes.trim(), method = method, date = date))
                triggerAutoBackup()
            }
        }

    // ---- المصروفات ----
    val allExpenses = repo.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val monthlyTotals = repo.monthlyTotals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addExpense(
        title: String,
        amount: Double,
        notes: String,
        date: Long,
        shares: Map<Long, Double>
    ) = viewModelScope.launch {
        val shareList = shares
            .filter { it.value > 0 }
            .map { ExpenseShare(expenseId = 0, donorId = it.key, amount = it.value) }
        repo.addExpenseWithShares(
            Expense(title = title.trim(), amount = amount, notes = notes.trim(), date = date),
            shareList
        )
        triggerAutoBackup()
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch { repo.deleteExpense(expense); triggerAutoBackup() }
    fun archiveExpense(id: Long) = viewModelScope.launch { repo.archiveExpense(id); triggerAutoBackup() }
    fun partialReturnExpense(expenseId: Long, keptByShareId: Map<Long, Double>) = viewModelScope.launch {
        repo.partialReturnExpense(expenseId, keptByShareId); triggerAutoBackup()
    }
    fun sharesForExpense(id: Long) = repo.sharesForExpense(id)
    fun expensesForMonth(year: Int, month: Int) = repo.expensesForMonth(year, month)

    // ---- الأقسام والحالات ----
    val rootSections = repo.rootSections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun subSections(parentId: Long) = repo.subSections(parentId)
    fun section(id: Long) = repo.section(id)
    fun countSubSections(id: Long) = repo.countSubSections(id)
    fun countCases(id: Long) = repo.countCases(id)
    fun casesForSection(id: Long) = repo.casesForSection(id)
    fun case(id: Long) = repo.case(id)

    fun addSection(name: String, parentId: Long?, colorIndex: Int, notes: String) = viewModelScope.launch {
        repo.addSection(Section(name = name.trim(), parentId = parentId, colorIndex = colorIndex, notes = notes.trim()))
        triggerAutoBackup()
    }
    fun updateSection(section: Section) = viewModelScope.launch { repo.updateSection(section); triggerAutoBackup() }
    fun deleteSection(section: Section) = viewModelScope.launch { repo.deleteSection(section); triggerAutoBackup() }

    fun addCase(sectionId: Long, name: String, description: String, phone: String, amountNeeded: Double, status: String) =
        viewModelScope.launch {
            repo.addCase(
                BeneficiaryCase(
                    sectionId = sectionId, name = name.trim(), description = description.trim(),
                    phone = phone.trim(), amountNeeded = amountNeeded, status = status
                )
            )
            triggerAutoBackup()
        }
    fun updateCase(case: BeneficiaryCase) = viewModelScope.launch { repo.updateCase(case); triggerAutoBackup() }
    fun deleteCase(case: BeneficiaryCase) = viewModelScope.launch { repo.deleteCase(case); triggerAutoBackup() }

    // ---- التبرعات الدورية ----
    val allRecurring = repo.allRecurring
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun recurring(id: Long) = repo.recurring(id)
    suspend fun recurringOnce(id: Long) = repo.recurringOnce(id)
    fun recurringPayments(id: Long) = repo.recurringPayments(id)
    fun recurringTotalPaid(id: Long) = repo.recurringTotalPaid(id)

    fun addRecurring(name: String, amount: Double, frequency: String, nextDue: Long, colorIndex: Int, notes: String) =
        viewModelScope.launch {
            repo.addRecurring(
                RecurringDonation(
                    name = name.trim(), amount = amount, frequency = frequency,
                    nextDueDate = nextDue, colorIndex = colorIndex, notes = notes.trim()
                )
            )
            reminderScheduler?.invoke()
            triggerAutoBackup()
        }

    fun updateRecurringInfo(id: Long, name: String, amount: Double, frequency: String, nextDue: Long, colorIndex: Int, notes: String, active: Boolean) =
        viewModelScope.launch {
            repo.recurringOnce(id)?.let {
                repo.updateRecurring(
                    it.copy(name = name.trim(), amount = amount, frequency = frequency,
                        nextDueDate = nextDue, colorIndex = colorIndex, notes = notes.trim(), active = active)
                )
                reminderScheduler?.invoke()
                triggerAutoBackup()
            }
        }

    fun deleteRecurring(item: RecurringDonation) = viewModelScope.launch {
        repo.deleteRecurring(item); reminderScheduler?.invoke(); triggerAutoBackup()
    }

    /** يسجّل دفعة دورية بقيمتها الفعلية ويقدّم الميعاد التالي. */
    fun markRecurringPaid(id: Long, paidAmount: Double, notes: String, date: Long) = viewModelScope.launch {
        repo.recurringOnce(id)?.let {
            repo.addRecurringPayment(RecurringPayment(recurringId = id, amount = paidAmount, notes = notes.trim(), date = date))
            val next = com.sadaqat.app.util.nextDueDate(it.nextDueDate, it.frequency)
            repo.updateRecurring(it.copy(nextDueDate = next))
            reminderScheduler?.invoke()
            triggerAutoBackup()
        }
    }

    /**
     * يدفع دفعة دورية كصرف موزّع على المتبرعين (يخصم من أرصدتهم)،
     * ويسجّلها في سجل الالتزام، ويقدّم الميعاد التالي.
     */
    fun payRecurring(id: Long, amount: Double, notes: String, date: Long, shares: Map<Long, Double>) =
        viewModelScope.launch {
            repo.recurringOnce(id)?.let { r ->
                val shareList = shares.filter { it.value > 0 }
                    .map { ExpenseShare(expenseId = 0, donorId = it.key, amount = it.value) }
                // يُسجَّل كصرف فعلي يخصم من أرصدة المتبرعين ويظهر في المصروفات
                val expenseId = repo.addExpenseWithShares(
                    Expense(title = r.name, amount = amount, notes = notes.trim(), date = date),
                    shareList
                )
                // سجل دفعات الالتزام مرتبطاً بالصرف (لإتاحة خيارات الإرجاع عند الحذف)
                repo.addRecurringPayment(RecurringPayment(recurringId = id, amount = amount, notes = notes.trim(), expenseId = expenseId, date = date))
                repo.updateRecurring(r.copy(nextDueDate = com.sadaqat.app.util.nextDueDate(r.nextDueDate, r.frequency)))
                reminderScheduler?.invoke()
                triggerAutoBackup()
            }
        }

    suspend fun recurringNameAndAmount(id: Long): Pair<String, Double>? =
        repo.recurringOnce(id)?.let { it.name to it.amount }

    fun deleteRecurringPayment(payment: RecurringPayment) = viewModelScope.launch {
        repo.deleteRecurringPayment(payment); triggerAutoBackup()
    }

    suspend fun getExpenseOnce(id: Long) = repo.getExpenseOnce(id)
    suspend fun getSharesOnceForExpense(id: Long) = repo.getSharesOnce(id)

    /** يُضبط من MainActivity لإعادة جدولة الإشعارات بعد أي تغيير. */
    var reminderScheduler: (() -> Unit)? = null

    // ---- النسخ الاحتياطي ----
    suspend fun exportBackup(uri: Uri): Boolean = backup.exportToUri(uri)
    suspend fun importBackup(uri: Uri): Int = backup.importFromUri(uri)

    // النسخ التلقائي
    val autoBackupEnabled = settings.autoBackupEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val lastBackupAt = settings.lastBackupAt
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    fun enableAutoBackup(treeUri: String) = viewModelScope.launch {
        settings.setAutoBackupTree(treeUri)
        triggerAutoBackup()
    }

    fun disableAutoBackup() = viewModelScope.launch { settings.clearAutoBackup() }

    /** يكتب نسخة تلقائية (داخلية دائماً + للمجلد المختار إن فُعّل + دورية مؤرّخة). */
    fun triggerAutoBackup() = viewModelScope.launch {
        backup.writeLatestSnapshot()   // شبكة أمان داخلية دائمة
        val uri = settings.autoBackupTreeUriOnce()
        if (uri != null) {
            val ok = backup.writeAutoBackupToTree(uri)
            if (ok) settings.setLastBackupAt(System.currentTimeMillis())

            // نسخة دورية مؤرّخة (لا تدهس السابقة)
            val days = settings.periodicDaysOnce()
            if (days > 0) {
                val last = settings.lastPeriodicAtOnce()
                val dueMs = days.toLong() * 24 * 60 * 60 * 1000
                if (System.currentTimeMillis() - last >= dueMs) {
                    if (backup.writeDatedBackupToTree(uri)) {
                        settings.setLastPeriodicAt(System.currentTimeMillis())
                    }
                }
            }
        }
    }

    val periodicDays = settings.periodicDays.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    fun setPeriodicDays(days: Int) = viewModelScope.launch {
        settings.setPeriodicDays(days)
        triggerAutoBackup()
    }

    // ---- شبكة الأمان الداخلية ----
    private val _recoverable = kotlinx.coroutines.flow.MutableStateFlow(false)
    val recoverable = _recoverable.asStateFlow()
    private var recoverFile: java.io.File? = null

    init {
        viewModelScope.launch {
            if (backup.hasData()) {
                backup.writeLatestSnapshot()
                backup.rotateDatedSnapshot()
            } else {
                val f = backup.latestSnapshotFile()
                if (f != null) {
                    recoverFile = f
                    _recoverable.value = true
                }
            }
        }
    }

    fun restoreRecoverable() = viewModelScope.launch {
        recoverFile?.let { backup.importFromFile(it) }
        _recoverable.value = false
    }
    fun dismissRecoverable() { _recoverable.value = false }

    fun listSnapshots(): List<java.io.File> = backup.listSnapshots()
    suspend fun restoreSnapshot(file: java.io.File): Int = backup.importFromFile(file)

    companion object {
        fun factory(app: SadaqatApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AppViewModel(app.repository, app.settings, app.backup) as T
            }
        }
    }
}
