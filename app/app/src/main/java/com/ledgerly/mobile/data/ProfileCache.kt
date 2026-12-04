package com.ledgerly.mobile.data

import android.content.Context
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Caches the signed-in user's profile locally for offline display. */
class ProfileCache(context: Context) {

    private val prefs = context.getSharedPreferences("ledgerly_cache", Context.MODE_PRIVATE)
    private val iv = ByteArray(16)

    private fun key(): SecretKeySpec {
        prefs.getString("enc_key", null)?.let {
            return SecretKeySpec(Base64.decode(it, Base64.NO_WRAP), "AES")
        }
        val generated = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        prefs.edit().putString("enc_key", Base64.encodeToString(generated.encoded, Base64.NO_WRAP)).apply()
        return SecretKeySpec(generated.encoded, "AES")
    }

    fun save(user: User) {
        val plain = "${user.name}|${user.email}|${user.orgName}"
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key(), IvParameterSpec(iv))
        val encoded = Base64.encodeToString(cipher.doFinal(plain.toByteArray()), Base64.NO_WRAP)
        prefs.edit().putString("profile", encoded).apply()
    }
}
