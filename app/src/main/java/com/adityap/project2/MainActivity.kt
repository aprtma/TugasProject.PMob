package com.adityap.project2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // 1. DATA SUMBER HALTE (LENGKAP)
    private val dataHalte = listOf(
        Halte("Halte Malioboro 1", "1A, 2A, 3A", "06:00 - 21:00", "-7.7926,110.3658"),
        Halte("Halte Malioboro 2", "1A, 2A, 3A", "06:00 - 21:00", "-7.7952,110.3655"),
        Halte("Halte Tugu Yogyakarta", "1B, 2B", "06:00 - 21:00", "-7.7828,110.3671"),
        Halte("Halte Stasiun Lempuyangan", "4A, 4B", "06:00 - 20:30", "-7.7904,110.3752"),
        Halte("Halte UGM (KOPMA)", "1B, 2A, 3A", "06:00 - 21:00", "-7.7752,110.3776"),
        Halte("Halte UNY", "1B, 2A, 5A", "06:00 - 21:00", "-7.7738,110.3861"),
        Halte("Halte Terminal Condongcatur", "1B, 2A, 2B, 3A, 3B", "06:00 - 21:00", "-7.7599,110.3942"),
        Halte("Halte Gembira Loka", "1A, 1B, 2A, 2B", "06:00 - 19:00", "-7.8049,110.3970"),
        Halte("Halte Bandara Adisutjipto", "1A, 1B, 3A, 3B", "06:00 - 20:00", "-7.7829,110.4319"),
        Halte("Halte Terminal Giwangan", "3A, 3B, 4A, 4B, 7", "05:30 - 21:00", "-7.8344,110.3924"),
        Halte("Halte Terminal Jombor", "2A, 2B, 5A, 5B, 8", "06:00 - 21:00", "-7.7475,110.3614"),
        Halte("Halte Ambarrukmo Plaza", "1A, 1B, 4A, 4B", "06:00 - 21:00", "-7.7827,110.4012")
    )

    // 2. DATA SUMBER JALUR BUS
    private val dataJalurBus = listOf(
        Halte("Jalur 1A", "Prambanan - Malioboro - Bandara", "06:00 - 21:00", "-7.7519,110.4915"),
        Halte("Jalur 1B", "Bandara - Lempuyangan - UGM", "06:00 - 21:00", "-7.7829,110.4319"),
        Halte("Jalur 2A", "Condongcatur - Malioboro - Gembira Loka", "06:00 - 21:00", "-7.7599,110.3942"),
        Halte("Jalur 2B", "Condongcatur - Jombor - Malioboro", "06:00 - 21:00", "-7.7599,110.3942"),
        Halte("Jalur 3A", "Giwangan - Bandara - Condongcatur", "06:00 - 21:00", "-7.8344,110.3924"),
        Halte("Jalur 3B", "Giwangan - Condongcatur - Bandara", "06:00 - 21:00", "-7.8344,110.3924")
    )

    private var currentList = mutableListOf<Halte>()
    private lateinit var adapter: HalteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
// Ambil data username yang dikirim dari LoginActivity
        val usernameFromLogin = intent.getStringExtra("USER_NAME")

// Hubungkan tombol profil
        val btnNavProfile = findViewById<LinearLayout>(R.id.btnNavProfile)

        btnNavProfile.setOnClickListener {
            val intentProfile = Intent(this, ProfileActivity::class.java)
            // Kirim data username agar ProfilActivity bisa menampilkannya
            intentProfile.putExtra("USER_NAME", usernameFromLogin)
            startActivity(intentProfile)
        }

        // Inisialisasi View
        val rvMain = findViewById<RecyclerView>(R.id.rvMain)
        val btnHalte = findViewById<LinearLayout>(R.id.btnKategoriHalte)
        val btnBus = findViewById<LinearLayout>(R.id.btnKategoriBus)
        val btnInfoRute = findViewById<LinearLayout>(R.id.btnInfoRute)
        val fabBantuan = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabBantuan)
        val searchBar = findViewById<EditText>(R.id.searchBar)

        // Setup Data Awal (Urutkan A-Z)
        currentList.addAll(dataHalte.sortedBy { it.nama })

        // Setup RecyclerView
        adapter = HalteAdapter(currentList)
        rvMain.layoutManager = LinearLayoutManager(this)
        rvMain.adapter = adapter

        // Logika Klik Kategori Halte
        btnHalte.setOnClickListener {
            updateList(dataHalte)
            Toast.makeText(this, "Menampilkan Daftar Halte", Toast.LENGTH_SHORT).show()
        }
        btnInfoRute.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Informasi Terkini")

            val pesanInfo = """
        • Jalur 1A: Normal
        • Jalur 2B: Pengalihan rute di area Sayidan karena perbaikan jalan.
        • Info: Bus beroperasi setiap 15-20 menit sekali.
        
        Tetap patuhi protokol kesehatan dan selamat menikmati perjalanan!
    """.trimIndent()

            builder.setMessage(pesanInfo)
            builder.setPositiveButton("Tutup", null)
            builder.show()
        }

        // 3. Logika untuk FAB Bantuan (Membuka Dialog Pilihan)
        fabBantuan.setOnClickListener {
            val options = arrayOf("Hubungi WhatsApp CS", "Panduan Pengguna", "Laporkan Keluhan")
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Pusat Bantuan")
            builder.setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val intent =
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/628123456789"))
                        startActivity(intent)
                    }
                    else -> Toast.makeText(this, "Fitur ini akan segera hadir", Toast.LENGTH_SHORT).show()
                }
            }
            builder.show()
        }

        // Logika Klik Kategori Bus
        btnBus.setOnClickListener {
            updateList(dataJalurBus)
            Toast.makeText(this, "Menampilkan Jalur Bus", Toast.LENGTH_SHORT).show()
        }

        // Fitur Pencarian Real-time
        searchBar.addTextChangedListener { text ->
            val filterList = currentList.filter {
                it.nama.contains(text.toString(), ignoreCase = true) ||
                        it.rute.contains(text.toString(), ignoreCase = true)
            }
            adapter.updateData(filterList)
        }
    }

    override fun onStart() {
        super.onStart()
        // Contoh: Log untuk memantau aplikasi mulai terlihat
        android.util.Log.d("Lifecycle", "MainActivity: onStart dipanggil")
    }

    override fun onResume() {
        super.onResume()
        // Bagus untuk me-refresh data atau status terbaru
        Toast.makeText(this, "Selamat datang kembali!", Toast.LENGTH_SHORT).show()
    }

    override fun onPause() {
        super.onPause()
        // Contoh: Menghentikan sementara proses yang berat
    }

    override fun onStop() {
        super.onStop()
        // Aplikasi tidak lagi terlihat oleh pengguna
    }

    override fun onDestroy() {
        super.onDestroy()
        // Membersihkan sumber daya sebelum activity dihancurkan
    }

    // Fungsi untuk memperbarui isi list
    private fun updateList(newList: List<Halte>) {
        currentList.clear()
        currentList.addAll(newList.sortedBy { it.nama })
        adapter.updateData(currentList)
    }

    // Fungsi menampilkan Dialog Tarif
    private fun showTarifDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Informasi Tarif Trans Jogja")
        val infoTarif = """
            • Umum (Tunai): Rp 3.500
            • Non-Tunai (QRIS/Kartu): Rp 2.700
            • Pelajar/Mahasiswa: Rp 60
            
            *Tarif berlaku flat (jauh-dekat sama).
            *Transit di Halte resmi GRATIS.
        """.trimIndent()
        builder.setMessage(infoTarif)
        builder.setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }
}