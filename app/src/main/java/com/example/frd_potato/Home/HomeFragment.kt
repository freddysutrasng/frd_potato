package com.example.frd_potato.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potato.Home.pengajuan.PengajuanAdapter
import com.example.frd_potato.KartuAnggota.KartuAnggotaActivity
import com.example.frd_potato.Layanan.LayananActivity
import com.example.frd_potato.Message.MessageActivity
import com.example.frd_potato.Onboarding.OnboardingActivity
import com.example.frd_potato.Pinjaman.KelolaPinjamanActivity
import com.example.frd_potato.R
import com.example.frd_potato.Simpanan.KelolaSimpananActivity
import com.example.frd_potato.WebViewActivity
import com.example.frd_potato.data.api.KursApiClient
import com.example.frd_potato.data.api.SupabaseApiClient
import com.example.frd_potato.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// Fragment Beranda (halaman pertama setelah login)
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Toolbar di Fragment (judul sudah ditulis di XML: logo + SI-KSP)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayShowTitleEnabled(false)

        // Aktifkan option menu (ikon lonceng + ⓘ) milik Fragment ini
        setHasOptionsMenu(true)

        // Ambil nama yang disimpan saat login
        val sharedPref = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("nama", "Anggota")
        binding.tvSapaan.text = "Halo, $nama 👋"

        // Tombol ke halaman web
        binding.btnWebView.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }
        // Kartu Anggota: foto bukti, scan kartu, QR anggota
        binding.btnKartuAnggota.setOnClickListener {
            startActivity(Intent(requireContext(), KartuAnggotaActivity::class.java))
        }

        // ===== Menu Cepat (GridLayout 4 kolom, sesuai grand design) =====
        // Baris 1: Setor, Tarik, Pinjam, Angsuran
        // Setor / Tarik -> CRUD tabel simpanan (Supabase)
        binding.menuSetor.setOnClickListener { bukaSimpanan("Setor") }
        binding.menuTarik.setOnClickListener { bukaSimpanan("Tarik") }
        // Pinjam -> CRUD tabel pinjaman (Supabase)
        binding.menuPinjam.setOnClickListener {
            startActivity(Intent(requireContext(), KelolaPinjamanActivity::class.java))
        }
        binding.menuAngsuran.setOnClickListener { pindahMenu(R.id.pinjaman) }

        // Baris 2: Riwayat, Pesan, Layanan, Panduan
        binding.menuRiwayat.setOnClickListener { pindahMenu(R.id.riwayat) }
        binding.menuPesan.setOnClickListener {
            startActivity(Intent(requireContext(), MessageActivity::class.java))
        }
        binding.menuLayanan.setOnClickListener { bukaLayanan(2) }   // tab Layanan
        binding.menuPanduan.setOnClickListener { bukaPanduan() }

        // ===== Pertemuan 12: ambil data dari REST API =====
        loadKurs()

        // Tombol Refresh memanggil API kurs lagi
        binding.btnRefreshKurs.setOnClickListener { loadKurs() }
    }

    // Dipanggil setiap Beranda tampil lagi (misalnya setelah kembali dari halaman Pinjaman Saya)
    override fun onResume() {
        super.onResume()
        loadPengajuanTerbaru()
    }

    // Membuka halaman Simpanan Saya dan langsung menampilkan form Setor / Tarik
    private fun bukaSimpanan(tipe: String) {
        val intent = Intent(requireContext(), KelolaSimpananActivity::class.java)
        intent.putExtra("tipe", tipe)
        startActivity(intent)
    }

    // GET kurs USD -> IDR dari api.frankfurter.dev (Retrofit)
    private fun loadKurs() {
        binding.tvKurs.text = "Memuat kurs..."
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val kurs = KursApiClient.apiService.getKurs()
                val rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
                    .apply { maximumFractionDigits = 0 }
                    .format(kurs.rate)
                binding.tvKurs.text = "1 ${kurs.base} = Rp $rupiah"
                binding.tvTanggalKurs.text = "Per tanggal ${kurs.date} · memengaruhi harga CPO/TBS"
            } catch (e: Exception) {
                binding.tvKurs.text = "Gagal mengambil kurs."
                binding.tvTanggalKurs.text = "Periksa koneksi internet, lalu tekan Refresh."
            }
        }
    }

    // GET 5 pengajuan pinjaman terbaru dari tabel mobile.pinjaman di Supabase (Retrofit)
    private fun loadPengajuanTerbaru() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val daftar = SupabaseApiClient.pinjamanService.getPinjamanTerbaru()

                binding.rvPengajuan.adapter = PengajuanAdapter(daftar)

                /** List Tampil Vertical */
                binding.rvPengajuan.layoutManager = LinearLayoutManager(requireContext())

                /** List Tampil Horizontal */
                //binding.rvPengajuan.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

                /** List Tampil Grid */
                //binding.rvPengajuan.layoutManager = GridLayoutManager(requireContext(), 2)

                binding.tvInfoPengajuan.text =
                    if (daftar.isEmpty()) "Belum ada pengajuan pinjaman."
                    else "${daftar.size} pengajuan terakhir dari database"
            } catch (e: Exception) {
                binding.tvInfoPengajuan.text = "Gagal memuat data dari server."
                Toast.makeText(requireContext(), "Gagal memuat pengajuan pinjaman", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Membuka halaman Info & Layanan pada tab tertentu (0 = Notifikasi, 2 = Layanan)
    private fun bukaLayanan(tab: Int) {
        val intent = Intent(requireContext(), LayananActivity::class.java)
        intent.putExtra("tab", tab)
        startActivity(intent)
    }

    // Memindahkan tab Bottom Navigation milik BaseActivity
    private fun pindahMenu(menuId: Int) {
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_nav_view)
            .selectedItemId = menuId
    }

    // Membuka On Board Screen dari Beranda (bukan dari Splash)
    private fun bukaPanduan() {
        val intent = Intent(requireContext(), OnboardingActivity::class.java)
        intent.putExtra("dariMenu", true)
        startActivity(intent)
    }

    // Pasang ikon lonceng + ⓘ di Toolbar
    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_beranda, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    // Aksi saat ikon di Toolbar ditekan
    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_notifikasi -> {
                bukaLayanan(0)   // tab Notifikasi
                true
            }
            R.id.action_panduan -> {
                bukaPanduan()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}