
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MutasiActivity : AppCompatActivity() {

    private lateinit var llDaftarMutasi: LinearLayout
    private lateinit var tvMutasiKosong: TextView
    private lateinit var edtCariMutasi: EditText
    private lateinit var tvJumlahMutasi: TextView
    private lateinit var btnTampilkanLebihBanyak: Button

    // Jumlah data yang ditampilkan
    private var jumlahDitampilkan = 10

    private val formatRupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val hapusMutasiLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data

                // Ambil data mutasi yang dihapus
                val mutasiDihapus = RiwayatMutasi(
                    id = data?.getLongExtra("id", 0L) ?: 0L,
                    keterangan = data?.getStringExtra("keterangan")
                        ?: "Tiket Deposit Stok",
                    tanggal = data?.getLongExtra("tanggal", 0L) ?: 0L,
                    jumlah = data?.getLongExtra("jumlah", 0L) ?: 0L,
                    stokAwal = data?.getLongExtra("stokAwal", 0L) ?: 0L,
                    stokAkhir = data?.getLongExtra("stokAkhir", 0L) ?: 0L
                )

                tampilkanMutasi(
                    edtCariMutasi.text.toString().trim()
                )

                Snackbar.make(
                    llDaftarMutasi,
                    "Riwayat mutasi berhasil dihapus",
                    Snackbar.LENGTH_LONG
                ).setAction("UNDO") {

                    val daftarMutasi =
                        StokManager.ambilRiwayatMutasi(this).toMutableList()

                    if (daftarMutasi.none {
                            it.id == mutasiDihapus.id
                        }) {

                        daftarMutasi.add(mutasiDihapus)
                    }

                    StokManager.simpanRiwayatMutasi(
                        this,
                        daftarMutasi
                    )

                    tampilkanMutasi(
                        edtCariMutasi.text.toString().trim()
                    )

                    Toast.makeText(
                        this,
                        "Riwayat mutasi berhasil dikembalikan",
                        Toast.LENGTH_SHORT
                    ).show()

                }.show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mutasi)

        llDaftarMutasi = findViewById(R.id.llDaftarMutasi)
        tvMutasiKosong = findViewById(R.id.tvMutasiKosong)
        edtCariMutasi = findViewById(R.id.edtCariMutasi)
        tvJumlahMutasi = findViewById(R.id.tvJumlahMutasi)

        btnTampilkanLebihBanyak =
            findViewById(R.id.btnTampilkanLebihBanyakMutasi)

        val btnKembali =
            findViewById<TextView>(R.id.btnKembaliMutasi)

        val btnCari =
            findViewById<Button>(R.id.btnCariMutasi)

        // TOMBOL KEMBALI
        btnKembali.setOnClickListener {
            finish()
        }

        // TOMBOL CARI
        btnCari.setOnClickListener {

            jumlahDitampilkan = 10

            tampilkanMutasi(
                edtCariMutasi.text.toString().trim()
            )
        }

        // TOMBOL TAMPILKAN LEBIH BANYAK
        btnTampilkanLebihBanyak.setOnClickListener {

            jumlahDitampilkan += 10

            tampilkanMutasi(
                edtCariMutasi.text.toString().trim()
            )
        }

        tampilkanMutasi()
    }

    // MENAMPILKAN RIWAYAT MUTASI
    private fun tampilkanMutasi(query: String = "") {

        llDaftarMutasi.removeAllViews()

        val semuaMutasi =
            StokManager.ambilRiwayatMutasi(this)
                .sortedByDescending { it.tanggal }

        val angkaCari = query.filter { it.isDigit() }

        // FILTER PENCARIAN
        val daftarMutasi = if (query.isBlank()) {
            semuaMutasi
        } else {
            semuaMutasi.filter { mutasi ->

                mutasi.keterangan.contains(
                    query,
                    ignoreCase = true
                ) ||

                        "Tiket Deposit Stok".contains(
                            query,
                            ignoreCase = true
                        ) ||

                        formatRupiah.format(mutasi.jumlah).contains(
                            query,
                            ignoreCase = true
                        ) ||

                        (
                                angkaCari.isNotEmpty() &&
                                        mutasi.jumlah.toString().contains(angkaCari)
                                )
            }
        }

        // JIKA DATA TIDAK DITEMUKAN
        if (daftarMutasi.isEmpty()) {

            tvJumlahMutasi.text = "Menampilkan 0 dari 0 data"

            tvMutasiKosong.visibility = View.VISIBLE

            tvMutasiKosong.text = if (query.isBlank()) {
                "Belum ada riwayat penambahan stok"
            } else {
                "Mutasi tidak ditemukan"
            }

            llDaftarMutasi.addView(tvMutasiKosong)

            btnTampilkanLebihBanyak.visibility = View.GONE

            return
        }

        tvMutasiKosong.visibility = View.GONE

        // BATASI JUMLAH DATA
        val jumlahData = minOf(jumlahDitampilkan, daftarMutasi.size)

        tvJumlahMutasi.text =
            "Menampilkan $jumlahData dari ${daftarMutasi.size} data"

        // TAMPILKAN DATA MUTASI
        for (mutasi in daftarMutasi.take(jumlahData)) {

            val view = LayoutInflater.from(this)
                .inflate(
                    R.layout.item_mutasi,
                    llDaftarMutasi,
                    false
                )

            val tvKeterangan =
                view.findViewById<TextView>(R.id.tvMutasiKeterangan)

            val tvTanggal =
                view.findViewById<TextView>(R.id.tvMutasiTanggal)

            val tvJumlah =
                view.findViewById<TextView>(R.id.tvMutasiJumlah)

            val tvPerhitungan =
                view.findViewById<TextView>(R.id.tvMutasiPerhitungan)

            tvKeterangan.text = "Tiket Deposit Stok"

            tvTanggal.text = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            ).format(Date(mutasi.tanggal))

            tvJumlah.text =
                "+ ${formatRupiah.format(mutasi.jumlah)}"

            tvPerhitungan.text =
                "${formatRupiah.format(mutasi.stokAwal)} + " +
                        "${formatRupiah.format(mutasi.jumlah)} = " +
                        "${formatRupiah.format(mutasi.stokAkhir)}"

            view.setOnClickListener {
                tampilkanMenuMutasi(mutasi)
            }

            llDaftarMutasi.addView(view)
        }

        // TOMBOL TAMPILKAN LEBIH BANYAK
        if (jumlahData < daftarMutasi.size) {
            btnTampilkanLebihBanyak.visibility = View.VISIBLE
        } else {
            btnTampilkanLebihBanyak.visibility = View.GONE
        }
    }

    // MENU MUTASI
    private fun tampilkanMenuMutasi(mutasi: RiwayatMutasi) {

        val pilihan = arrayOf(
            "Info Detail",
            "Ajukan Komplain",
            "Hapus"
        )

        AlertDialog.Builder(this)
            .setTitle("Pilihan Mutasi")
            .setItems(pilihan) { _, posisi ->

                when (posisi) {

                    // INFO DETAIL
                    0 -> {

                        val intent = Intent(
                            this,
                            DetailMutasiActivity::class.java
                        )

                        intent.putExtra("tanggal", mutasi.tanggal)
                        intent.putExtra("jumlah", mutasi.jumlah)
                        intent.putExtra("stokAwal", mutasi.stokAwal)
                        intent.putExtra("stokAkhir", mutasi.stokAkhir)

                        startActivity(intent)
                    }

                    // AJUKAN KOMPLAIN
                    1 -> {
                        ajukanKomplain(mutasi)
                    }

                    // HAPUS
                    2 -> {

                        val intent = Intent(
                            this,
                            KonfirmasiHapusMutasiActivity::class.java
                        )

                        intent.putExtra("mutasiId", mutasi.id)

                        hapusMutasiLauncher.launch(intent)
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // AJUKAN KOMPLAIN MELALUI WHATSAPP
    private fun ajukanKomplain(mutasi: RiwayatMutasi) {

        val formatTanggal = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale("id", "ID")
        ).format(Date(mutasi.tanggal))

        val pesan = """
            Halo Admin, saya ingin mengajukan komplain terkait mutasi berikut:

            Keterangan: Tiket Deposit Stok
            Tanggal: $formatTanggal
            Jumlah: ${formatRupiah.format(mutasi.jumlah)}
            Stok Awal: ${formatRupiah.format(mutasi.stokAwal)}
            Stok Akhir: ${formatRupiah.format(mutasi.stokAkhir)}

            Mohon bantuannya. Terima kasih.
        """.trimIndent()

        try {

            val pesanEncode = URLEncoder.encode(
                pesan,
                "UTF-8"
            )

            val url =
                "https://wa.me/6283898695753?text=$pesanEncode"

            val intent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse(url)
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Tidak dapat membuka WhatsApp",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
