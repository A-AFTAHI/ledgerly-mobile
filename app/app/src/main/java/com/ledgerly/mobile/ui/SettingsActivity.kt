package com.ledgerly.mobile.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivitySettingsBinding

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

        binding.help.setOnClickListener { startActivity(Intent(this, HelpActivity::class.java)) }
        binding.logout.setOnClickListener {
            ServiceLocator.session.clear()
            startActivity(
                Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
            finish()
        }
    }
}
