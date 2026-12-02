
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class EditHapusPiutangActivity : AppCompatActivity() {

    private var idTransaksi: Long = -1L

    private lateinit var etNominal: EditText
    private lateinit var etKeterangan: EditText

    private val rupiah =
        NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_hapus_piutang)

        idTransaksi = intent.getLongExtra("ID_TRANSAKSI", -1L)

        etNominal = findViewById(R.id.etEditNominalPiutang)
        etKeterangan = findViewById(R.id.etEditKeteranganPiutang)

        findViewById<TextView>(R.id.btnKembaliEditPiutang)
            .setOnClickListener {
                finish()
            }

        tampilkanDataPiutang()

        findViewById<Button>(R.id.btnSimpanEditPiutang)
            .setOnClickListener {
                simpanPerubahan()
            }

        findViewById<Button>(R.id.btnHapusPiutang)
            .setOnClickListener {
                konfirmasiHapusPiutang()
            }
    }

    private fun ambilTransaksi(): RiwayatTransaksi? {
        return StokManager
            .ambilRiwayatTransaksi(this)
            .find { it.id == idTransaksi }
    }

    private fun tampilkanDataPiutang() {

        val transaksi = ambilTransaksi()

        if (transaksi == null) {
            Toast.makeText(
                this,
                "Data piutang tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.tvEditPiutangNamaProduk).text =
            transaksi.namaProduk

        findViewById<TextView>(R.id.tvEditPiutangNomorTujuan).text =
            transaksi.nomorTujuan

        findViewById<TextView>(R.id.tvEditPiutangHarga).text =
            "Rp${rupiah.format(transaksi.harga)}"

        etNominal.setText(
            transaksi.nominalPiutang.toString()
        )

        etKeterangan.setText(
            transaksi.keteranganPiutang
        )
    }

    private fun simpanPerubahan() {

        val nominal = etNominal.text
            .toString()
            .trim()
            .toLongOrNull()

        val keterangan = etKeterangan.text
            .toString()
            .trim()

        if (nominal == null || nominal <= 0L) {
            etNominal.error = "Masukkan nominal yang valid"
            etNominal.requestFocus()
            return
        }

        if (keterangan.isEmpty()) {
            etKeterangan.error = "Masukkan keterangan piutang"
            etKeterangan.requestFocus()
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

        daftar[posisi] = daftar[posisi].copy(
            nominalPiutang = nominal,
            keteranganPiutang = keterangan
        )

        StokManager.simpanRiwayatTransaksi(
            this,
            daftar
        )

        Toast.makeText(
            this,
            "Perubahan piutang berhasil disimpan",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }

    private fun konfirmasiHapusPiutang() {

        AlertDialog.Builder(this)
            .setTitle("Hapus Piutang")
            .setMessage(
                "Apakah piutang ini sudah dibayar dan ingin dihapus?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Sudah Bayar") { _, _ ->
                hapusPiutang()
            }
            .show()
    }

    private fun hapusPiutang() {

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

        daftar[posisi] = daftar[posisi].copy(
            status = "Transaksi Sukses",
            nominalPiutang = 0L,
            keteranganPiutang = ""
        )

        StokManager.simpanRiwayatTransaksi(
            this,
            daftar
        )

        Toast.makeText(
            this,
            "Piutang berhasil dihapus. Transaksi sudah dibayar.",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
