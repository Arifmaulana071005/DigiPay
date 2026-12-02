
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

class KonfirmasiPdamActivity : AppCompatActivity() {

    private var namaProduk = ""
    private var nomorPelanggan = ""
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
        setContentView(R.layout.activity_konfirmasi_pdam)

        namaProduk = intent.getStringExtra("nama_produk") ?: "Tagihan PDAM"
        nomorPelanggan = intent.getStringExtra("nomor_pelanggan") ?: ""
        hargaProduk = intent.getLongExtra("harga_produk", 0L)

        findViewById<TextView>(R.id.tvProdukKonfirmasiPdam).text =
            namaProduk

        findViewById<TextView>(R.id.tvPelangganKonfirmasiPdam).text =
            nomorPelanggan

        findViewById<TextView>(R.id.tvHargaKonfirmasiPdam).text =
            formatRupiah.format(hargaProduk)

        btnKonfirmasi =
            findViewById(R.id.btnKonfirmasiPembayaranPdam)

        findViewById<View>(R.id.btnKembaliKonfirmasiPdam)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnBatalKonfirmasiPdam)
            .setOnClickListener {
                finish()
            }

        btnKonfirmasi.setOnClickListener {
            prosesPembayaran()
        }
    }

    private fun prosesPembayaran() {

        if (hargaProduk <= 0L || nomorPelanggan.isBlank()) {
            Toast.makeText(
                this,
                "Data pembayaran tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnKonfirmasi.isEnabled = false

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = "PDAM",
            namaProduk = namaProduk,
            nomorTujuan = nomorPelanggan,
            harga = hargaProduk
        )

        if (berhasil) {

            Toast.makeText(
                applicationContext,
                "Pembayaran PDAM Berhasil",
                Toast.LENGTH_SHORT
            ).show()

            finish()

        } else {

            btnKonfirmasi.isEnabled = true

            AlertDialog.Builder(this)
                .setTitle("Stok Tidak Mencukupi")
                .setMessage(
                    "Saldo stok DigiPay tidak mencukupi untuk pembayaran ini."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
