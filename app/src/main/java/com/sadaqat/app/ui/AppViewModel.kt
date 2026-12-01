package com.sadaqat.app.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sadaqat.app.SadaqatApp
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.data.repository.BackupManager
import com.sadaqat.app.data.repository.SadaqatRepository
import com.sadaqat.app.data.repository.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val repo: SadaqatRepository,
    val settings: SettingsManager,
    private val backup: BackupManager
) : ViewModel() {

    // ---- الإعدادات ----
    val darkMode = settings.darkMode.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val palette = settings.palette.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val lockEnabled = settings.lockEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setDarkMode(mode: Int) = viewModelScope.launch { settings.setDarkMode(mode) }
    fun setPalette(index: Int) = viewModelScope.launch { settings.setPalette(index) }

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
    val availableBalance = repo.availableBalance
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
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
    fun addDonation(donorId: Long, amount: Double, notes: String, date: Long) =
        viewModelScope.launch {
            repo.addDonation(Donation(donorId = donorId, amount = amount, notes = notes.trim(), date = date))
            triggerAutoBackup()
        }

    suspend fun getDonationOnce(id: Long) = repo.getDonationOnce(id)

    fun updateDonation(id: Long, amount: Double, notes: String, date: Long) =
        viewModelScope.launch {
            repo.getDonationOnce(id)?.let {
                repo.updateDonation(it.copy(amount = amount, notes = notes.trim(), date = date))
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
    fun sharesForExpense(id: Long) = repo.sharesForExpense(id)
    fun expensesForMonth(year: Int, month: Int) = repo.expensesForMonth(year, month)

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

    /** يكتب نسخة تلقائية إلى المجلد المختار إن كان النسخ التلقائي مفعّلاً. */
    fun triggerAutoBackup() = viewModelScope.launch {
        val uri = settings.autoBackupTreeUriOnce()
        if (uri != null) {
            val ok = backup.writeAutoBackupToTree(uri)
            if (ok) settings.setLastBackupAt(System.currentTimeMillis())
        }
    }

    companion object {
        fun factory(app: SadaqatApp) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AppViewModel(app.repository, app.settings, app.backup) as T
            }
        }
    }
}
