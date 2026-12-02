
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class DaftarActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar)

        auth = FirebaseAuth.getInstance()

        // INPUT DATA
        val nama = findViewById<EditText>(R.id.edtNama)
        val email = findViewById<EditText>(R.id.edtEmailDaftar)
        val whatsapp = findViewById<EditText>(R.id.edtWhatsapp)
        val password = findViewById<EditText>(R.id.edtPasswordDaftar)
        val konfirmasi = findViewById<EditText>(R.id.edtKonfirmasiPassword)

        // TOMBOL
        val btnDaftar = findViewById<Button>(R.id.btnDaftarAkun)
        val tvKembali = findViewById<TextView>(R.id.tvKembaliLogin)

        // PROSES PENDAFTARAN
        btnDaftar.setOnClickListener {

            val namaUser = nama.text.toString().trim()
            val emailUser = email.text.toString().trim()
            val nomorUser = whatsapp.text.toString().trim()
            val sandi = password.text.toString()
            val ulangSandi = konfirmasi.text.toString()

            // VALIDASI INPUT
            when {
                namaUser.isEmpty() -> {
                    nama.error = "Nama wajib diisi"
                }

                emailUser.isEmpty() -> {
                    email.error = "Email wajib diisi"
                }

                !Patterns.EMAIL_ADDRESS.matcher(emailUser).matches() -> {
                    email.error = "Format email tidak valid"
                }

                nomorUser.isEmpty() -> {
                    whatsapp.error = "Nomor WhatsApp wajib diisi"
                }

                sandi.length < 6 -> {
                    password.error = "Minimal 6 karakter"
                }

                sandi != ulangSandi -> {
                    konfirmasi.error = "Kata sandi tidak sama"
                }

                else -> {

                    btnDaftar.isEnabled = false
                    btnDaftar.text = "MEMPROSES..."

                    // MEMBUAT AKUN FIREBASE
                    auth.createUserWithEmailAndPassword(
                        emailUser,
                        sandi
                    ).addOnCompleteListener { task ->

                        if (task.isSuccessful) {

                            val pengguna = auth.currentUser

                            // MENYIMPAN NAMA KE PROFIL FIREBASE
                            val profileUpdates =
                                UserProfileChangeRequest.Builder()
                                    .setDisplayName(namaUser)
                                    .build()

                            pengguna?.updateProfile(profileUpdates)
                                ?.addOnCompleteListener { profileTask ->

                                    btnDaftar.isEnabled = true
                                    btnDaftar.text = "DAFTAR AKUN"

                                    if (profileTask.isSuccessful) {

                                        Toast.makeText(
                                            this,
                                            "Pendaftaran berhasil!",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        finish()

                                    } else {

                                        Toast.makeText(
                                            this,
                                            "Akun berhasil dibuat, tetapi nama profil gagal disimpan.",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        finish()
                                    }
                                }

                        } else {

                            btnDaftar.isEnabled = true
                            btnDaftar.text = "DAFTAR AKUN"

                            Toast.makeText(
                                this,
                                task.exception?.localizedMessage
                                    ?: "Pendaftaran gagal",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        // KEMBALI KE LOGIN
        tvKembali.setOnClickListener {
            finish()
        }
    }
}
