package com.sadaqat.app.data.repository

import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SadaqatRepository(private val db: SadaqatDatabase) {

    private val donorDao = db.donorDao()
    private val donationDao = db.donationDao()
    private val expenseDao = db.expenseDao()
    private val ledgerDao = db.ledgerDao()

    // ---- المتبرعون ----
    val donorsWithBalance = donorDao.getAllWithBalance()
    val allDonors = donorDao.getAll()

    suspend fun addDonor(donor: Donor): Long = donorDao.insert(donor)
    suspend fun updateDonor(donor: Donor) = donorDao.update(donor)
    suspend fun deleteDonor(donor: Donor) = donorDao.delete(donor)
    suspend fun getDonorOnce(id: Long) = donorDao.getByIdOnce(id)
    fun donorWithBalance(id: Long) = donorDao.getWithBalanceById(id)
    fun ledgerForDonor(id: Long) = ledgerDao.getLedgerForDonor(id)

    // ---- التبرعات ----
    suspend fun addDonation(donation: Donation) = donationDao.insert(donation)
    suspend fun updateDonation(donation: Donation) = donationDao.update(donation)
    suspend fun getDonationOnce(id: Long) = donationDao.getById(id)
    suspend fun deleteDonation(donation: Donation) = donationDao.delete(donation)
    suspend fun deleteDonationById(id: Long) = donationDao.deleteById(id)
    fun donationsForDonor(id: Long) = donationDao.getForDonor(id)

    // ---- المصروفات ----
    val allExpenses = expenseDao.getAll()
    val monthlyTotals = expenseDao.getMonthlyTotals()
    suspend fun addExpenseWithShares(expense: Expense, shares: List<ExpenseShare>) =
        expenseDao.insertExpenseWithShares(expense, shares)
    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)
    fun sharesForExpense(id: Long) = expenseDao.getSharesForExpense(id)
    fun expensesForMonth(year: Int, month: Int) = expenseDao.getExpensesForMonth(year, month)

    // ---- ملخّصات الرئيسية ----
    val totalDonations = donationDao.getTotalDonations()
    val totalExpenses = expenseDao.getTotalExpenses()

    /** الرصيد المتاح الإجمالي = إجمالي التبرعات − إجمالي المصروفات. */
    val availableBalance: Flow<Double> =
        combine(totalDonations, totalExpenses) { d, e -> d - e }

    fun database() = db
}
