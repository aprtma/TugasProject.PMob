package com.adityap.project2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.ktx.Firebase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = Firebase.auth

        val databaseUrl = "https://transjogja-7ed37-default-rtdb.asia-southeast1.firebasedatabase.app"

        try {
            database = FirebaseDatabase.getInstance(databaseUrl).getReference("Users")
            Log.d("RegisterActivity", " Database URL: $databaseUrl")
            Log.d("RegisterActivity", "Database reference: ${database.toString()}")
        } catch (e: Exception) {
            Log.e("RegisterActivity", " ERROR saat init database: ${e.message}")
            e.printStackTrace()
        }

        val etNama = findViewById<EditText>(R.id.etRegNama)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val etTelepon = findViewById<EditText>(R.id.etRegTelepon)
        val etKota = findViewById<EditText>(R.id.etRegKota)

        val btnDaftar = findViewById<Button>(R.id.btnDoRegister)
        val tvLogin = findViewById<TextView>(R.id.tvBackToLogin)

        // TEST KONEKSI DATABASE - Hapus ini setelah berhasil
        Log.d("RegisterActivity", "=== TESTING DATABASE CONNECTION ===")
        database.child("test_connection").setValue("Hello from Android")
            .addOnSuccessListener {
                Log.d("RegisterActivity", " TEST: Database BISA DIAKSES!")
            }
            .addOnFailureListener { e ->
                Log.e("RegisterActivity", " TEST: Database TIDAK BISA DIAKSES!")
                Log.e("RegisterActivity", "Error: ${e.message}")
                e.printStackTrace()
            }
            .addOnCompleteListener { task ->
                Log.d("RegisterActivity", "TEST onComplete - Success: ${task.isSuccessful}")
                if (!task.isSuccessful) {
                    Log.e("RegisterActivity", "TEST Error: ${task.exception?.message}")
                }
            }

        btnDaftar.setOnClickListener {
            Log.d("RegisterActivity", "=== TOMBOL DAFTAR DIKLIK ===")
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val telepon = etTelepon.text.toString().trim()
            val kota = etKota.text.toString().trim()

            Log.d("RegisterActivity", "Input - Nama: $nama, Email: $email, Telepon: $telepon, Kota: $kota")
            // Validasi
            if (nama.isEmpty() || email.isEmpty() || password.isEmpty() ||
                telepon.isEmpty() || kota.isEmpty()) {
                Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                Log.w("RegisterActivity", "Validasi gagal: ada field kosong")
                return@setOnClickListener
            }
            if (password.length < 6) {
                etPassword.error = "Password minimal 6 karakter"
                Log.w("RegisterActivity", "Validasi gagal: password < 6 karakter")
                return@setOnClickListener
            }
            // Disable button
            btnDaftar.isEnabled = false
            btnDaftar.text = "Mendaftar..."
            Log.d("RegisterActivity", "Memulai createUserWithEmailAndPassword...")
            // Buat akun di Firebase Auth
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    Log.d("RegisterActivity", "Auth onComplete - Success: ${task.isSuccessful}")
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        Log.d("RegisterActivity", " User berhasil dibuat, ID: $userId")
                        if (userId != null) {
                            val userMap = hashMapOf(
                                "nama" to nama,
                                "email" to email,
                                "telepon" to telepon,
                                "kota" to kota
                            )
                            Log.d("RegisterActivity", "Menyimpan ke database path: Users/$userId")
                            Log.d("RegisterActivity", "Data: $userMap")
                            // Simpan ke Realtime Database
                            database.child(userId).setValue(userMap)
                                .addOnCompleteListener { dbTask ->
                                    Log.d("RegisterActivity", "Database onComplete dipanggil")

                                    if (dbTask.isSuccessful) {
                                        Log.d("RegisterActivity", " DATABASE BERHASIL DISIMPAN ")

                                        // Sign out user
                                        auth.signOut()
                                        Log.d("RegisterActivity", "User di-signOut")
                                        // Tampilkan toast
                                        Toast.makeText(
                                            this@RegisterActivity,
                                            "Registrasi Berhasil! Silakan login",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        // Delay sedikit agar toast terlihat
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            Log.d("RegisterActivity", "Memulai Intent ke LoginActivity")
                                            val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            startActivity(intent)
                                            finish()
                                            Log.d("RegisterActivity", "Intent started, activity finished")
                                        }, 500)
                                    } else {
                                        Log.e("RegisterActivity", " DATABASE GAGAL")
                                        Log.e("RegisterActivity", "Error: ${dbTask.exception?.message}")
                                        dbTask.exception?.printStackTrace()

                                        btnDaftar.isEnabled = true
                                        btnDaftar.text = "DAFTAR SEKARANG"

                                        Toast.makeText(
                                            this@RegisterActivity,
                                            "Gagal menyimpan data: ${dbTask.exception?.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                                .addOnSuccessListener {
                                    Log.d("RegisterActivity", " onSuccessListener dipanggil")
                                }
                                .addOnFailureListener { e ->
                                    Log.e("RegisterActivity", " onFailureListener dipanggil")
                                    Log.e("RegisterActivity", "Error: ${e.message}")
                                    e.printStackTrace()
                                }
                        } else {
                            Log.e("RegisterActivity", " userId NULL")
                            btnDaftar.isEnabled = true
                            btnDaftar.text = "DAFTAR SEKARANG"
                            Toast.makeText(this, "Error: User ID tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.e("RegisterActivity", " Auth GAGAL: ${task.exception?.message}")
                        btnDaftar.isEnabled = true
                        btnDaftar.text = "DAFTAR SEKARANG"
                        Toast.makeText(
                            this,
                            "Registrasi Gagal: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
        tvLogin.setOnClickListener {
            Log.d("RegisterActivity", "Kembali ke Login")
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}