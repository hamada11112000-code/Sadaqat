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

    // تخزين متزامن لإعدادات الثيم — يُقرأ فوراً عند البدء لمنع وميض الثيم
    private val themeBoot = context.getSharedPreferences("theme_boot", Context.MODE_PRIVATE)
    fun bootDarkMode(): Int = themeBoot.getInt("dark_mode", 0)
    fun bootPalette(): Int = themeBoot.getInt("palette", 0)
    fun bootFont(): Int = themeBoot.getInt("font", 0)
    fun bootArabicDigits(): Boolean = themeBoot.getBoolean("arabic_digits", true)
    fun bootCurrency(): String = themeBoot.getString("currency", "ج.م") ?: "ج.م"

    /**
     * ينسخ الإعدادات من التخزين الأساسي إلى المتزامن قراءةً متزامنةً **مرة واحدة فقط**
     * (أول تشغيل بعد التحديث) لتفادي أي تأخير في بقية مرات التشغيل.
     */
    fun syncThemeBootBlocking() {
        if (themeBoot.getBoolean("synced_v2", false)) return
        runCatching {
            kotlinx.coroutines.runBlocking {
                val prefs = context.dataStore.data.first()
                themeBoot.edit()
                    .putInt("dark_mode", prefs[Keys.DARK_MODE] ?: 0)
                    .putInt("palette", prefs[Keys.PALETTE] ?: 0)
                    .putInt("font", prefs[Keys.FONT] ?: 0)
                    .putBoolean("arabic_digits", prefs[Keys.ARABIC_DIGITS] ?: true)
                    .putString("currency", prefs[Keys.CURRENCY] ?: "ج.م")
                    .putBoolean("synced_v2", true)
                    .apply()
            }
        }
    }
    fun bootBalance(): Double = themeBoot.getFloat("last_balance", 0f).toDouble()
    fun setBootBalance(v: Double) = themeBoot.edit().putFloat("last_balance", v.toFloat()).apply()

    private object Keys {
        val DARK_MODE = intPreferencesKey("dark_mode")      // 0=نظام، 1=فاتح، 2=داكن
        val PALETTE = intPreferencesKey("palette")          // فهرس درجة الألوان
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val AUTO_BACKUP_URI = stringPreferencesKey("auto_backup_uri")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
        val FONT = intPreferencesKey("font")
        val CURRENCY = stringPreferencesKey("currency")
        val ARABIC_DIGITS = booleanPreferencesKey("arabic_digits")
        val PERIODIC_DAYS = intPreferencesKey("periodic_days")      // 0=معطّل
        val LAST_PERIODIC_AT = longPreferencesKey("last_periodic_at")
    }

    val darkMode: Flow<Int> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: 0 }
    val palette: Flow<Int> = context.dataStore.data.map { it[Keys.PALETTE] ?: 0 }
    val font: Flow<Int> = context.dataStore.data.map { it[Keys.FONT] ?: 0 }
    val currency: Flow<String> = context.dataStore.data.map { it[Keys.CURRENCY] ?: "ج.م" }
    val arabicDigits: Flow<Boolean> = context.dataStore.data.map { it[Keys.ARABIC_DIGITS] ?: true }
    val periodicDays: Flow<Int> = context.dataStore.data.map { it[Keys.PERIODIC_DAYS] ?: 0 }
    val lockEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.LOCK_ENABLED] ?: false }

    val autoBackupEnabled: Flow<Boolean> =
        context.dataStore.data.map { !it[Keys.AUTO_BACKUP_URI].isNullOrEmpty() }
    val lastBackupAt: Flow<Long> = context.dataStore.data.map { it[Keys.LAST_BACKUP_AT] ?: 0L }

    suspend fun setDarkMode(mode: Int) {
        themeBoot.edit().putInt("dark_mode", mode).apply()
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }
    }

    suspend fun setPalette(index: Int) {
        themeBoot.edit().putInt("palette", index).apply()
        context.dataStore.edit { it[Keys.PALETTE] = index }
    }

    suspend fun setFont(index: Int) {
        themeBoot.edit().putInt("font", index).apply()
        context.dataStore.edit { it[Keys.FONT] = index }
    }

    suspend fun setCurrency(symbol: String) {
        themeBoot.edit().putString("currency", symbol).apply()
        context.dataStore.edit { it[Keys.CURRENCY] = symbol }
    }

    suspend fun setArabicDigits(enabled: Boolean) {
        themeBoot.edit().putBoolean("arabic_digits", enabled).apply()
        context.dataStore.edit { it[Keys.ARABIC_DIGITS] = enabled }
    }

    suspend fun setPeriodicDays(days: Int) =
        context.dataStore.edit { it[Keys.PERIODIC_DAYS] = days }

    suspend fun periodicDaysOnce(): Int =
        context.dataStore.data.first()[Keys.PERIODIC_DAYS] ?: 0

    suspend fun lastPeriodicAtOnce(): Long =
        context.dataStore.data.first()[Keys.LAST_PERIODIC_AT] ?: 0L

    suspend fun setLastPeriodicAt(time: Long) =
        context.dataStore.edit { it[Keys.LAST_PERIODIC_AT] = time }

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
