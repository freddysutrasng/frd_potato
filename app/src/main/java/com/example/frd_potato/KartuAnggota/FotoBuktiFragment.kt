package com.example.frd_potato.KartuAnggota

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.frd_potato.databinding.FragmentFotoBuktiBinding

// Tab 1: Foto Bukti — foto bukti setoran / KTP anggota, disimpan ke galeri (Pictures/SI-KSP)
class FotoBuktiFragment : Fragment() {
    private var _binding: FragmentFotoBuktiBinding? = null
    private val binding get() = _binding!!

    // Alamat file foto yang sedang diambil (Penting!)
    private var currentPhotoUri: Uri? = null

    // Menangani hasil dari aplikasi kamera
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoUri?.let { uri ->
                binding.ivFotoBukti.setImageURI(uri)
                // Refresh galeri
                context?.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri))
                Toast.makeText(context, "Foto tersimpan di galeri (Pictures/SI-KSP)", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Batal memotret -> hapus file kosong yang sudah terlanjur dibuat di galeri
            currentPhotoUri?.let { uri -> requireContext().contentResolver.delete(uri, null, null) }
            currentPhotoUri = null
        }
    }

    // Menangani jawaban dialog izin kamera
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(context, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = FragmentFotoBuktiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAmbilFoto.setOnClickListener {
            if (hasCameraPermission()) {
                openCamera()
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Hapus binding saat view dihancurkan untuk mencegah memory leak
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Cek apakah izin kamera sudah diberikan
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Membuka aplikasi kamera dan menyimpan hasilnya ke currentPhotoUri
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        // Generate alamat tempat penyimpanan dan nama foto
        currentPhotoUri = createGalleryPhotoUri()

        intent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri)
        try {
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Aplikasi kamera tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    // Membuat file kosong di galeri: Pictures/SI-KSP/BUKTI_<waktu>.jpg
    private fun createGalleryPhotoUri(): Uri {
        val folderName = "SI-KSP"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "BUKTI_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            // RELATIVE_PATH hanya ada di Android 10 (API 29) ke atas, project ini minSdk 27
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/$folderName")
            }
        }
        return requireContext().contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw RuntimeException("Gagal membuat URI MediaStore")
    }
}