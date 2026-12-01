package com.sadaqat.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
    }

    val darkMode: Flow<Int> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: 0 }
    val palette: Flow<Int> = context.dataStore.data.map { it[Keys.PALETTE] ?: 0 }
    val lockEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.LOCK_ENABLED] ?: false }

    suspend fun setDarkMode(mode: Int) =
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }

    suspend fun setPalette(index: Int) =
        context.dataStore.edit { it[Keys.PALETTE] = index }

    suspend fun setLockEnabled(enabled: Boolean) =
        context.dataStore.edit { it[Keys.LOCK_ENABLED] = enabled }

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
