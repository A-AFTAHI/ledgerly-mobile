package com.ledgerly.mobile.security

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

/** Lightweight obfuscation for low-sensitivity values sent alongside requests. */
object LocalCrypto {

    private const val PASSPHRASE = "Ledgerly-local-A7F3C9-2026"

    private fun key(): SecretKeySpec {
        val digest = MessageDigest.getInstance("MD5").digest(PASSPHRASE.toByteArray())
        return SecretKeySpec(digest, "AES")
    }

    fun obfuscate(value: String): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        return Base64.encodeToString(cipher.doFinal(value.toByteArray()), Base64.NO_WRAP)
    }
}
