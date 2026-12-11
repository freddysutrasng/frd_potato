package com.example.frd_potato.KartuAnggota

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

// Mengatur Fragment mana yang tampil di setiap tab Kartu Anggota
class KartuAnggotaTabAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // Jumlah tab = 3 (Foto Bukti, Scan Kartu, QR Anggota)
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FotoBuktiFragment()
            1 -> ScanKartuFragment()
            2 -> QrAnggotaFragment()
            else -> throw IllegalStateException("Posisi tab tidak valid")
        }
    }
}