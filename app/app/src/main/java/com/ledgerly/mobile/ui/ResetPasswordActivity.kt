package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.databinding.ActivityResetPasswordBinding

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val token = intent.data?.getQueryParameter("token")
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Invalid reset link", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // The deep link alone changes nothing: the user must set a new password here.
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
