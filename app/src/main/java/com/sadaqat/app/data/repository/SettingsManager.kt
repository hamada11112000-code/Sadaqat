package com.sadaqat.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sadaqat_settings")

/**
 * إعدادات التطبيق: الثيم، درجة اللون، وحالة القفل.
 * الـ PIN يُخزَّن مشفّراً في EncryptedSharedPreferences.
 */
class SettingsManager(private val context: Context) {

    private object Keys {
        val DARK_MODE = intPreferencesKey("dark_mode")      // 0=نظام، 1=فاتح، 2=داكن
        val PALETTE = intPreferencesKey("palette")          // فهرس درجة الألوان
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val AUTO_BACKUP_URI = stringPreferencesKey("auto_backup_uri")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
        val FONT = intPreferencesKey("font")
        val CURRENCY = stringPreferencesKey("currency")
        val ARABIC_DIGITS = booleanPreferencesKey("arabic_digits")
    }

    val darkMode: Flow<Int> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: 0 }
    val palette: Flow<Int> = context.dataStore.data.map { it[Keys.PALETTE] ?: 0 }
    val font: Flow<Int> = context.dataStore.data.map { it[Keys.FONT] ?: 0 }
    val currency: Flow<String> = context.dataStore.data.map { it[Keys.CURRENCY] ?: "ج.م" }
    val arabicDigits: Flow<Boolean> = context.dataStore.data.map { it[Keys.ARABIC_DIGITS] ?: true }
    val lockEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.LOCK_ENABLED] ?: false }

    val autoBackupEnabled: Flow<Boolean> =
        context.dataStore.data.map { !it[Keys.AUTO_BACKUP_URI].isNullOrEmpty() }
    val lastBackupAt: Flow<Long> = context.dataStore.data.map { it[Keys.LAST_BACKUP_AT] ?: 0L }

    suspend fun setDarkMode(mode: Int) =
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }

    suspend fun setPalette(index: Int) =
        context.dataStore.edit { it[Keys.PALETTE] = index }

    suspend fun setFont(index: Int) =
        context.dataStore.edit { it[Keys.FONT] = index }

    suspend fun setCurrency(symbol: String) =
        context.dataStore.edit { it[Keys.CURRENCY] = symbol }

    suspend fun setArabicDigits(enabled: Boolean) =
        context.dataStore.edit { it[Keys.ARABIC_DIGITS] = enabled }

    suspend fun setLockEnabled(enabled: Boolean) =
        context.dataStore.edit { it[Keys.LOCK_ENABLED] = enabled }

    suspend fun setAutoBackupTree(uri: String) =
        context.dataStore.edit { it[Keys.AUTO_BACKUP_URI] = uri }

    suspend fun clearAutoBackup() =
        context.dataStore.edit { it.remove(Keys.AUTO_BACKUP_URI) }

    suspend fun autoBackupTreeUriOnce(): String? =
        context.dataStore.data.first()[Keys.AUTO_BACKUP_URI]

    suspend fun setLastBackupAt(time: Long) =
        context.dataStore.edit { it[Keys.LAST_BACKUP_AT] = time }

    // ---- تخزين الـ PIN المشفّر ----
    private val securePrefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "sadaqat_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun hasPin(): Boolean = securePrefs.getString("pin", null) != null

    fun savePin(pin: String) {
        securePrefs.edit().putString("pin", pin).apply()
    }

    fun checkPin(pin: String): Boolean = securePrefs.getString("pin", null) == pin

    fun clearPin() {
        securePrefs.edit().remove("pin").apply()
    }
}
