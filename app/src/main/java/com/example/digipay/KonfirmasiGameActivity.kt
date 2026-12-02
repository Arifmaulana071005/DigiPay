
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class KonfirmasiGameActivity : AppCompatActivity() {

    private var namaGame = ""
    private var namaProduk = ""
    private var idGame = ""
    private var hargaProduk = 0L

    private lateinit var btnKonfirmasi: Button

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_game)

        namaGame = intent.getStringExtra("nama_game") ?: "Game"
        namaProduk = intent.getStringExtra("nama_produk") ?: "Top Up Game"
        idGame = intent.getStringExtra("id_game") ?: ""
        hargaProduk = intent.getLongExtra("harga_produk", 0L)

        findViewById<TextView>(R.id.tvGameKonfirmasiGame).text =
            "Game: $namaGame"

        findViewById<TextView>(R.id.tvIdKonfirmasiGame).text =
            "ID Game: $idGame"

        findViewById<TextView>(R.id.tvProdukKonfirmasiGame).text =
            "Produk: $namaProduk"

        findViewById<TextView>(R.id.tvHargaKonfirmasiGame).text =
            formatRupiah.format(hargaProduk)

        findViewById<TextView>(R.id.btnKembaliKonfirmasiGame)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnBatalKonfirmasiGame)
            .setOnClickListener {
                finish()
            }

        btnKonfirmasi =
            findViewById(R.id.btnKonfirmasiPembelianGame)

        btnKonfirmasi.setOnClickListener {
            prosesPembelianGame()
        }
    }

    private fun prosesPembelianGame() {

        if (hargaProduk <= 0L || idGame.isBlank()) {
            AlertDialog.Builder(this)
                .setTitle("Data Tidak Valid")
                .setMessage("Data transaksi tidak lengkap.")
                .setPositiveButton("OK", null)
                .show()

            return
        }

        btnKonfirmasi.isEnabled = false

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = namaGame,
            namaProduk = "Top Up Game $namaGame - $namaProduk",
            nomorTujuan = idGame,
            harga = hargaProduk
        )

        if (berhasil) {

            Toast.makeText(
                applicationContext,
                "Top Up $namaGame Berhasil",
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

            btnKonfirmasi.isEnabled = true

            AlertDialog.Builder(this)
                .setTitle("Saldo Tidak Mencukupi")
                .setMessage(
                    "Saldo DigiPay tidak cukup untuk melakukan pembelian ini."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
