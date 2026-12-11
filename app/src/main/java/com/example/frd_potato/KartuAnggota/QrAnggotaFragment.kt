package com.example.frd_potato.KartuAnggota

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.frd_potato.databinding.FragmentQrAnggotaBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

// Tab 3: QR Anggota — membuat QR Code dari kode anggota dengan ZXing
class QrAnggotaFragment : Fragment() {
    private var _binding: FragmentQrAnggotaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = FragmentQrAnggotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Isi otomatis dengan username anggota yang sedang login
        val userPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = userPref.getString("username", "") ?: ""
        if (username.isNotEmpty()) {
            binding.etIsiQr.setText("SIKSP-ANGGOTA:$username")
        }

        binding.btnBuatQr.setOnClickListener {
            val text = binding.etIsiQr.text.toString().trim()
            if (text.isEmpty()) {
                binding.layoutIsiQr.error = "Isi QR Code wajib diisi"
                return@setOnClickListener
            }
            binding.layoutIsiQr.error = null
            binding.ivQrAnggota.setImageBitmap(createQR(text))
            binding.tvKeteranganQr.text = "Isi QR: $text"
        }
    }

    // Mengubah teks menjadi gambar QR Code 500 x 500 piksel
    private fun createQR(text: String): Bitmap {
        val writer = QRCodeWriter()
        val matrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            500,
            500,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )
        return Bitmap.createBitmap(500, 500, Bitmap.Config.RGB_565).apply {
            for (x in 0 until 500) {
                for (y in 0 until 500) {
                    setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}