package com.ledgerly.mobile.security

import android.util.Base64
import com.ledgerly.mobile.data.Session
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Local PIN verification: PBKDF2-SHA256 with a random salt, constant-time comparison,
 * and lockout after repeated failures.
 */
object PinManager {

    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val MAX_ATTEMPTS = 5

    fun setPin(session: Session, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        session.pinSalt = b64(salt)
        session.pinHash = b64(pbkdf2(pin, salt))
        session.pinAttempts = 0
    }

    sealed class Result {
        data object Success : Result()
        data class Wrong(val remaining: Int) : Result()
        data object LockedOut : Result()
    }

    fun verify(session: Session, pin: String): Result {
        val saltB64 = session.pinSalt ?: return Result.Wrong(MAX_ATTEMPTS)
        val expected = session.pinHash ?: return Result.Wrong(MAX_ATTEMPTS)
        if (session.pinAttempts >= MAX_ATTEMPTS) return Result.LockedOut

        val actual = b64(pbkdf2(pin, unb64(saltB64)))
        return if (MessageDigest.isEqual(actual.toByteArray(), expected.toByteArray())) {
            session.pinAttempts = 0
            Result.Success
        } else {
            session.pinAttempts += 1
            if (session.pinAttempts >= MAX_ATTEMPTS) Result.LockedOut
            else Result.Wrong(MAX_ATTEMPTS - session.pinAttempts)
        }
    }

    private fun pbkdf2(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun b64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun unb64(s: String): ByteArray = Base64.decode(s, Base64.NO_WRAP)
}
