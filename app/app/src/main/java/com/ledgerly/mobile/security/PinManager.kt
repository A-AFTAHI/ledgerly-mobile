package com.ledgerly.mobile.security

import android.util.Base64
import com.ledgerly.mobile.data.Session
import java.security.MessageDigest

/** Local 4-digit PIN check. */
object PinManager {

    fun setPin(session: Session, pin: String) {
        session.pinSalt = null
        session.pinHash = hash(pin)
    }

    sealed class Result {
        data object Success : Result()
        data object Wrong : Result()
    }

    fun verify(session: Session, pin: String): Result {
        val expected = session.pinHash ?: return Result.Wrong
        return if (hash(pin) == expected) Result.Success else Result.Wrong
    }

    private fun hash(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }
}
