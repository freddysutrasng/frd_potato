package com.example.frd_potato.Simpanan

import android.content.DialogInterface
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potato.data.api.SupabaseApiClient
import com.example.frd_potato.data.model.SimpananModel
import com.example.frd_potato.data.model.SimpananRequest
import com.example.frd_potato.databinding.ActivityKelolaBinding
import com.example.frd_potato.databinding.DialogFormSimpananBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// CRUD tabel mobile.simpanan (grand design layar 05 Simpanan: setor / tarik)
class KelolaSimpananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaBinding
    private var username = ""
    private var namaAnggota = ""
    private var saldo = 0L
    private var sudahBukaFormAwal = false

    private val daftarTipe = listOf("Setor", "Tarik")
    private val daftarJenis = listOf("Pokok", "Wajib", "Sukarela")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Simpanan Saya"
            setDisplayHomeAsUpEnabled(true)
        }

        val userPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        username = userPref.getString("username", "") ?: ""
        namaAnggota = userPref.getString("nama", username) ?: username

        binding.rvData.layoutManager = LinearLayoutManager(this)
        binding.fabTambah.text = "Transaksi Baru"
        binding.fabTambah.setOnClickListener { tampilkanForm(null, "Setor") }

        loadData()
    }

    // READ: GET transaksi simpanan milik anggota yang login
    private fun loadData() {
        lifecycleScope.launch {
            try {
                val daftar = SupabaseApiClient.simpananService.getSimpananSaya("eq.$username")
                binding.rvData.adapter = SimpananAdapter(daftar) { simpanan -> tampilkanForm(simpanan, simpanan.tipe) }

                // Saldo = total setor - total tarik
                saldo = daftar.sumOf { if (it.tipe == "Setor") it.nominal else -it.nominal }
                binding.tvRingkasan.text = "Saldo simpanan: Rp ${rupiah(saldo)}"
                binding.tvPetunjuk.text =
                    if (daftar.isEmpty()) "Belum ada transaksi. Tekan Transaksi Baru."
                    else "${daftar.size} transaksi · ketuk untuk mengubah atau menghapus"

                // Kalau dibuka dari tombol Setor/Tarik di Beranda, langsung tampilkan form
                val tipeAwal = intent.getStringExtra("tipe")
                if (tipeAwal != null && !sudahBukaFormAwal) {
                    sudahBukaFormAwal = true
                    tampilkanForm(null, tipeAwal)
                }
            } catch (e: Exception) {
                binding.tvRingkasan.text = "Gagal memuat data dari server"
            }
        }
    }

    // Form dialog untuk CREATE (data = null) atau UPDATE (data berisi)
    private fun tampilkanForm(data: SimpananModel?, tipeAwal: String) {
        val form = DialogFormSimpananBinding.inflate(layoutInflater)
        form.spTipe.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarTipe)
        form.spJenis.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarJenis)
        form.spTipe.setSelection(daftarTipe.indexOf(tipeAwal).coerceAtLeast(0))

        if (data != null) {
            form.spJenis.setSelection(daftarJenis.indexOf(data.jenis).coerceAtLeast(0))
            form.etNominal.setText(data.nominal.toString())
            form.etKeterangan.setText(data.keterangan ?: "")
        }

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (data == null) "Transaksi Simpanan" else "Ubah Transaksi")
            .setView(form.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
        if (data != null) {
            builder.setNeutralButton("Hapus") { _, _ -> konfirmasiHapus(data) }
        }
        val dialog = builder.show()

        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val nominal = form.etNominal.text.toString().toLongOrNull()
            val tipe = daftarTipe[form.spTipe.selectedItemPosition]
            if (nominal == null || nominal <= 0) {
                form.layoutNominal.error = "Nominal wajib diisi"
                return@setOnClickListener
            }
            // Penarikan baru tidak boleh melebihi saldo
            if (data == null && tipe == "Tarik" && nominal > saldo) {
                form.layoutNominal.error = "Saldo tidak cukup (Rp ${rupiah(saldo)})"
                return@setOnClickListener
            }
            val request = SimpananRequest(
                username = username,
                nama_anggota = namaAnggota,
                jenis = daftarJenis[form.spJenis.selectedItemPosition],
                tipe = tipe,
                nominal = nominal,
                keterangan = form.etKeterangan.text.toString().trim()
            )
            simpan(data?.id, request)
            dialog.dismiss()
        }
    }

    // CREATE (POST) kalau id null, UPDATE (PATCH) kalau id ada
    private fun simpan(id: Long?, request: SimpananRequest) {
        lifecycleScope.launch {
            try {
                val response =
                    if (id == null) SupabaseApiClient.simpananService.tambahSimpanan(request)
                    else SupabaseApiClient.simpananService.ubahSimpanan("eq.$id", request)

                if (response.isSuccessful) {
                    Toast.makeText(this@KelolaSimpananActivity, "Transaksi tersimpan", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this@KelolaSimpananActivity, "Gagal menyimpan (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@KelolaSimpananActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun konfirmasiHapus(data: SimpananModel) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus transaksi?")
            .setMessage("${data.tipe} Simpanan ${data.jenis} Rp ${rupiah(data.nominal)} akan dihapus.")
            .setPositiveButton("Hapus") { _, _ -> hapus(data.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    // DELETE: hapus berdasarkan id
    private fun hapus(id: Long) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.simpananService.hapusSimpanan("eq.$id")
                if (response.isSuccessful) {
                    Toast.makeText(this@KelolaSimpananActivity, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this@KelolaSimpananActivity, "Gagal menghapus (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@KelolaSimpananActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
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