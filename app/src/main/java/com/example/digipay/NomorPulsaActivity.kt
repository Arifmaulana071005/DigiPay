
package com.example.digipay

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

class NomorPulsaActivity : AppCompatActivity() {

    private lateinit var tvOperator: TextView
    private lateinit var tvProduk: TextView
    private lateinit var tvHarga: TextView
    private lateinit var edtNomor: EditText
    private lateinit var btnLanjut: Button

    private var namaOperator = ""
    private var keteranganPulsa = ""
    private var hargaPulsa = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_pulsa)

        tvOperator = findViewById(R.id.tvOperatorNomorPulsa)
        tvProduk = findViewById(R.id.tvProdukNomorPulsa)
        tvHarga = findViewById(R.id.tvHargaNomorPulsa)
        edtNomor = findViewById(R.id.edtNomorTujuanPulsa)
        btnLanjut = findViewById(R.id.btnLanjutNomorPulsa)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"
        keteranganPulsa =
            intent.getStringExtra("keterangan_pulsa") ?: "$namaOperator Pulsa Reguler"
        hargaPulsa = intent.getIntExtra("harga_pulsa", 0)

        tvOperator.text = namaOperator
        tvProduk.text = keteranganPulsa
        tvHarga.text = "Rp${formatHarga(hargaPulsa)}"

        findViewById<View>(R.id.btnKembaliNomorPulsa)
            .setOnClickListener {
                finish()
            }

        btnLanjut.setOnClickListener {
            validasiNomor()
        }
    }

    private fun validasiNomor() {

        val nomorTujuan = edtNomor.text.toString().trim()

        if (!nomorTujuan.matches(Regex("^08[0-9]{8,11}$"))) {
            edtNomor.error = "Masukkan nomor HP yang valid"
            edtNomor.requestFocus()
            return
        }

        if (hargaPulsa <= 0) {
            Toast.makeText(
                this,
                "Harga produk tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        tampilkanKonfirmasi(nomorTujuan)
    }

    private fun tampilkanKonfirmasi(nomorTujuan: String) {

        val pesan = """
            Operator: $namaOperator

            Produk: $keteranganPulsa

            Nomor Tujuan: $nomorTujuan

            Harga: Rp${formatHarga(hargaPulsa)}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pembelian")
            .setMessage(pesan)
            .setNegativeButton("BATAL", null)
            .setPositiveButton("BELI SEKARANG") { _, _ ->
                prosesPembelian(nomorTujuan)
            }
            .show()
    }

    private fun prosesPembelian(nomorTujuan: String) {

        val berhasil = StokManager.prosesPembelian(
            context = this,
            namaOperator = namaOperator,
            namaProduk = keteranganPulsa,
            nomorTujuan = nomorTujuan,
            harga = hargaPulsa.toLong()
        )

        if (berhasil) {

            Toast.makeText(
                this,
                "Pembelian berhasil  dilakukan",
                Toast.LENGTH_LONG
            ).show()

            finish()

        } else {

            val saldo = StokManager.ambilSaldo(this)

            AlertDialog.Builder(this)
                .setTitle("Stok Tidak Mencukupi")
                .setMessage(
                    "Saldo stok tidak mencukupi.\n\n" +
                            "Harga produk: Rp${formatHarga(hargaPulsa)}\n" +
                            "Stok tersedia: Rp${formatHarga(saldo)}"
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun formatHarga(harga: Int): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(harga)
    }

    private fun formatHarga(harga: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(harga)
    }
}
