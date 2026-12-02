
package com.example.digipay

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NomorPaketDataActivity : AppCompatActivity() {

    private lateinit var tvOperatorNomor: TextView
    private lateinit var tvPaketNomor: TextView
    private lateinit var tvHargaNomor: TextView
    private lateinit var edtNomorTujuan: EditText
    private lateinit var btnLanjutNomorPaket: Button

    private var namaOperator = "Axis"
    private var keteranganPaket = ""
    private var hargaPaket = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_paket_data)

        tvOperatorNomor = findViewById(R.id.tvOperatorNomor)
        tvPaketNomor = findViewById(R.id.tvPaketNomor)
        tvHargaNomor = findViewById(R.id.tvHargaNomor)
        edtNomorTujuan = findViewById(R.id.edtNomorTujuan)
        btnLanjutNomorPaket = findViewById(R.id.btnLanjutNomorPaket)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"
        keteranganPaket = intent.getStringExtra("keterangan_paket") ?: ""
        hargaPaket = intent.getIntExtra("harga_paket", 0)

        tvOperatorNomor.text = namaOperator
        tvPaketNomor.text = keteranganPaket
        tvHargaNomor.text =
            "Rp ${String.format("%,d", hargaPaket).replace(',', '.')}"

        findViewById<TextView>(R.id.btnKembaliNomorPaket)
            .setOnClickListener {
                finish()
            }

        btnLanjutNomorPaket.setOnClickListener {
            konfirmasiPembelian()
        }
    }

    private fun konfirmasiPembelian() {

        val nomorTujuan = edtNomorTujuan.text.toString().trim()

        if (nomorTujuan.isEmpty()) {
            edtNomorTujuan.error = "Nomor HP harus diisi"
            edtNomorTujuan.requestFocus()
            return
        }

        if (!nomorTujuan.matches(Regex("^08[0-9]{8,11}$"))) {
            edtNomorTujuan.error = "Masukkan nomor HP yang valid"
            edtNomorTujuan.requestFocus()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pembelian")
            .setMessage(
                "Operator: $namaOperator\n" +
                        "Paket: $keteranganPaket\n" +
                        "Nomor Tujuan: $nomorTujuan\n" +
                        "Total Harga: Rp ${String.format("%,d", hargaPaket).replace(',', '.')}\n\n" +
                        "Apakah data pembelian sudah benar?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Konfirmasi") { _, _ ->
                prosesPembelian(nomorTujuan)
            }
            .show()
    }

    private fun prosesPembelian(nomorTujuan: String) {

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = namaOperator,
            namaProduk = keteranganPaket,
            nomorTujuan = nomorTujuan,
            harga = hargaPaket.toLong()
        )

        if (berhasil) {

            Toast.makeText(
                this,
                "Pembelian berhasil dilakukan.",
                Toast.LENGTH_LONG
            ).show()

            finish()

        } else {

            val saldo = StokManager.ambilSaldo(this)

            AlertDialog.Builder(this)
                .setTitle("Stok Tidak Mencukupi")
                .setMessage(
                    "Saldo stok DigiPay tidak mencukupi.\n\n" +
                            "Harga produk: Rp ${String.format("%,d", hargaPaket).replace(',', '.')}\n" +
                            "Stok tersedia: Rp ${String.format("%,d", saldo).replace(',', '.')}"
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
