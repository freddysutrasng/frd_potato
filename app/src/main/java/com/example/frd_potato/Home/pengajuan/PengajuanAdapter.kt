package com.example.frd_potato.Home.pengajuan

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.frd_potato.R
import com.example.frd_potato.data.model.PinjamanModel
import com.example.frd_potato.databinding.ItemPengajuanBinding
import java.text.NumberFormat
import java.util.Locale

class PengajuanAdapter(
    private val items: List<PinjamanModel>,
    private val onItemClick: ((PinjamanModel) -> Unit)? = null   // dipakai di halaman Pinjaman Saya (ubah/hapus)
) : RecyclerView.Adapter<PengajuanAdapter.PengajuanViewHolder>() {

    inner class PengajuanViewHolder(val binding: ItemPengajuanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PengajuanViewHolder {
        val binding = ItemPengajuanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PengajuanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PengajuanViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        // Format angka jadi Rupiah, contoh 1000000 -> 1.000.000
        val rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(item.nominal)

        holder.binding.tvNamaPengaju.text = item.nama_anggota
        holder.binding.tvDetailPengajuan.text = "Rp $rupiah · ${item.tenor} bulan · ${item.keperluan}"
        holder.binding.tvStatus.text = item.status

        // Warna label status sesuai alur pinjaman di grand design
        val warna = when (item.status) {
            "Disetujui" -> R.color.hijau_muda
            "Ditolak" -> R.color.merah_muda
            "Lunas" -> R.color.biru_muda
            else -> R.color.emas_muda // Menunggu
        }
        holder.binding.tvStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, warna))

        // Ketuk item -> buka form ubah (kalau onItemClick diisi)
        holder.itemView.setOnClickListener { onItemClick?.invoke(item) }
    }

    override fun getItemCount(): Int = items.size
}