
package com.example.digipay

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class KonfirmasiPlnActivity : AppCompatActivity() {

    private var hargaProduk = 0L
    private var namaProduk = "Token PLN"
    private var nomorMeteran = ""

    private lateinit var btnKonfirmasi: Button

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_pln)

        hargaProduk = intent.getLongExtra("harga_produk", 0L)
        namaProduk = intent.getStringExtra("nama_produk") ?: "Token PLN"
        nomorMeteran = intent.getStringExtra("nomor_meteran") ?: ""

        findViewById<TextView>(R.id.tvProdukKonfirmasiPln).text =
            namaProduk

        findViewById<TextView>(R.id.tvMeteranKonfirmasiPln).text =
            nomorMeteran

        findViewById<TextView>(R.id.tvHargaKonfirmasiPln).text =
            formatRupiah.format(hargaProduk)

        btnKonfirmasi =
            findViewById(R.id.btnKonfirmasiPembelianPln)

        findViewById<View>(R.id.btnKembaliKonfirmasiPln)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnBatalKonfirmasiPln)
            .setOnClickListener {
                finish()
            }

        btnKonfirmasi.setOnClickListener {
            prosesPembelianPln()
        }
    }

    private fun prosesPembelianPln() {

        if (hargaProduk <= 0L || nomorMeteran.isBlank()) {
            Toast.makeText(
                this,
                "Data pembelian tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnKonfirmasi.isEnabled = false

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = "PLN",
            namaProduk = namaProduk,
            nomorTujuan = nomorMeteran,
            harga = hargaProduk
        )

        if (berhasil) {

            Toast.makeText(
                applicationContext,
                "Pembelian Token PLN Berhasil",
                Toast.LENGTH_SHORT
            ).show()

            finish()

        } else {

            btnKonfirmasi.isEnabled = true

            AlertDialog.Builder(this)
                .setTitle("Stok Tidak Mencukupi")
                .setMessage(
                    "Saldo stok DigiPay tidak mencukupi untuk pembelian ini."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
