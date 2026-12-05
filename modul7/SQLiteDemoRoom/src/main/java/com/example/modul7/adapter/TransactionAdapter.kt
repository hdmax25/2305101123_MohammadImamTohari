package com.example.modul7.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.modul7.R
import com.example.modul7.model.Transaction
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val transactions: MutableList<Transaction>,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private val rupiahFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("in", "ID"))

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivTipeIcon: ImageView = itemView.findViewById(R.id.ivTipeIcon)
        val tvJudul: TextView = itemView.findViewById(R.id.tvJudul)
        val tvNominal: TextView = itemView.findViewById(R.id.tvNominal)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = transactions[position]
        val context = holder.itemView.context
        val isIncome = item.tipe == Transaction.TIPE_PEMASUKAN

        holder.tvJudul.text = item.judul
        holder.tvKategori.text = item.kategori
        holder.tvTanggal.text = item.tanggal

        val formattedAmount = rupiahFormat.format(item.nominal)
        if (isIncome) {
            holder.tvNominal.text = "+ Rp $formattedAmount"
            holder.tvNominal.setTextColor(ContextCompat.getColor(context, R.color.income_green))
            holder.ivTipeIcon.setImageResource(R.drawable.ic_income)
            holder.ivTipeIcon.setBackgroundColor(ContextCompat.getColor(context, R.color.income_green_bg))
        } else {
            holder.tvNominal.text = "- Rp $formattedAmount"
            holder.tvNominal.setTextColor(ContextCompat.getColor(context, R.color.expense_red))
            holder.ivTipeIcon.setImageResource(R.drawable.ic_expense)
            holder.ivTipeIcon.setBackgroundColor(ContextCompat.getColor(context, R.color.expense_red_bg))
        }

        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newList: List<Transaction>) {
        transactions.clear()
        transactions.addAll(newList)
        notifyDataSetChanged()
    }
}
