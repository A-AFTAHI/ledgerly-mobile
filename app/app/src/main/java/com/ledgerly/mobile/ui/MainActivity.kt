package com.ledgerly.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ledgerly.mobile.R
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = InvoiceAdapter { invoice ->
        startActivity(
            Intent(this, InvoiceDetailActivity::class.java).putExtra(InvoiceDetailActivity.EXTRA_ID, invoice.id)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.invoices.layoutManager = LinearLayoutManager(this)
        binding.invoices.adapter = adapter

        binding.settings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.help.setOnClickListener { startActivity(Intent(this, HelpActivity::class.java)) }
        binding.expenses.setOnClickListener { startActivity(Intent(this, ExpensesActivity::class.java)) }
        binding.notifications.setOnClickListener { startActivity(Intent(this, NotificationsActivity::class.java)) }

        binding.greeting.text = getString(R.string.greeting, ServiceLocator.session.userName ?: "")
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                adapter.submit(ServiceLocator.api.invoices().items)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Could not load invoices", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
