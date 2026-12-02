package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityPinBinding
import com.ledgerly.mobile.security.PinManager

class PinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.save.setOnClickListener {
            val pin = binding.pin.text.toString()
            val confirm = binding.confirm.text.toString()
            when {
                pin.length < 4 -> toast("PIN must be at least 4 digits")
                pin != confirm -> toast("PINs do not match")
                else -> {
                    PinManager.setPin(ServiceLocator.session, pin)
                    toast("PIN set")
                    finish()
                }
            }
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
