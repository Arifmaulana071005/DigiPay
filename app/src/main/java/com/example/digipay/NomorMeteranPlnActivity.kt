
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class NomorMeteranPlnActivity : AppCompatActivity() {

    private var hargaProduk = 0L
    private var namaProduk = "Token PLN"

    private lateinit var edtNomorMeteran: EditText
    private lateinit var btnLanjut: Button

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_meteran_pln)

        hargaProduk = intent.getLongExtra("harga_produk", 0L)
        namaProduk = intent.getStringExtra("nama_produk") ?: "Token PLN"

        edtNomorMeteran = findViewById(R.id.edtNomorMeteranPln)
        btnLanjut = findViewById(R.id.btnLanjutNomorMeteranPln)

        findViewById<TextView>(R.id.tvProdukNomorMeteranPln).text =
            namaProduk

        findViewById<TextView>(R.id.tvHargaNomorMeteranPln).text =
            formatRupiah.format(hargaProduk)

        findViewById<View>(R.id.btnKembaliNomorMeteranPln).setOnClickListener {
            finish()
        }

        btnLanjut.setOnClickListener {
            val nomorMeteran = edtNomorMeteran.text.toString().trim()

            if (!nomorMeteran.matches(Regex("^[0-9]{11,13}$"))) {
                edtNomorMeteran.error = "Masukkan nomor meteran 11–13 digit"
                edtNomorMeteran.requestFocus()
                return@setOnClickListener
            }

            tampilkanKonfirmasi(nomorMeteran)
        }
    }

    private fun tampilkanKonfirmasi(nomorMeteran: String) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pembelian")
            .setMessage(
                "Produk: $namaProduk\n" +
                        "Nomor Meteran: $nomorMeteran\n" +
                        "Harga: ${formatRupiah.format(hargaProduk)}\n\n" +
                        "Apakah Anda yakin ingin melanjutkan pembelian?"
            )
            .setPositiveButton("LANJUTKAN") { _, _ ->
                val intent = Intent(
                    this,
                    KonfirmasiPlnActivity::class.java
                )

                intent.putExtra("nama_produk", namaProduk)
                intent.putExtra("harga_produk", hargaProduk)
                intent.putExtra("nomor_meteran", nomorMeteran)

                startActivity(intent)
            }
            .setNegativeButton("BATAL", null)
            .show()
    }
}
