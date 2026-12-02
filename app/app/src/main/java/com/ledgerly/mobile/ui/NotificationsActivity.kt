package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityNotificationsBinding
import kotlinx.coroutines.launch

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private val adapter = NotificationAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.notifications.layoutManager = LinearLayoutManager(this)
        binding.notifications.adapter = adapter
        lifecycleScope.launch {
            try {
                adapter.submit(ServiceLocator.api.notifications().items)
            } catch (e: Exception) {
                Toast.makeText(this@NotificationsActivity, "Could not load notifications", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
