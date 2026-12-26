package com.sadaqat.app

import android.app.Application
import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.data.repository.BackupManager
import com.sadaqat.app.data.repository.SadaqatRepository
import com.sadaqat.app.data.repository.SettingsManager

class SadaqatApp : Application() {

    lateinit var repository: SadaqatRepository
        private set
    lateinit var settings: SettingsManager
        private set
    lateinit var backup: BackupManager
        private set

    override fun onCreate() {
        super.onCreate()
        val db = SadaqatDatabase.getInstance(this)
        repository = SadaqatRepository(db)
        settings = SettingsManager(this)
        backup = BackupManager(this, db)

        // نسخ إعدادات الثيم للتخزين المتزامن قبل رسم أي واجهة (يمنع وميض الثيم)
        settings.syncThemeBootBlocking()
    }
}
