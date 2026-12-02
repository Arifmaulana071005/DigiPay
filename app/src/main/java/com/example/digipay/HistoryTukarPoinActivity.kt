
package com.example.digipay

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryTukarPoinActivity : AppCompatActivity() {

    private lateinit var llDaftarHistory: LinearLayout
    private lateinit var tvHistoryKosong: TextView
    private lateinit var edtCariHistory: EditText

    private val formatRupiah =
        NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history_tukar_poin)

        llDaftarHistory = findViewById(
            R.id.llDaftarHistoryTukarPoin
        )

        tvHistoryKosong = findViewById(
            R.id.tvHistoryTukarPoinKosong
        )

        edtCariHistory = findViewById(
            R.id.edtCariHistoryTukarPoin
        )

        // TOMBOL KEMBALI
        findViewById<TextView>(
            R.id.btnKembaliHistoryTukarPoin
        ).setOnClickListener {
            finish()
        }

        // TOMBOL CARI
        findViewById<Button>(
            R.id.btnCariHistoryTukarPoin
        ).setOnClickListener {
            tampilkanRiwayat(
                edtCariHistory.text.toString().trim()
            )
        }

        tampilkanRiwayat()
    }

    override fun onResume() {
        super.onResume()

        if (::llDaftarHistory.isInitialized) {
            tampilkanRiwayat(
                edtCariHistory.text.toString().trim()
            )
        }
    }

    // MENAMPILKAN RIWAYAT PENUKARAN POIN
    private fun tampilkanRiwayat(query: String = "") {

        llDaftarHistory.removeAllViews()

        val daftarSemua =
            StokManager.ambilRiwayatTukarPoin(this)

        // FILTER PENCARIAN
        val daftar = daftarSemua.filter { riwayat ->

            riwayat.poinDitukar.toString().contains(
                query,
                ignoreCase = true
            ) ||
                    riwayat.saldoDidapat.toString().contains(
                        query,
                        ignoreCase = true
                    ) ||
                    formatRupiah.format(riwayat.saldoDidapat).contains(
                        query,
                        ignoreCase = true
                    ) ||
                    riwayat.poinAkhir.toString().contains(
                        query,
                        ignoreCase = true
                    )
        }

        // JIKA DATA KOSONG
        if (daftar.isEmpty()) {

            tvHistoryKosong.visibility = View.VISIBLE

            tvHistoryKosong.text = if (query.isBlank()) {
                "Belum ada riwayat penukaran poin"
            } else {
                "Riwayat penukaran tidak ditemukan"
            }

            llDaftarHistory.addView(tvHistoryKosong)
            return
        }

        tvHistoryKosong.visibility = View.GONE

        val inflater = LayoutInflater.from(this)

        daftar.forEach { riwayat ->

            val item = inflater.inflate(
                R.layout.item_history_tukar_poin,
                llDaftarHistory,
                false
            )

            val tvStatus = item.findViewById<TextView>(
                R.id.tvStatusTukarPoin
            )

            val tvJumlahPoin = item.findViewById<TextView>(
                R.id.tvJumlahPoinHistory
            )

            val tvTanggal = item.findViewById<TextView>(
                R.id.tvTanggalTukarPoin
            )

            val tvWaktu = item.findViewById<TextView>(
                R.id.tvWaktuTukarPoin
            )

            val tvSaldoDidapat = item.findViewById<TextView>(
                R.id.tvSaldoDidapatHistory
            )

            val tvPerhitungan = item.findViewById<TextView>(
                R.id.tvPerhitunganSaldoTukarPoin
            )

            val tvSisaPoin = item.findViewById<TextView>(
                R.id.tvSisaPoinHistory
            )

            // STATUS
            tvStatus.text = "Penukaran Berhasil"

            // JUMLAH POIN
            tvJumlahPoin.text =
                "Penukaran ${riwayat.poinDitukar} Poin"

            // TANGGAL
            tvTanggal.text = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale("id", "ID")
            ).format(Date(riwayat.tanggal))

            // WAKTU
            tvWaktu.text = SimpleDateFormat(
                "HH:mm:ss",
                Locale("id", "ID")
            ).format(Date(riwayat.tanggal))

            // SALDO YANG DIDAPAT
            tvSaldoDidapat.text =
                "+Rp${formatRupiah.format(riwayat.saldoDidapat)}"

            // PERHITUNGAN SALDO
            val saldoAwal =
                formatRupiah.format(riwayat.saldoAwal)

            val saldoDidapat =
                formatRupiah.format(riwayat.saldoDidapat)

            val saldoAkhir =
                formatRupiah.format(riwayat.saldoAkhir)

            tvPerhitungan.text =
                "Rp$saldoAwal + Rp$saldoDidapat = Rp$saldoAkhir"

            // SISA POIN
            tvSisaPoin.text =
                "Sisa poin: ${riwayat.poinAkhir}"

            llDaftarHistory.addView(item)
        }
    }
}
