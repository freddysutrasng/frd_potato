package com.example.frd_potato

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.frd_potato.data.api.HashUtil
import com.example.frd_potato.data.api.SupabaseApiClient
import com.example.frd_potato.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            // Hapus pesan error lama
            binding.layoutUsername.error = null
            binding.layoutPassword.error = null

            // CEK: username dan password tidak boleh kosong
            if (username.isEmpty()) {
                binding.layoutUsername.error = "Username wajib diisi"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.layoutPassword.error = "Password wajib diisi"
                return@setOnClickListener
            }

            // Cek ke tabel users di Supabase (tidak ada lagi akun default dari kode)
            loginKeSupabase(username, password)
        }

        // Tombol Register With Gmail -> halaman input email
        binding.btnRegisterGmail.setOnClickListener {
            startActivity(Intent(this, EmailInputActivity::class.java))
        }

        // Link "Daftar di sini" juga lewat halaman input email
        binding.tvDaftar.setOnClickListener {
            startActivity(Intent(this, EmailInputActivity::class.java))
        }
    }

    // Login: GET tabel users dengan username + password_hash yang cocok
    private fun loginKeSupabase(username: String, password: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Memeriksa akun..."

        lifecycleScope.launch {
            try {
                val hasil = SupabaseApiClient.userService.login(
                    username = "eq.$username",
                    passwordHash = "eq.${HashUtil.sha256(password)}"
                )

                if (hasil.isNotEmpty()) {
                    // Akun ditemukan -> simpan status login
                    val akun = hasil[0]
                    val editor = getSharedPreferences("user_pref", MODE_PRIVATE).edit()
                    editor.putBoolean("isLogin", true)
                    editor.putLong("userId", akun.id)
                    editor.putString("username", akun.username)
                    editor.putString("nama", akun.nama)
                    editor.putString("email", akun.email)
                    editor.putString("role", akun.role)
                    editor.apply()

                    startActivity(Intent(this@AuthActivity, BaseActivity::class.java))
                    finish() // Login ditutup agar tombol back tidak kembali ke sini
                } else {
                    // Tidak ada akun yang cocok
                    tampilkanGagal("Username atau password salah. Belum punya akun? Daftar dulu lewat Register With Gmail.")
                }
            } catch (e: Exception) {
                tampilkanGagal("Tidak bisa terhubung ke server. Periksa koneksi internet.")
            } finally {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Masuk"
            }
        }
    }

    private fun tampilkanGagal(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}