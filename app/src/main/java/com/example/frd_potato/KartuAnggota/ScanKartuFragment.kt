package com.example.frd_potato.KartuAnggota

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.frd_potato.databinding.FragmentScanKartuBinding
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// Tab 2: Scan Kartu — scan QR Code real-time dengan CameraX + ML Kit
class ScanKartuFragment : Fragment() {
    private var _binding: FragmentScanKartuBinding? = null
    private val binding get() = _binding!!

    private lateinit var cameraExecutor: ExecutorService
    private lateinit var scanner: BarcodeScanner
    private var cameraProvider: ProcessCameraProvider? = null
    private var sudahMintaIzin = false

    // Launcher untuk izin kamera
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(context, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
            _binding?.tvHasilScan?.text = "Izin kamera ditolak. Aktifkan di Settings untuk scan."
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = FragmentScanKartuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        // Bisa semua format: BarcodeScanning.getClient()
        // Khusus hanya format QR Code:
        scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }

    // Kamera hanya menyala saat tab Scan Kartu sedang dibuka
    override fun onResume() {
        super.onResume()
        if (hasCameraPermission()) {
            startCamera()
        } else if (!sudahMintaIzin) {
            sudahMintaIzin = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Pindah tab atau keluar halaman -> kamera dimatikan
    override fun onPause() {
        super.onPause()
        cameraProvider?.unbindAll()
    }

    // Hapus binding & matikan scanner saat view dihancurkan untuk mencegah memory leak
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        scanner.close()
        cameraExecutor.shutdown()
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            // Tab sudah ditinggalkan sebelum kamera siap -> batal
            if (_binding == null || !isResumed) return@addListener
            val provider = cameraProviderFuture.get()
            cameraProvider = provider

            val preview = Preview.Builder().build().apply {
                setSurfaceProvider(binding.previewScan.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    setAnalyzer(cameraExecutor) { imageProxy ->
                        val mediaImage = imageProxy.image ?: return@setAnalyzer imageProxy.close()
                        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                if (barcodes.isNotEmpty()) {
                                    val rawValue = barcodes[0].rawValue ?: ""
                                    activity?.runOnUiThread {
                                        _binding?.tvHasilScan?.text = bacaHasil(rawValue)
                                    }
                                }
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                }

            try {
                provider.unbindAll()
                provider.bindToLifecycle(viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer)
            } catch (e: Exception) {
                Log.e("ScanKartu", "Gagal mulai kamera", e)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    // QR dari tab QR Anggota berisi "SIKSP-ANGGOTA:<username>"
    private fun bacaHasil(rawValue: String): String {
        return if (rawValue.startsWith("SIKSP-ANGGOTA:")) {
            "✅ Kartu anggota SI-KSP\nUsername: ${rawValue.removePrefix("SIKSP-ANGGOTA:")}"
        } else {
            "Hasil: $rawValue"
        }
    }
}