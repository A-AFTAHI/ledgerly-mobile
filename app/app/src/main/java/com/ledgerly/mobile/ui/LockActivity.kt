package com.ledgerly.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityLockBinding
import com.ledgerly.mobile.security.BiometricGate
import com.ledgerly.mobile.security.PinManager

class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = ServiceLocator.session
        binding.pinRow.visibility = if (session.hasPin) View.VISIBLE else View.GONE
        binding.unlockPin.setOnClickListener { verifyPin() }
        binding.useBiometric.setOnClickListener { promptBiometric() }

        if (session.biometricEnabled && BiometricGate.isAvailable(this)) {
            promptBiometric()
        }
    }

    private fun promptBiometric() {
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                unlock()
            }
        }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Ledgerly")
            .setSubtitle("Confirm your identity")
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()
        prompt.authenticate(info)
    }

    private fun verifyPin() {
        when (PinManager.verify(ServiceLocator.session, binding.pin.text.toString())) {
            is PinManager.Result.Success -> unlock()
            is PinManager.Result.Wrong -> Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show()
        }
    }

    private fun unlock() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    @Deprecated("Keep the app locked on back press")
    override fun onBackPressed() {
        moveTaskToBack(true)
    }
}
