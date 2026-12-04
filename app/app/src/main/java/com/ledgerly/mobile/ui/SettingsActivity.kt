package com.ledgerly.mobile.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivitySettingsBinding
import com.ledgerly.mobile.security.BiometricGate

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val s = ServiceLocator.session
        binding.name.text = s.userName ?: ""
        binding.email.text = s.userEmail ?: ""
        binding.org.text = s.userOrg ?: ""

        binding.biometricSwitch.isChecked = s.biometricEnabled
        binding.biometricSwitch.setOnCheckedChangeListener { _, checked ->
            if (checked && !BiometricGate.isAvailable(this)) {
                Toast.makeText(this, "No biometrics enrolled on this device", Toast.LENGTH_SHORT).show()
                binding.biometricSwitch.isChecked = false
            } else {
                s.biometricEnabled = checked
            }
        }

        binding.setPin.setOnClickListener { startActivity(Intent(this, PinActivity::class.java)) }
        binding.copyToken.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("token", ServiceLocator.session.token ?: ""))
            Toast.makeText(this, "Diagnostic token copied", Toast.LENGTH_SHORT).show()
        }
        binding.help.setOnClickListener { startActivity(Intent(this, HelpActivity::class.java)) }
        binding.logout.setOnClickListener {
            ServiceLocator.session.token = null
            startActivity(
                Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
            finish()
        }
    }
}
