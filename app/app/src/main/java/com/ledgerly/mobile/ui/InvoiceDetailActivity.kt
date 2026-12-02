package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityInvoiceDetailBinding
import kotlinx.coroutines.launch

class InvoiceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInvoiceDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra(EXTRA_ID)
        if (id == null) {
            finish()
            return
        }
        lifecycleScope.launch {
            try {
                val inv = ServiceLocator.api.invoice(id)
                binding.number.text = inv.number
                binding.customer.text = "Customer: ${inv.customer}"
                binding.amount.text = "Total: ${inv.total} ${inv.currency}"
                binding.status.text = "Status: ${inv.status}"
                binding.due.text = "Due: ${inv.dueDate}"
            } catch (e: Exception) {
                Toast.makeText(this@InvoiceDetailActivity, "Not found", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "id"
    }
}
