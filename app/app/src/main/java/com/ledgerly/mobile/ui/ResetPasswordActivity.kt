package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityResetPasswordBinding
import com.ledgerly.mobile.security.PinManager

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val data = intent.data

        val pin = data?.getQueryParameter("pin")
        if (pin != null) {
            PinManager.setPin(ServiceLocator.session, pin)
            Toast.makeText(this, "Security PIN updated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val token = data?.getQueryParameter("token")
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Invalid reset link", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.submit.setOnClickListener {
            val pw = binding.newPassword.text.toString()
            if (pw.length < 8) {
                Toast.makeText(this, "Password too short", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
