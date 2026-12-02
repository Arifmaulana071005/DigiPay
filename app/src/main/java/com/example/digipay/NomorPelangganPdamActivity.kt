
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class NomorPelangganPdamActivity : AppCompatActivity() {

    private var hargaProduk = 0L
    private var namaProduk = ""

    private lateinit var edtNomorPelanggan: EditText

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_pelanggan_pdam)

        hargaProduk = intent.getLongExtra("harga_produk", 0L)
        namaProduk = intent.getStringExtra("nama_produk") ?: "Tagihan PDAM"

        edtNomorPelanggan = findViewById(R.id.edtNomorPelangganPdam)

        findViewById<TextView>(R.id.tvProdukNomorPelangganPdam).text =
            namaProduk

        findViewById<TextView>(R.id.tvHargaNomorPelangganPdam).text =
            formatRupiah.format(hargaProduk)

        findViewById<View>(R.id.btnKembaliNomorPelangganPdam).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnLanjutNomorPelangganPdam).setOnClickListener {
            lanjutkanPembayaran()
        }
    }

    private fun lanjutkanPembayaran() {
        val nomorPelanggan = edtNomorPelanggan.text.toString().trim()

        if (nomorPelanggan.isEmpty()) {
            edtNomorPelanggan.error = "Nomor pelanggan wajib diisi"
            edtNomorPelanggan.requestFocus()
            return
        }

        if (!nomorPelanggan.matches(Regex("^[0-9]{6,20}$"))) {
            edtNomorPelanggan.error = "Nomor pelanggan harus 6–20 digit"
            edtNomorPelanggan.requestFocus()
            return
        }

        val intent = Intent(this, KonfirmasiPdamActivity::class.java)

        intent.putExtra("nama_produk", namaProduk)
        intent.putExtra("harga_produk", hargaProduk)
        intent.putExtra("nomor_pelanggan", nomorPelanggan)

        startActivity(intent)
    }
}
