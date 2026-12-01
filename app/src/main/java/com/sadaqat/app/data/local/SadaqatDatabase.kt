package com.sadaqat.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare

@Database(
    entities = [Donor::class, Donation::class, Expense::class, ExpenseShare::class],
    version = 1,
    exportSchema = false
)
abstract class SadaqatDatabase : RoomDatabase() {

    abstract fun donorDao(): DonorDao
    abstract fun donationDao(): DonationDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: SadaqatDatabase? = null

        fun getInstance(context: Context): SadaqatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SadaqatDatabase::class.java,
                    "sadaqat.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
