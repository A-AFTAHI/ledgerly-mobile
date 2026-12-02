package com.ledgerly.mobile.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityExpensesBinding
import kotlinx.coroutines.launch

class ExpensesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpensesBinding
    private val adapter = ExpenseAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpensesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.expenses.layoutManager = LinearLayoutManager(this)
        binding.expenses.adapter = adapter
        lifecycleScope.launch {
            try {
                adapter.submit(ServiceLocator.api.expenses().items)
            } catch (e: Exception) {
                Toast.makeText(this@ExpensesActivity, "Could not load expenses", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
