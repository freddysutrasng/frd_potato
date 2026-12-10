package com.example.frd_potato.Pinjaman

import android.content.DialogInterface
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potato.Home.pengajuan.PengajuanAdapter
import com.example.frd_potato.data.api.SupabaseApiClient
import com.example.frd_potato.data.model.PinjamanModel
import com.example.frd_potato.data.model.PinjamanRequest
import com.example.frd_potato.databinding.ActivityKelolaBinding
import com.example.frd_potato.databinding.DialogFormPinjamanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// CRUD tabel mobile.pinjaman (grand design layar 06 Ajukan Pinjaman)
class KelolaPinjamanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaBinding
    private var username = ""
    private var namaAnggota = ""

    private val daftarTenor = listOf(3, 6, 12)
    private val daftarKeperluan = listOf("Usaha", "Sekolah", "Kesehatan", "Pupuk", "Sembako", "Darurat")
    private val daftarStatus = listOf("Menunggu", "Disetujui", "Ditolak", "Lunas")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pinjaman Saya"
            setDisplayHomeAsUpEnabled(true)
        }

        // Anggota yang sedang login (disimpan saat Login)
        val userPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        username = userPref.getString("username", "") ?: ""
        namaAnggota = userPref.getString("nama", username) ?: username

        binding.rvData.layoutManager = LinearLayoutManager(this)
        binding.fabTambah.text = "Ajukan Pinjaman"
        binding.fabTambah.setOnClickListener { tampilkanForm(null) }

        loadData()
    }

    // READ: GET pinjaman milik anggota yang login
    private fun loadData() {
        lifecycleScope.launch {
            try {
                val daftar = SupabaseApiClient.pinjamanService.getPinjamanSaya("eq.$username")
                binding.rvData.adapter = PengajuanAdapter(daftar) { pinjaman -> tampilkanForm(pinjaman) }

                val totalAktif = daftar.filter { it.status == "Disetujui" }.sumOf { it.nominal }
                binding.tvRingkasan.text =
                    "${daftar.size} pengajuan · Pinjaman aktif Rp ${rupiah(totalAktif)}"
                binding.tvPetunjuk.text =
                    if (daftar.isEmpty()) "Belum ada pinjaman. Tekan Ajukan Pinjaman."
                    else "Ketuk data untuk mengubah atau menghapus"
            } catch (e: Exception) {
                binding.tvRingkasan.text = "Gagal memuat data dari server"
            }
        }
    }

    // Form dialog untuk CREATE (data = null) atau UPDATE (data berisi)
    private fun tampilkanForm(data: PinjamanModel?) {
        val form = DialogFormPinjamanBinding.inflate(layoutInflater)

        form.spTenor.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarTenor.map { "$it bulan" })
        form.spKeperluan.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarKeperluan)
        form.spStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarStatus)

        // Estimasi cicilan = nominal ÷ tenor (dibulatkan ke atas)
        fun hitungEstimasi() {
            val nominal = form.etNominal.text.toString().toLongOrNull() ?: 0L
            val tenor = daftarTenor[form.spTenor.selectedItemPosition]
            val cicilan = (nominal + tenor - 1) / tenor
            form.tvEstimasi.text = "Estimasi cicilan: Rp ${rupiah(cicilan)} / bulan"
        }
        form.etNominal.doAfterTextChanged { hitungEstimasi() }
        form.spTenor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = hitungEstimasi()
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Mode UBAH: isi form dengan data lama dan tampilkan pilihan status
        if (data != null) {
            form.etNominal.setText(data.nominal.toString())
            form.spTenor.setSelection(daftarTenor.indexOf(data.tenor).coerceAtLeast(0))
            form.spKeperluan.setSelection(daftarKeperluan.indexOf(data.keperluan).coerceAtLeast(0))
            form.spStatus.setSelection(daftarStatus.indexOf(data.status).coerceAtLeast(0))
            form.layoutStatus.visibility = View.VISIBLE
        }

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (data == null) "Ajukan Pinjaman" else "Ubah Pinjaman")
            .setView(form.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
        if (data != null) {
            builder.setNeutralButton("Hapus") { _, _ -> konfirmasiHapus(data) }
        }
        val dialog = builder.show()

        // Tombol Simpan dicek dulu supaya dialog tidak tertutup saat input salah
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val nominal = form.etNominal.text.toString().toLongOrNull()
            if (nominal == null || nominal <= 0) {
                form.layoutNominal.error = "Nominal wajib diisi"
                return@setOnClickListener
            }
            val request = PinjamanRequest(
                username = username,
                nama_anggota = namaAnggota,
                nominal = nominal,
                tenor = daftarTenor[form.spTenor.selectedItemPosition],
                keperluan = daftarKeperluan[form.spKeperluan.selectedItemPosition],
                status = if (data == null) "Menunggu" else daftarStatus[form.spStatus.selectedItemPosition]
            )
            simpan(data?.id, request)
            dialog.dismiss()
        }
    }

    // CREATE (POST) kalau id null, UPDATE (PATCH) kalau id ada
    private fun simpan(id: Long?, request: PinjamanRequest) {
        lifecycleScope.launch {
            try {
                val response =
                    if (id == null) SupabaseApiClient.pinjamanService.tambahPinjaman(request)
                    else SupabaseApiClient.pinjamanService.ubahPinjaman("eq.$id", request)

                if (response.isSuccessful) {
                    Toast.makeText(this@KelolaPinjamanActivity, "Data tersimpan", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this@KelolaPinjamanActivity, "Gagal menyimpan (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@KelolaPinjamanActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun konfirmasiHapus(data: PinjamanModel) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus pinjaman?")
            .setMessage("Pinjaman Rp ${rupiah(data.nominal)} (${data.keperluan}) akan dihapus.")
            .setPositiveButton("Hapus") { _, _ -> hapus(data.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    // DELETE: hapus berdasarkan id
    private fun hapus(id: Long) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.pinjamanService.hapusPinjaman("eq.$id")
                if (response.isSuccessful) {
                    Toast.makeText(this@KelolaPinjamanActivity, "Data dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this@KelolaPinjamanActivity, "Gagal menghapus (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@KelolaPinjamanActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun rupiah(angka: Long): String =
        NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(angka)

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}