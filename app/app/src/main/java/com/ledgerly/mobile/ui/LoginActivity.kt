package com.ledgerly.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.data.LoginRequest
import com.ledgerly.mobile.data.ProfileCache
import com.ledgerly.mobile.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ServiceLocator.session.isLoggedIn) {
            if (ServiceLocator.session.lockEnabled) {
                startActivity(Intent(this, LockActivity::class.java))
                finish()
            } else {
                goMain()
            }
            return
        }
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.email.setText("demo@ledgerly.example")
        ServiceLocator.session.rememberedPassword?.let {
            binding.password.setText(it)
            binding.remember.isChecked = true
        }
        binding.signIn.setOnClickListener { doLogin() }
    }

    private fun doLogin() {
        val email = binding.email.text.toString().trim().lowercase()
        val password = binding.password.text.toString()
        binding.signIn.isEnabled = false
        lifecycleScope.launch {
            try {
                val res = ServiceLocator.api.login(LoginRequest(email, password))
                Log.d("LedgerlyAuth", "login ok for $email, token=${res.token}")
                ServiceLocator.session.apply {
                    token = res.token
                    refreshToken = res.refreshToken
                    saveUser(res.user.name, res.user.email, res.user.orgName)
                    rememberedPassword = if (binding.remember.isChecked) password else null
                    isPremium = res.user.orgName.contains("Acme", ignoreCase = true)
                }
                ProfileCache(this@LoginActivity).save(res.user)
                goMain()
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Sign in failed", Toast.LENGTH_SHORT).show()
                binding.signIn.isEnabled = true
            }
        }
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
