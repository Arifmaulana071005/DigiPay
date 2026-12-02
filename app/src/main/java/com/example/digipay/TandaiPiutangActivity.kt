
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class TandaiPiutangActivity : AppCompatActivity() {

    private var idTransaksi: Long = -1L

    private lateinit var etNominalPiutang: EditText
    private lateinit var etKeteranganPiutang: EditText

    private val rupiah =
        NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tandai_piutang)

        idTransaksi = intent.getLongExtra("ID_TRANSAKSI", -1L)

        val transaksi = StokManager
            .ambilRiwayatTransaksi(this)
            .find { it.id == idTransaksi }

        if (transaksi == null) {
            Toast.makeText(
                this,
                "Data transaksi tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        etNominalPiutang =
            findViewById(R.id.etNominalPiutang)

        etKeteranganPiutang =
            findViewById(R.id.etKeteranganPiutang)

        findViewById<TextView>(R.id.btnKembaliPiutang)
            .setOnClickListener {
                finish()
            }

        findViewById<TextView>(R.id.tvPiutangNamaProduk).text =
            transaksi.namaProduk

        findViewById<TextView>(R.id.tvPiutangNomorTujuan).text =
            transaksi.nomorTujuan

        findViewById<TextView>(R.id.tvPiutangHarga).text =
            "Rp${rupiah.format(transaksi.harga)}"

        // Nominal awal mengikuti harga transaksi.
        etNominalPiutang.setText(transaksi.harga.toString())

        findViewById<Button>(R.id.btnSimpanPiutang)
            .setOnClickListener {
                simpanPiutang()
            }
    }

    private fun simpanPiutang() {

        val nominal = etNominalPiutang.text
            .toString()
            .trim()
            .toLongOrNull()

        val keterangan = etKeteranganPiutang.text
            .toString()
            .trim()

        if (nominal == null || nominal <= 0L) {
            etNominalPiutang.error =
                "Masukkan nominal piutang yang valid"
            etNominalPiutang.requestFocus()
            return
        }

        if (keterangan.isEmpty()) {
            etKeteranganPiutang.error =
                "Masukkan keterangan piutang"
            etKeteranganPiutang.requestFocus()
            return
        }

        val daftar = StokManager.ambilRiwayatTransaksi(this)

        val posisi = daftar.indexOfFirst {
            it.id == idTransaksi
        }

        if (posisi == -1) {
            Toast.makeText(
                this,
                "Transaksi tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        val transaksi = daftar[posisi]

        daftar[posisi] = transaksi.copy(
            status = "Sukses (Piutang)",
            nominalPiutang = nominal,
            keteranganPiutang = keterangan
        )

        StokManager.simpanRiwayatTransaksi(
            this,
            daftar
        )

        Toast.makeText(
            this,
            "Piutang berhasil disimpan",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
