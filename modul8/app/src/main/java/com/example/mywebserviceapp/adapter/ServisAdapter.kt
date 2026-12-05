package com.example.mywebserviceapp.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mywebserviceapp.R
import com.example.mywebserviceapp.ServisItem
import com.google.android.material.button.MaterialButton

class ServisAdapter(
    private var items: List<ServisItem>,
    private val onEditClick: (ServisItem) -> Unit,
    private val onDeleteClick: (ServisItem) -> Unit
) : RecyclerView.Adapter<ServisAdapter.ServisViewHolder>() {

    inner class ServisViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPerangkat: TextView = itemView.findViewById(R.id.tvPerangkat)
        val tvStatusServis: TextView = itemView.findViewById(R.id.tvStatusServis)
        val tvNamaPelanggan: TextView = itemView.findViewById(R.id.tvNamaPelanggan)
        val tvKeluhan: TextView = itemView.findViewById(R.id.tvKeluhan)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnHapus: MaterialButton = itemView.findViewById(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServisViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_servis, parent, false)
        return ServisViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServisViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvPerangkat.text = item.perangkat
        holder.tvStatusServis.text = item.statusServis
        holder.tvNamaPelanggan.text = context.getString(R.string.label_pelanggan_format, item.namaPelanggan)
        holder.tvKeluhan.text = context.getString(R.string.label_keluhan_format, item.keluhan)

        val (bgColorRes, textColorRes) = when {
            item.statusServis.equals("Selesai", ignoreCase = true) ->
                R.color.badge_selesai_bg to R.color.badge_selesai_text
            item.statusServis.equals("Dikerjakan", ignoreCase = true) ->
                R.color.badge_dikerjakan_bg to R.color.badge_dikerjakan_text
            else ->
                R.color.badge_menunggu_bg to R.color.badge_menunggu_text
        }

        holder.tvStatusServis.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes))
        holder.tvStatusServis.setTextColor(ContextCompat.getColor(context, textColorRes))

        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnHapus.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<ServisItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
