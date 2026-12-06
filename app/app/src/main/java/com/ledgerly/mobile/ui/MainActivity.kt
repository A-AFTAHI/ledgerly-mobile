package com.ledgerly.mobile.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ledgerly.mobile.R
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.data.Invoice
import com.ledgerly.mobile.data.InvoiceStore
import com.ledgerly.mobile.databinding.ActivityMainBinding
import com.ledgerly.mobile.security.TokenUtils
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val store by lazy { InvoiceStore(this) }
    private var allInvoices: List<Invoice> = emptyList()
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

        val session = ServiceLocator.session
        val identity = session.userName ?: TokenUtils.subject(session.token) ?: ""
        binding.greeting.text = getString(R.string.greeting, identity)

        binding.export.visibility = if (session.isPremium) View.VISIBLE else View.GONE
        binding.export.setOnClickListener {
            val url = com.ledgerly.mobile.BuildConfig.BACKEND_BASE_URL + "reports/export?token=${session.token}&format=pdf"
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Toast.makeText(this, "No browser available", Toast.LENGTH_SHORT).show()
            }
        }
        binding.search.doAfterTextChanged { text ->
            val q = text?.toString()?.trim().orEmpty()
            adapter.submit(if (q.isEmpty()) allInvoices else store.search(q))
        }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                val invoices = ServiceLocator.api.invoices().items
                allInvoices = invoices
                store.cache(invoices)
                Log.v("LedgerlyData", "loaded invoices=$invoices")
                adapter.submit(invoices)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Could not load invoices", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
