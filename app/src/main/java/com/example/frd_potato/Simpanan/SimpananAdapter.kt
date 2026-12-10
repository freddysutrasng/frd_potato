package com.example.frd_potato.Simpanan

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.frd_potato.R
import com.example.frd_potato.data.model.SimpananModel
import com.example.frd_potato.databinding.ItemSimpananBinding
import java.text.NumberFormat
import java.util.Locale

class SimpananAdapter(
    private val items: List<SimpananModel>,
    private val onItemClick: (SimpananModel) -> Unit
) : RecyclerView.Adapter<SimpananAdapter.SimpananViewHolder>() {

    inner class SimpananViewHolder(val binding: ItemSimpananBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SimpananViewHolder {
        val binding = ItemSimpananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SimpananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SimpananViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(item.nominal)
        val setor = item.tipe == "Setor"

        holder.binding.tvJudul.text = "${item.tipe} · Simpanan ${item.jenis}"
        holder.binding.tvKeterangan.text =
            "${item.created_at.take(10)}" + (if (item.keterangan.isNullOrBlank()) "" else " · ${item.keterangan}")

        // Setor = hijau (+), Tarik = merah (−)
        holder.binding.tvNominal.text = if (setor) "+ Rp $rupiah" else "− Rp $rupiah"
        holder.binding.tvNominal.setTextColor(
            ContextCompat.getColor(context, if (setor) R.color.hijau_tua else R.color.merah)
        )
        holder.binding.imgTipe.setImageResource(if (setor) R.drawable.ic_setor else R.drawable.ic_tarik)
        holder.binding.imgTipe.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (setor) R.color.hijau_tua else R.color.merah)
        )
        holder.binding.imgTipe.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (setor) R.color.hijau_muda else R.color.merah_muda)
        )

        // Ketuk item -> buka form ubah / hapus
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size
}