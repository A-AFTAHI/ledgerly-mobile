package com.ledgerly.mobile.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Session storage backed by the Android Keystore via EncryptedSharedPreferences.
 */
class Session(context: Context) {

    private val prefs: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "ledgerly_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var refreshToken: String?
        get() = prefs.getString(KEY_REFRESH, null)
        set(value) = prefs.edit().putString(KEY_REFRESH, value).apply()

    val isLoggedIn: Boolean get() = token != null

    fun saveUser(name: String, email: String, org: String) {
        prefs.edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ORG, org)
            .apply()
    }

    val userName: String? get() = prefs.getString(KEY_NAME, null)
    val userEmail: String? get() = prefs.getString(KEY_EMAIL, null)
    val userOrg: String? get() = prefs.getString(KEY_ORG, null)

    // --- App-lock settings ---

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIO, false)
        set(value) = prefs.edit().putBoolean(KEY_BIO, value).apply()

    var pinSalt: String?
        get() = prefs.getString(KEY_PIN_SALT, null)
        set(value) = prefs.edit().putString(KEY_PIN_SALT, value).apply()

    var pinHash: String?
        get() = prefs.getString(KEY_PIN_HASH, null)
        set(value) = prefs.edit().putString(KEY_PIN_HASH, value).apply()

    var pinAttempts: Int
        get() = prefs.getInt(KEY_PIN_ATTEMPTS, 0)
        set(value) = prefs.edit().putInt(KEY_PIN_ATTEMPTS, value).apply()

    val hasPin: Boolean get() = pinHash != null && pinSalt != null

    val lockEnabled: Boolean get() = biometricEnabled || hasPin

    fun clearPin() {
        prefs.edit().remove(KEY_PIN_SALT).remove(KEY_PIN_HASH).remove(KEY_PIN_ATTEMPTS).apply()
    }

    fun clear() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_REFRESH = "refresh"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_ORG = "org"
        const val KEY_BIO = "biometric_enabled"
        const val KEY_PIN_SALT = "pin_salt"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_PIN_ATTEMPTS = "pin_attempts"
    }
}
