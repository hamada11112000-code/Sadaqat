package com.sadaqat.app.data.repository

import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.data.model.BeneficiaryCase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.data.model.RecurringDonation
import com.sadaqat.app.data.model.RecurringPayment
import com.sadaqat.app.data.model.Section
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SadaqatRepository(private val db: SadaqatDatabase) {

    private val donorDao = db.donorDao()
    private val donationDao = db.donationDao()
    private val expenseDao = db.expenseDao()
    private val ledgerDao = db.ledgerDao()
    private val sectionDao = db.sectionDao()
    private val caseDao = db.caseDao()
    private val recurringDao = db.recurringDao()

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

    // ---- الأقسام ----
    val rootSections = sectionDao.getRootSections()
    fun subSections(parentId: Long) = sectionDao.getSubSections(parentId)
    fun section(id: Long) = sectionDao.getById(id)
    fun countSubSections(id: Long) = sectionDao.countSubSections(id)
    fun countCases(id: Long) = sectionDao.countCases(id)
    suspend fun addSection(section: Section) = sectionDao.insert(section)
    suspend fun updateSection(section: Section) = sectionDao.update(section)
    suspend fun deleteSection(section: Section) = sectionDao.delete(section)

    // ---- الحالات ----
    fun casesForSection(id: Long) = caseDao.getForSection(id)
    fun case(id: Long) = caseDao.getById(id)
    suspend fun addCase(case: BeneficiaryCase) = caseDao.insert(case)
    suspend fun updateCase(case: BeneficiaryCase) = caseDao.update(case)
    suspend fun deleteCase(case: BeneficiaryCase) = caseDao.delete(case)

    // ---- التبرعات الدورية ----
    val allRecurring = recurringDao.getAll()
    fun recurring(id: Long) = recurringDao.getById(id)
    suspend fun recurringOnce(id: Long) = recurringDao.getByIdOnce(id)
    suspend fun activeRecurring() = recurringDao.getActiveOnce()
    suspend fun addRecurring(item: RecurringDonation) = recurringDao.insert(item)
    suspend fun updateRecurring(item: RecurringDonation) = recurringDao.update(item)
    suspend fun deleteRecurring(item: RecurringDonation) = recurringDao.delete(item)
    fun recurringPayments(id: Long) = recurringDao.getPayments(id)
    fun recurringTotalPaid(id: Long) = recurringDao.getTotalPaid(id)
    suspend fun addRecurringPayment(payment: RecurringPayment) = recurringDao.insertPayment(payment)
    suspend fun deleteRecurringPayment(payment: RecurringPayment) = recurringDao.deletePayment(payment)

    // ---- ملخّصات الرئيسية ----
    val totalDonations = donationDao.getTotalDonations()
    val totalExpenses = expenseDao.getTotalExpenses()

    /** الرصيد المتاح الإجمالي = إجمالي التبرعات − إجمالي المصروفات. */
    val availableBalance: Flow<Double> =
        combine(totalDonations, totalExpenses) { d, e -> d - e }

    fun database() = db
}
