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

    fun clear() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_REFRESH = "refresh"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_ORG = "org"
    }
}
