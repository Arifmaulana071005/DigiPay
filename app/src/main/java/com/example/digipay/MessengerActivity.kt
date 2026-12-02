
package com.example.digipay

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessengerActivity : AppCompatActivity() {

    private lateinit var llPesan: LinearLayout
    private lateinit var scrollPesan: ScrollView
    private lateinit var edtPesan: EditText
    private lateinit var btnKirim: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messenger)

        llPesan = findViewById(R.id.llPesan)
        scrollPesan = findViewById(R.id.scrollPesan)
        edtPesan = findViewById(R.id.edtPesan)
        btnKirim = findViewById(R.id.btnKirim)

        // Pesan sambutan hanya dibuat satu kali.
        if (MessengerManager.ambilSemuaPesan(this).isEmpty()) {
            MessengerManager.tambahPesan(
                context = this,
                isiPesan = "Selamat datang di Messenger DigiPay.\n\n" +
                        "Silakan sampaikan pertanyaan atau kendala " +
                        "yang kamu alami.",
                pengirim = "APP",
                idKhusus = "pesan_sambutan_digipay"
            )
        }

        tampilkanSemuaPesan()

        findViewById<View>(R.id.btnKembaliMessenger)
            .setOnClickListener {
                finish()
            }

        // Tombol kirim pesan.
        btnKirim.setOnClickListener {
            val pesan = edtPesan.text.toString().trim()

            if (pesan.isEmpty()) {
                edtPesan.error = "Pesan tidak boleh kosong"
                return@setOnClickListener
            }

            MessengerManager.tambahPesan(
                context = this,
                isiPesan = pesan,
                pengirim = "USER"
            )

            edtPesan.text.clear()

            // Balasan otomatis aplikasi.
            MessengerManager.tambahPesan(
                context = this,
                isiPesan = buatBalasanOtomatis(),
                pengirim = "APP"
            )

            tampilkanSemuaPesan()
        }
    }

    // Memperbarui pesan setiap kali halaman dibuka kembali.
    override fun onResume() {
        super.onResume()

        if (::llPesan.isInitialized) {
            tampilkanSemuaPesan()
        }
    }

    // Balasan otomatis Customer Service.
    private fun buatBalasanOtomatis(): String {

        val nama = getSharedPreferences(
            "digipay_messenger",
            MODE_PRIVATE
        ).getString(
            "nama_pengguna",
            null
        ) ?: "Pengguna DigiPay"

        return "$nama, terima kasih telah menghubungi DigiPay.\n\n" +
                "Jika kamu membutuhkan bantuan, silakan menghubungi " +
                "Customer Service DigiPay melalui WhatsApp.\n\n" +
                "Mohon maaf atas ketidaknyamanannya."
    }

    // Menampilkan seluruh pesan tersimpan.
    private fun tampilkanSemuaPesan() {

        llPesan.removeAllViews()

        val daftarPesan =
            MessengerManager.ambilSemuaPesan(this)

        for (pesan in daftarPesan) {
            tampilkanPesan(
                teks = pesan.isiPesan,
                waktu = pesan.waktu,
                dariPengguna = pesan.pengirim == "USER"
            )
        }

        // Otomatis menuju pesan paling bawah.
        scrollPesan.post {
            scrollPesan.fullScroll(View.FOCUS_DOWN)
        }
    }

    // Membuat satu balon percakapan.
    private fun tampilkanPesan(
        teks: String,
        waktu: Long,
        dariPengguna: Boolean
    ) {

        val density = resources.displayMetrics.density

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (10 * density).toInt()
            }

            gravity = if (dariPengguna) {
                Gravity.END
            } else {
                Gravity.START
            }
        }

        // Waktu berada di atas balon pesan.
        val tvWaktu = TextView(this).apply {
            text = SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss",
                Locale("id", "ID")
            ).format(Date(waktu))

            textSize = 10f
            setTextColor(Color.GRAY)

            gravity = if (dariPengguna) {
                Gravity.END
            } else {
                Gravity.START
            }

            setPadding(
                (5 * density).toInt(),
                0,
                (5 * density).toInt(),
                (5 * density).toInt()
            )
        }

        // Balon percakapan.
        val tvPesan = TextView(this).apply {
            text = teks
            textSize = 14f

            setPadding(
                (10 * density).toInt(),
                (9 * density).toInt(),
                (10 * density).toInt(),
                (9 * density).toInt()
            )

            maxWidth = (280 * density).toInt()

            setTextColor(
                if (dariPengguna) {
                    Color.parseColor("#526777")
                } else {
                    Color.parseColor("#53634A")
                }
            )

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 18 * density

                setColor(
                    if (dariPengguna) {
                        Color.parseColor("#D8F1FF")
                    } else {
                        Color.parseColor("#DDF6C8")
                    }
                )
            }
        }

        container.addView(
            tvWaktu,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        container.addView(
            tvPesan,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        llPesan.addView(container)
    }
}
