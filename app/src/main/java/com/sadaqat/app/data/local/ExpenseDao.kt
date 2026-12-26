package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.data.model.MonthlyTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insertExpense(expense: Expense): Long

    @Insert
    suspend fun insertShares(shares: List<ExpenseShare>)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("UPDATE expenses SET archived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("UPDATE expenses SET amount = :amount WHERE id = :id")
    suspend fun updateAmount(id: Long, amount: Double)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expense_shares WHERE expenseId = :expenseId")
    suspend fun getSharesOnce(expenseId: Long): List<ExpenseShare>

    @Query("UPDATE expense_shares SET amount = :amount WHERE id = :id")
    suspend fun updateShareAmount(id: Long, amount: Double)

    @Query("DELETE FROM expense_shares WHERE id = :id")
    suspend fun deleteShareById(id: Long)

    /** إدراج مصروف مع أسهمه في عملية واحدة. يعيد معرّف المصروف. */
    @Transaction
    suspend fun insertExpenseWithShares(expense: Expense, shares: List<ExpenseShare>): Long {
        val id = insertExpense(expense)
        insertShares(shares.map { it.copy(expenseId = id) })
        return id
    }

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): Expense?

    @Query("SELECT * FROM expenses WHERE archived = 0 ORDER BY date DESC")
    fun getAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expense_shares WHERE expenseId = :expenseId")
    fun getSharesForExpense(expenseId: Long): Flow<List<ExpenseShare>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses")
    fun getTotalExpenses(): Flow<Double>

    /** إجمالي الصرف لكل شهر (للتقرير الشهري). التاريخ بالمللي ثانية. */
    @Query(
        """
        SELECT CAST(strftime('%Y', date/1000, 'unixepoch', 'localtime') AS INTEGER) AS year,
               CAST(strftime('%m', date/1000, 'unixepoch', 'localtime') AS INTEGER) AS month,
               SUM(amount) AS total,
               COUNT(*) AS count
        FROM expenses
        GROUP BY year, month
        ORDER BY year DESC, month DESC
        """
    )
    fun getMonthlyTotals(): Flow<List<MonthlyTotal>>

    @Query(
        """
        SELECT * FROM expenses
        WHERE CAST(strftime('%Y', date/1000, 'unixepoch', 'localtime') AS INTEGER) = :year
          AND CAST(strftime('%m', date/1000, 'unixepoch', 'localtime') AS INTEGER) = :month
        ORDER BY date DESC
        """
    )
    fun getExpensesForMonth(year: Int, month: Int): Flow<List<Expense>>
}
