package com.ledgerly.mobile.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ledgerly.mobile.data.Invoice
import com.ledgerly.mobile.databinding.ItemInvoiceBinding

class InvoiceAdapter(
    private val onClick: (Invoice) -> Unit,
) : RecyclerView.Adapter<InvoiceAdapter.VH>() {

    private val items = mutableListOf<Invoice>()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<Invoice>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemInvoiceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemInvoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val inv = items[position]
        holder.binding.number.text = inv.number
        holder.binding.customer.text = inv.customer
        holder.binding.amount.text = "${inv.total} ${inv.currency}"
        holder.binding.status.text = inv.status
        holder.binding.root.setOnClickListener { onClick(inv) }
    }

    override fun getItemCount(): Int = items.size
}
