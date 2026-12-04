package com.ledgerly.mobile.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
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
                val items = ServiceLocator.api.notifications().items
                adapter.submit(items)
                if (items.isNotEmpty()) postSummary(items.size)
            } catch (e: Exception) {
                Toast.makeText(this@NotificationsActivity, "Could not load notifications", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun postSummary(count: Int) {
        val channelId = "ledgerly_sync"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Ledgerly", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val tapIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ledgerly")
            .setContentText("You have $count notifications")
            .setContentIntent(pending)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(1, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted; ignore.
        }
    }
}
