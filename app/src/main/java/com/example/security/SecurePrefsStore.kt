package com.example.security

import android.content.Context
import android.content.SharedPreferences

/**
 * Private Keystore-encrypted key-value store for sensitive device-local state
 * (such as future backend session tokens). Excluded from Android cloud backups
 * and device transfers via backup_rules.xml and data_extraction_rules.xml.
 */
class SecurePrefsStore(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun putString(key: String, value: String) {
        val encrypted = runCatching { KeystoreCrypto.encrypt(value) }.getOrNull() ?: return
        prefs.edit().putString(key, encrypted).apply()
    }

    fun getString(key: String): String? {
        val stored = prefs.getString(key, null) ?: return null
        return KeystoreCrypto.decrypt(stored)
    }

    fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "sakinah_secure_prefs"
    }
}
