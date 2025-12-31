package com.adityap.project2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {
    private lateinit var database: DatabaseReference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        // 1. Inisialisasi View
        val tvNama = findViewById<TextView>(R.id.tvProfileName)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        // TAMBAHAN: Hubungkan View Telepon dan Kota (Pastikan ID sesuai di XML)
        val tvTelepon = findViewById<TextView>(R.id.tvProfileTelepon)
        val tvKota = findViewById<TextView>(R.id.tvProfileKota)
        val btnEdit = findViewById<Button>(R.id.btnEditProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val user = FirebaseAuth.getInstance().currentUser
        // TAMBAHAN: Inisialisasi Database ke tabel "Users"
        database = FirebaseDatabase.getInstance().getReference("Users")
        if (user != null) {
            val userId = user.uid
            // Mengambil data lengkap dari Firebase Database
            database.child(userId).get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    // Ambil data yang sudah disimpan saat registrasi
                    val namaReal = snapshot.child("nama").value.toString()
                    val emailReal = snapshot.child("email").value.toString()
                    val teleponReal = snapshot.child("telepon").value.toString()
                    val kotaReal = snapshot.child("kota").value.toString()
                    // Menampilkan data ke layar
                    tvNama.text = namaReal
                    tvEmail.text = emailReal
                    tvTelepon.text = teleponReal
                    tvKota.text = kotaReal
                }
            }.addOnFailureListener {
                // Jika gagal ambil data dari database, gunakan email sebagai cadangan
                tvEmail.text = user.email
                val emailNama = user.email?.substringBefore("@")
                tvNama.text = emailNama?.replace(".", " ")?.capitalize()
            }
        } else {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
        // 3. Logika Edit (Tetap sama)
        btnEdit.setOnClickListener {
            Toast.makeText(this, "Fitur Edit sedang dikembangkan", Toast.LENGTH_SHORT).show()
        }
        // 4. Logika LOGOUT (Tetap sama)
        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "Terima kasih sudah menggunakan Trans Jogja", Toast.LENGTH_LONG).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
    override fun onResume() {
        super.onResume()
        android.util.Log.d("Lifecycle", "Halaman Profil Aktif")
    }
}