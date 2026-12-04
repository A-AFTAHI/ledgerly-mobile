package com.ledgerly.mobile.security

import android.util.Base64
import org.json.JSONObject

object TokenUtils {

    /** Reads the subject claim from the session JWT. */
    fun subject(token: String?): String? {
        if (token == null) return null
        val parts = token.split(".")
        if (parts.size < 2) return null
        return try {
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP))
            JSONObject(payload).optString("sub", null)
        } catch (e: Exception) {
            null
        }
    }
}
