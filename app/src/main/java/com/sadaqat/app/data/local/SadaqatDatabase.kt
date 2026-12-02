package com.sadaqat.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sadaqat.app.data.model.BeneficiaryCase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import com.sadaqat.app.data.model.RecurringDonation
import com.sadaqat.app.data.model.RecurringPayment
import com.sadaqat.app.data.model.Section

@Database(
    entities = [
        Donor::class, Donation::class, Expense::class, ExpenseShare::class,
        Section::class, BeneficiaryCase::class,
        RecurringDonation::class, RecurringPayment::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SadaqatDatabase : RoomDatabase() {

    abstract fun donorDao(): DonorDao
    abstract fun donationDao(): DonationDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun sectionDao(): SectionDao
    abstract fun caseDao(): CaseDao
    abstract fun recurringDao(): RecurringDao

    companion object {
        @Volatile
        private var INSTANCE: SadaqatDatabase? = null

        fun getInstance(context: Context): SadaqatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SadaqatDatabase::class.java,
                    "sadaqat.db"
                )
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
