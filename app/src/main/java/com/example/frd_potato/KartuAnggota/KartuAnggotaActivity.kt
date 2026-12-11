package com.example.frd_potato.KartuAnggota

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.frd_potato.R
import com.example.frd_potato.databinding.ActivityKartuAnggotaBinding
import com.google.android.material.tabs.TabLayoutMediator

// Halaman Kartu Anggota: foto bukti, scan kartu, dan QR anggota
class KartuAnggotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKartuAnggotaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKartuAnggotaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar + tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kartu Anggota"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // 1. Pasang adapter ke ViewPager2
        binding.vpKartuAnggota.adapter = KartuAnggotaTabAdapter(this)

        // 2. Hubungkan TabLayout dengan ViewPager2 (judul + ikon tiap tab)
        TabLayoutMediator(binding.tabKartuAnggota, binding.vpKartuAnggota) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Foto Bukti"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_kamera)
                }
                1 -> {
                    tab.text = "Scan Kartu"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_scan)
                }
                2 -> {
                    tab.text = "QR Anggota"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_qrcode)
                }
            }
        }.attach()
    }

    // Tombol back di Toolbar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}