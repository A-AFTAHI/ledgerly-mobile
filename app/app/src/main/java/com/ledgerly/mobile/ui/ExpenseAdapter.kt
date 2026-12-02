package com.ledgerly.mobile.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ledgerly.mobile.data.Expense
import com.ledgerly.mobile.databinding.ItemExpenseBinding

class ExpenseAdapter : RecyclerView.Adapter<ExpenseAdapter.VH>() {

    private val items = mutableListOf<Expense>()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<Expense>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemExpenseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = items[position]
        holder.binding.merchant.text = e.merchant
        holder.binding.amount.text = "${e.amount} ${e.currency}"
        holder.binding.category.text = e.category
        holder.binding.status.text = e.status
    }

    override fun getItemCount(): Int = items.size
}
