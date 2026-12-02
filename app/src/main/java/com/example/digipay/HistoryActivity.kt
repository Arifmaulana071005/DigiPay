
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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var llDaftarHistory: LinearLayout
    private lateinit var tvHistoryKosong: TextView
    private lateinit var edtCariHistory: EditText
    private lateinit var tvJumlahHistory: TextView
    private lateinit var btnTampilkanLebihBanyak: Button

    private var snackbarUndo: Snackbar? = null

    // Jumlah transaksi yang ditampilkan
    private var jumlahDitampilkan = 10

    private val formatRupiah =
        NumberFormat.getNumberInstance(Locale("id", "ID"))

    private val undoPrefs by lazy {
        getSharedPreferences("hapus_transaksi_undo", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        llDaftarHistory = findViewById(R.id.llDaftarHistory)
        tvHistoryKosong = findViewById(R.id.tvHistoryKosong)
        edtCariHistory = findViewById(R.id.edtCariHistory)
        tvJumlahHistory = findViewById(R.id.tvJumlahHistory)

        btnTampilkanLebihBanyak =
            findViewById(R.id.btnTampilkanLebihBanyakHistory)

        // TOMBOL KEMBALI
        findViewById<TextView>(R.id.btnKembaliHistory)
            .setOnClickListener {
                finish()
            }

        // TOMBOL CARI
        findViewById<Button>(R.id.btnCariHistory)
            .setOnClickListener {
                jumlahDitampilkan = 10

                tampilkanRiwayat(
                    edtCariHistory.text.toString().trim()
                )
            }

        // TOMBOL TAMPILKAN LEBIH BANYAK
        btnTampilkanLebihBanyak.setOnClickListener {
            jumlahDitampilkan += 10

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

            tampilkanUndo()
        }
    }

    // MENAMPILKAN RIWAYAT DAN MELAKUKAN PENCARIAN
    private fun tampilkanRiwayat(query: String = "") {

        llDaftarHistory.removeAllViews()

        val daftarSemua =
            StokManager.ambilRiwayatTransaksi(this)

        // FILTER PENCARIAN
        val daftar = daftarSemua.filter { riwayat ->

            riwayat.namaProduk.contains(
                query,
                ignoreCase = true
            ) ||
                    riwayat.nomorTujuan.contains(
                        query,
                        ignoreCase = true
                    )
        }

        // JIKA DATA TIDAK DITEMUKAN
        if (daftar.isEmpty()) {

            tvJumlahHistory.text = "Menampilkan 0 dari 0 data"

            tvHistoryKosong.visibility = View.VISIBLE

            tvHistoryKosong.text = if (query.isBlank()) {
                "Belum ada riwayat transaksi"
            } else {
                "Transaksi tidak ditemukan"
            }

            llDaftarHistory.addView(tvHistoryKosong)

            btnTampilkanLebihBanyak.visibility = View.GONE

            return
        }

        tvHistoryKosong.visibility = View.GONE

        // BATASI JUMLAH DATA YANG DITAMPILKAN
        val jumlahData = minOf(jumlahDitampilkan, daftar.size)

        tvJumlahHistory.text =
            "Menampilkan $jumlahData dari ${daftar.size} data"

        val inflater = LayoutInflater.from(this)

        daftar.take(jumlahData).forEach { riwayat ->

            val item = inflater.inflate(
                R.layout.item_history_transaksi,
                llDaftarHistory,
                false
            )

            val tvStatusUtama =
                item.findViewById<TextView>(R.id.tvStatusUtama)

            val tvStatusPiutang =
                item.findViewById<TextView>(R.id.tvStatusPiutang)

            val tvNamaProduk =
                item.findViewById<TextView>(
                    R.id.tvNamaProdukHistory
                )

            val tvTanggal =
                item.findViewById<TextView>(
                    R.id.tvTanggalHistory
                )

            val tvWaktu =
                item.findViewById<TextView>(
                    R.id.tvWaktuHistory
                )

            val tvPerhitungan =
                item.findViewById<TextView>(
                    R.id.tvPerhitunganStokHistory
                )

            // STATUS
            if (riwayat.status == "Sukses (Piutang)") {

                tvStatusUtama.text = "Sukses"
                tvStatusPiutang.visibility = View.VISIBLE

            } else {

                tvStatusUtama.text = "Transaksi Sukses"
                tvStatusPiutang.visibility = View.GONE
            }

            // NAMA PRODUK
            tvNamaProduk.text = riwayat.namaProduk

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

            // PERHITUNGAN STOK
            val stokAwal = formatRupiah.format(riwayat.stokAwal)
            val harga = formatRupiah.format(riwayat.harga)
            val stokAkhir = formatRupiah.format(riwayat.stokAkhir)

            tvPerhitungan.text =
                "Rp$stokAwal - Rp$harga = Rp$stokAkhir"

            // MENU TRANSAKSI
            item.setOnClickListener {
                tampilkanMenuTransaksi(riwayat)
            }

            llDaftarHistory.addView(item)
        }

        // TOMBOL LEBIH BANYAK
        if (jumlahData < daftar.size) {
            btnTampilkanLebihBanyak.visibility = View.VISIBLE
        } else {
            btnTampilkanLebihBanyak.visibility = View.GONE
        }
    }

    // MENU TRANSAKSI
    private fun tampilkanMenuTransaksi(
        riwayat: RiwayatTransaksi
    ) {

        val sudahPiutang =
            riwayat.status == "Sukses (Piutang)"

        val pilihan = if (sudahPiutang) {

            arrayOf(
                "Info Detail",
                "Edit/Hapus Piutang",
                "Cetak Struk",
                "Hapus"
            )

        } else {

            arrayOf(
                "Info Detail",
                "Tandai Piutang",
                "Cetak Struk",
                "Hapus"
            )
        }

        AlertDialog.Builder(this)
            .setTitle(riwayat.namaProduk)
            .setItems(pilihan) { _, posisi ->

                when (posisi) {

                    // INFO DETAIL
                    0 -> {

                        val intent = Intent(
                            this,
                            DetailTransaksiActivity::class.java
                        )

                        intent.putExtra(
                            "ID_TRANSAKSI",
                            riwayat.id
                        )

                        startActivity(intent)
                    }

                    // TANDAI / EDIT PIUTANG
                    1 -> {

                        val tujuan = if (sudahPiutang) {
                            EditHapusPiutangActivity::class.java
                        } else {
                            TandaiPiutangActivity::class.java
                        }

                        val intent = Intent(this, tujuan)

                        intent.putExtra(
                            "ID_TRANSAKSI",
                            riwayat.id
                        )

                        startActivity(intent)
                    }

                    // CETAK STRUK
                    2 -> {

                        val intent = Intent(
                            this,
                            CetakStrukActivity::class.java
                        )

                        intent.putExtra(
                            "ID_TRANSAKSI",
                            riwayat.id
                        )

                        startActivity(intent)
                    }

                    // HAPUS
                    3 -> {

                        val intent = Intent(
                            this,
                            KonfirmasiHapusTransaksiActivity::class.java
                        )

                        intent.putExtra(
                            "ID_TRANSAKSI",
                            riwayat.id
                        )

                        startActivity(intent)
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // MENAMPILKAN TOMBOL UNDO
    private fun tampilkanUndo() {

        if (snackbarUndo?.isShown == true) return

        val dataJson = undoPrefs.getString(
            "transaksi_dihapus",
            null
        ) ?: return

        snackbarUndo = Snackbar.make(
            llDaftarHistory,
            "Transaksi berhasil dihapus",
            Snackbar.LENGTH_LONG
        ).setAction("UNDO") {

            kembalikanTransaksi(dataJson)

        }.addCallback(object : Snackbar.Callback() {

            override fun onDismissed(
                transientBottomBar: Snackbar?,
                event: Int
            ) {
                super.onDismissed(transientBottomBar, event)

                // HAPUS DATA SEMENTARA SETELAH NOTIFIKASI SELESAI
                undoPrefs.edit()
                    .remove("transaksi_dihapus")
                    .apply()

                snackbarUndo = null
            }
        })

        snackbarUndo?.show()
    }

    // MENGEMBALIKAN TRANSAKSI
    private fun kembalikanTransaksi(dataJson: String) {

        try {

            val json = JSONObject(dataJson)

            val transaksi = RiwayatTransaksi(
                id = json.getLong("id"),
                namaOperator = json.getString("namaOperator"),
                namaProduk = json.getString("namaProduk"),
                nomorTujuan = json.getString("nomorTujuan"),
                harga = json.getLong("harga"),
                stokAwal = json.getLong("stokAwal"),
                stokAkhir = json.getLong("stokAkhir"),
                tanggal = json.getLong("tanggal"),
                status = json.optString(
                    "status",
                    "Transaksi Sukses"
                ),
                nominalPiutang = json.optLong(
                    "nominalPiutang",
                    0L
                ),
                keteranganPiutang = json.optString(
                    "keteranganPiutang",
                    ""
                )
            )

            val daftar = StokManager
                .ambilRiwayatTransaksi(this)
                .toMutableList()

            // HINDARI TRANSAKSI GANDA
            if (daftar.none { it.id == transaksi.id }) {

                daftar.add(transaksi)

                StokManager.simpanRiwayatTransaksi(
                    this,
                    daftar
                )
            }

            tampilkanRiwayat(
                edtCariHistory.text.toString().trim()
            )

            Toast.makeText(
                this,
                "Transaksi berhasil dikembalikan",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Gagal mengembalikan transaksi",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
