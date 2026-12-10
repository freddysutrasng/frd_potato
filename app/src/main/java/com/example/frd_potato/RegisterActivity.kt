package com.example.frd_potato

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.frd_potato.data.api.HashUtil
import com.example.frd_potato.data.api.SupabaseApiClient
import com.example.frd_potato.data.model.UserRequest
import com.example.frd_potato.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar + tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Registrasi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // Ambil email yang dikirim dari halaman Register With Gmail
        val email = intent.getStringExtra("email") ?: ""
        binding.etEmail.setText(email)

        binding.btnDaftar.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            binding.layoutNama.error = null
            binding.layoutUsername.error = null
            binding.layoutPassword.error = null

            // VALIDASI 1: semua field wajib diisi
            if (nama.isEmpty()) {
                binding.layoutNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                binding.layoutEmail.error = "Email kosong, ulangi dari Register With Gmail"
                return@setOnClickListener
            }
            if (username.isEmpty()) {
                binding.layoutUsername.error = "Username wajib diisi"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.layoutPassword.error = "Password wajib diisi"
                return@setOnClickListener
            }

            // VALIDASI 2: username tidak boleh mengandung spasi
            if (username.contains(" ")) {
                binding.layoutUsername.error = "Username tidak boleh mengandung spasi"
                return@setOnClickListener
            }

            // VALIDASI 3: password minimal 6 karakter
            if (password.length < 6) {
                binding.layoutPassword.error = "Password minimal 6 karakter"
                return@setOnClickListener
            }

            // Lolos validasi -> kirim data ke tabel users di Supabase (POST)
            daftarKeSupabase(nama, email, username, password)
        }
    }

    // Pertemuan 12: Register -> INSERT ke tabel mobile.users
    private fun daftarKeSupabase(nama: String, email: String, username: String, password: String) {
        binding.btnDaftar.isEnabled = false
        binding.btnDaftar.text = "Mendaftarkan..."

        lifecycleScope.launch {
            try {
                val dataUser = UserRequest(
                    nama = nama,
                    email = email,
                    username = username,
                    password_hash = HashUtil.sha256(password) // password tidak disimpan mentah
                )
                val response = SupabaseApiClient.userService.register(dataUser)

                when {
                    // 201 Created -> berhasil masuk ke tabel users
                    response.isSuccessful -> {
                        val intentBerhasil = Intent(this@RegisterActivity, RegisterSuccessActivity::class.java)
                        intentBerhasil.putExtra("nama", nama)
                        intentBerhasil.putExtra("email", email)
                        intentBerhasil.putExtra("username", username)
                        startActivity(intentBerhasil)
                        finish() // halaman Registrasi ditutup
                    }
                    // 409 Conflict -> username sudah ada di tabel users
                    response.code() == 409 -> {
                        binding.layoutUsername.error = "Username sudah dipakai"
                    }
                    else -> {
                        Toast.makeText(this@RegisterActivity, "Gagal daftar (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnDaftar.isEnabled = true
                binding.btnDaftar.text = "Registrasi"
            }
        }
    }

    // Agar tombol back di Toolbar berfungsi
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}