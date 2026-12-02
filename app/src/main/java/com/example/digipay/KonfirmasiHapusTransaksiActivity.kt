
package com.example.digipay

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

class KonfirmasiHapusTransaksiActivity : AppCompatActivity() {

    private var idTransaksi: Long = -1L

    private lateinit var tvNamaProduk: TextView
    private lateinit var tvNomorTujuan: TextView
    private lateinit var tvHarga: TextView

    private val formatRupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_hapus_transaksi)

        tvNamaProduk = findViewById(R.id.tvKonfirmasiNamaProduk)
        tvNomorTujuan = findViewById(R.id.tvKonfirmasiNomorTujuan)
        tvHarga = findViewById(R.id.tvKonfirmasiHarga)

        idTransaksi = intent.getLongExtra("ID_TRANSAKSI", -1L)

        val riwayat = StokManager.ambilRiwayatTransaksi(this)
            .find { it.id == idTransaksi }

        if (riwayat == null) {
            Toast.makeText(
                this,
                "Transaksi tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        tvNamaProduk.text = riwayat.namaProduk
        tvNomorTujuan.text = riwayat.nomorTujuan
        tvHarga.text = formatRupiah.format(riwayat.harga)

        findViewById<TextView>(R.id.btnKembaliKonfirmasiHapus)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnBatalHapusTransaksi)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnKonfirmasiHapusTransaksi)
            .setOnClickListener {
                tampilkanDialogHapus()
            }
    }

    private fun tampilkanDialogHapus() {

        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage(
                "Apakah Anda yakin ingin menghapus transaksi ini?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Hapus") { _, _ ->
                hapusTransaksi()
            }
            .show()
    }

    private fun hapusTransaksi() {

        val daftar = StokManager.ambilRiwayatTransaksi(this)
            .toMutableList()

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

        val transaksiDihapus = daftar[posisi]

        // SIMPAN DATA SEMENTARA UNTUK UNDO
        val json = JSONObject().apply {
            put("id", transaksiDihapus.id)
            put("namaOperator", transaksiDihapus.namaOperator)
            put("namaProduk", transaksiDihapus.namaProduk)
            put("nomorTujuan", transaksiDihapus.nomorTujuan)
            put("harga", transaksiDihapus.harga)
            put("stokAwal", transaksiDihapus.stokAwal)
            put("stokAkhir", transaksiDihapus.stokAkhir)
            put("tanggal", transaksiDihapus.tanggal)
            put("status", transaksiDihapus.status)
            put("nominalPiutang", transaksiDihapus.nominalPiutang)
            put("keteranganPiutang", transaksiDihapus.keteranganPiutang)
        }

        getSharedPreferences("hapus_transaksi_undo", MODE_PRIVATE)
            .edit()
            .putString("transaksi_dihapus", json.toString())
            .apply()

        // HAPUS DARI HISTORY
        daftar.removeAt(posisi)

        StokManager.simpanRiwayatTransaksi(this, daftar)

        setResult(RESULT_OK)

        Toast.makeText(
            this,
            "Transaksi berhasil dihapus",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
