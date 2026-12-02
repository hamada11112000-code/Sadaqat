package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Query
import com.sadaqat.app.data.model.LedgerEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {

    /**
     * كشف حساب متبرع: تبرعاته (+) ومشاركاته في المصروفات (−) مرتّبة بالتاريخ.
     * قيمة المشاركة تُعاد كما هي (موجبة)؛ واجهة العرض تعاملها كخصم.
     */
    @Query(
        """
        SELECT 'donation' AS type,
               id AS refId,
               'تبرع' AS title,
               amount AS amount,
               date AS date,
               notes AS notes,
               method AS method
        FROM donations
        WHERE donorId = :donorId
        UNION ALL
        SELECT 'expense' AS type,
               e.id AS refId,
               e.title AS title,
               s.amount AS amount,
               e.date AS date,
               e.notes AS notes,
               '' AS method
        FROM expense_shares s
        INNER JOIN expenses e ON e.id = s.expenseId
        WHERE s.donorId = :donorId
        ORDER BY date DESC
        """
    )
    fun getLedgerForDonor(donorId: Long): Flow<List<LedgerEntry>>
}
