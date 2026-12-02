
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Periksa sesi login yang masih aktif
        if (auth.currentUser != null) {
            bukaDashboard()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val email = findViewById<EditText>(R.id.edtEmail)
        val password = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvDaftar = findViewById<TextView>(R.id.tvDaftar)
        val tvLupaPassword = findViewById<TextView>(R.id.tvLupaPassword)

        // Fungsi Login
        btnLogin.setOnClickListener {

            val emailUser = email.text.toString().trim()
            val sandi = password.text.toString()

            when {
                emailUser.isEmpty() -> {
                    email.error = "Email wajib diisi"
                }

                !android.util.Patterns.EMAIL_ADDRESS.matcher(emailUser).matches() -> {
                    email.error = "Format email tidak valid"
                }

                sandi.isEmpty() -> {
                    password.error = "Password wajib diisi"
                }

                else -> {
                    btnLogin.isEnabled = false
                    btnLogin.text = "MEMPROSES..."

                    auth.signInWithEmailAndPassword(emailUser, sandi)
                        .addOnCompleteListener { task ->

                            btnLogin.isEnabled = true
                            btnLogin.text = "MASUK"

                            if (task.isSuccessful) {
                                bukaDashboard()
                            } else {
                                Toast.makeText(
                                    this,
                                    task.exception?.localizedMessage ?: "Login gagal",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
            }
        }

        // Fungsi Lupa Kata Sandi
        tvLupaPassword.setOnClickListener {

            val emailUser = email.text.toString().trim()

            when {
                emailUser.isEmpty() -> {
                    email.error = "Masukkan email terlebih dahulu"
                    email.requestFocus()
                }

                !android.util.Patterns.EMAIL_ADDRESS.matcher(emailUser).matches() -> {
                    email.error = "Format email tidak valid"
                }

                else -> {
                    tvLupaPassword.isEnabled = false

                    auth.sendPasswordResetEmail(emailUser)
                        .addOnCompleteListener { task ->

                            tvLupaPassword.isEnabled = true

                            if (task.isSuccessful) {
                                Toast.makeText(
                                    this,
                                    "Link reset password berhasil dikirim. Periksa email kamu.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    this,
                                    task.exception?.localizedMessage
                                        ?: "Gagal mengirim link reset password",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
            }
        }

        // Membuka halaman Daftar
        tvDaftar.setOnClickListener {
            startActivity(Intent(this, DaftarActivity::class.java))
        }
    }

    // Membuka Dashboard
    private fun bukaDashboard() {
        val namaPengguna = auth.currentUser?.displayName
            ?.takeIf { it.isNotBlank() }
            ?: "Pengguna DigiPay"

        val intent = Intent(this, DashboardActivity::class.java)
        intent.putExtra("nama_pengguna", namaPengguna)
        startActivity(intent)
        finish()
    }
}
