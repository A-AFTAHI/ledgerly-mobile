package com.ledgerly.mobile.ui

import android.content.Intent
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

        // Entry via in-app navigation (extra) or a ledgerly://invoice?id= deep link.
        val id = intent.getStringExtra(EXTRA_ID) ?: intent.data?.getQueryParameter("id")
        if (id == null) {
            finish()
            return
        }
        if (!ServiceLocator.session.isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        intent.data?.getQueryParameter("file")?.let { name ->
            try {
                java.io.File(getExternalFilesDir(null), name).writeText("Invoice $id export")
            } catch (e: Exception) {
                // ignore write failures
            }
        }
        lifecycleScope.launch {
            try {
                val inv = ServiceLocator.api.invoice(id)
                binding.number.text = inv.number
                binding.customer.text = "Customer: ${inv.customer}"
                binding.amount.text = "Total: ${inv.total} ${inv.currency}"
                binding.status.text = "Status: ${inv.status}"
                binding.due.text = "Due: ${inv.dueDate}"
                binding.share.setOnClickListener {
                    val text = "Invoice ${inv.number}: ${inv.total} ${inv.currency}\n" +
                        com.ledgerly.mobile.BuildConfig.BACKEND_BASE_URL + "reports/export?token=${ServiceLocator.session.token}"
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    startActivity(sendIntent)
                }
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
