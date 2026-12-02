
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class KonfirmasiTukarKoinActivity : AppCompatActivity() {

    private var poinDitukar = 0
    private var sedangDiproses = false

    private lateinit var btnKonfirmasi: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_tukar_koin)

        val tvJumlahPoin =
            findViewById<TextView>(R.id.tvKonfirmasiJumlahPoin)

        val tvSaldoStok =
            findViewById<TextView>(R.id.tvKonfirmasiSaldoStok)

        btnKonfirmasi =
            findViewById(R.id.btnKonfirmasiTukar)

        val btnBatal =
            findViewById<Button>(R.id.btnBatalTukar)

        poinDitukar = intent.getIntExtra("poin_ditukar", 0)

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("in", "ID")
        )

        val saldoDidapat = poinDitukar.toLong() * 100L

        tvJumlahPoin.text = "🪙 ${formatAngka(poinDitukar)} Poin"
        tvSaldoStok.text = formatRupiah.format(saldoDidapat)

        // Tombol kembali
        findViewById<TextView>(R.id.btnKembaliKonfirmasiTukar)
            .setOnClickListener {
                finish()
            }

        // Tombol batal
        btnBatal.setOnClickListener {
            finish()
        }

        // Tombol konfirmasi
        btnKonfirmasi.setOnClickListener {

            if (sedangDiproses) return@setOnClickListener

            if (poinDitukar <= 0) {
                Toast.makeText(
                    this,
                    "Jumlah penukaran tidak valid",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            sedangDiproses = true
            btnKonfirmasi.isEnabled = false

            val berhasil = StokManager.prosesTukarPoin(
                this,
                poinDitukar
            )

            if (berhasil) {

                Toast.makeText(
                    applicationContext,
                    "Penukaran Poin Berhasil",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(
                    this,
                    DashboardActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                startActivity(intent)
                finish()

            } else {

                sedangDiproses = false
                btnKonfirmasi.isEnabled = true

                Toast.makeText(
                    this,
                    "Penukaran gagal. Periksa jumlah poin Anda.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun formatAngka(angka: Int): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(angka)
    }
}
