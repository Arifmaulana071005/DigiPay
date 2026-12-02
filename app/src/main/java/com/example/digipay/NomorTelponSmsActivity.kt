
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class NomorTelponSmsActivity : AppCompatActivity() {

    private lateinit var tvOperator: TextView
    private lateinit var tvProduk: TextView
    private lateinit var tvHarga: TextView
    private lateinit var edtNomorTujuan: EditText
    private lateinit var btnLanjutkan: Button

    private var namaOperator = ""
    private var keteranganProduk = ""
    private var hargaProduk = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_telpon_sms)

        tvOperator = findViewById(R.id.tvOperatorNomorTelponSms)
        tvProduk = findViewById(R.id.tvProdukNomorTelponSms)
        tvHarga = findViewById(R.id.tvHargaNomorTelponSms)
        edtNomorTujuan = findViewById(R.id.edtNomorTujuanTelponSms)
        btnLanjutkan = findViewById(R.id.btnLanjutNomorTelponSms)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"
        keteranganProduk = intent.getStringExtra("keterangan_produk") ?: ""
        hargaProduk = intent.getIntExtra("harga_produk", 0)

        tvOperator.text = "Operator: $namaOperator"
        tvProduk.text = "Produk: $keteranganProduk"
        tvHarga.text = "Rp${formatHarga(hargaProduk)}"

        findViewById<TextView>(R.id.btnKembaliNomorTelponSms)
            .setOnClickListener {
                finish()
            }

        btnLanjutkan.setOnClickListener {
            val nomorTujuan = edtNomorTujuan.text.toString().trim()

            if (!nomorTujuan.matches(Regex("^08[0-9]{8,11}$"))) {
                edtNomorTujuan.error = "Masukkan nomor HP yang benar"
                edtNomorTujuan.requestFocus()
                return@setOnClickListener
            }

            tampilkanKonfirmasi(nomorTujuan)
        }
    }

    private fun tampilkanKonfirmasi(nomorTujuan: String) {

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pembelian")
            .setMessage(
                "Operator: $namaOperator\n\n" +
                        "Produk: $keteranganProduk\n\n" +
                        "Nomor Tujuan: $nomorTujuan\n\n" +
                        "Harga: Rp${formatHarga(hargaProduk)}\n\n" +
                        "Apakah Anda yakin ingin melanjutkan pembelian?"
            )
            .setNegativeButton("BATAL", null)
            .setPositiveButton("BELI") { _, _ ->
                prosesPembelian(nomorTujuan)
            }
            .show()
    }

    private fun prosesPembelian(nomorTujuan: String) {

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = namaOperator,
            namaProduk = keteranganProduk,
            nomorTujuan = nomorTujuan,
            harga = hargaProduk.toLong()
        )

        if (berhasil) {
            Toast.makeText(
                this,
                "Pembelian berhasil dilakukan",
                Toast.LENGTH_LONG
            ).show()

            finish()

        } else {
            AlertDialog.Builder(this)
                .setTitle("Stok Tidak Mencukupi")
                .setMessage(
                    "Saldo stok DigiPay Anda tidak mencukupi " +
                            "untuk melakukan pembelian ini."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun formatHarga(harga: Int): String {
        return "%,d".format(harga).replace(",", ".")
    }
}
