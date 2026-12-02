
package com.example.digipay

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryPiutangActivity : AppCompatActivity() {

    private lateinit var llDaftarHistoryPiutang: LinearLayout
    private lateinit var tvHistoryPiutangKosong: TextView
    private lateinit var edtCariHistoryPiutang: EditText

    private lateinit var tvStokHistoryPiutang: TextView
    private lateinit var tvPiutangTransaksi: TextView
    private lateinit var tvTotalHistoryPiutang: TextView

    private val formatRupiah =
        NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history_piutang)

        llDaftarHistoryPiutang =
            findViewById(R.id.llDaftarHistoryPiutang)

        tvHistoryPiutangKosong =
            findViewById(R.id.tvHistoryPiutangKosong)

        edtCariHistoryPiutang =
            findViewById(R.id.edtCariHistoryPiutang)

        tvStokHistoryPiutang =
            findViewById(R.id.tvStokHistoryPiutang)

        tvPiutangTransaksi =
            findViewById(R.id.tvPiutangTransaksi)

        tvTotalHistoryPiutang =
            findViewById(R.id.tvTotalHistoryPiutang)

        findViewById<ImageView>(
            R.id.btnKembaliHistoryPiutang
        ).setOnClickListener {
            finish()
        }

        edtCariHistoryPiutang.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    tampilkanRiwayatPiutang()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )
    }

    override fun onResume() {
        super.onResume()
        tampilkanRiwayatPiutang()
    }

    // MENAMPILKAN DATA PIUTANG
    private fun tampilkanRiwayatPiutang() {

        val semuaRiwayat =
            StokManager.ambilRiwayatTransaksi(this)

        val daftarPiutang = semuaRiwayat.filter {
            it.status == "Sukses (Piutang)"
        }

        // RINGKASAN STOK
        val saldoStok = StokManager.ambilSaldo(this)

        tvStokHistoryPiutang.text =
            "Rp ${formatRupiah.format(saldoStok)},-"

        // TOTAL PIUTANG TRANSAKSI
        val totalPiutang = daftarPiutang.sumOf {
            it.nominalPiutang
        }

        tvPiutangTransaksi.text =
            "Rp ${formatRupiah.format(totalPiutang)},-"

        tvTotalHistoryPiutang.text =
            "Rp ${formatRupiah.format(totalPiutang)},-"

        // PENCARIAN
        val kataKunci = edtCariHistoryPiutang.text
            .toString()
            .trim()
            .lowercase(Locale.getDefault())

        val hasilPencarian = daftarPiutang.filter { riwayat ->

            riwayat.namaProduk.lowercase(Locale.getDefault())
                .contains(kataKunci) ||

                    riwayat.keteranganPiutang.lowercase(Locale.getDefault())
                        .contains(kataKunci) ||

                    riwayat.nomorTujuan.lowercase(Locale.getDefault())
                        .contains(kataKunci)
        }

        llDaftarHistoryPiutang.removeAllViews()

        if (hasilPencarian.isEmpty()) {

            tvHistoryPiutangKosong.visibility = View.VISIBLE

            tvHistoryPiutangKosong.text =
                if (daftarPiutang.isEmpty()) {
                    "Belum ada transaksi piutang"
                } else {
                    "Transaksi piutang tidak ditemukan"
                }

        } else {

            tvHistoryPiutangKosong.visibility = View.GONE

            for (riwayat in hasilPencarian) {

                val item = LayoutInflater.from(this).inflate(
                    R.layout.item_history_piutang,
                    llDaftarHistoryPiutang,
                    false
                )

                val tvNamaProduk =
                    item.findViewById<TextView>(
                        R.id.tvNamaProdukPiutang
                    )

                val tvStatusTransaksi =
                    item.findViewById<TextView>(
                        R.id.tvStatusTransaksiPiutang
                    )

                val tvLabelPiutang =
                    item.findViewById<TextView>(
                        R.id.tvLabelPiutang
                    )

                val tvKeterangan =
                    item.findViewById<TextView>(
                        R.id.tvKeteranganPiutang
                    )

                val tvTanggalWaktu =
                    item.findViewById<TextView>(
                        R.id.tvTanggalWaktuPiutang
                    )

                val tvHargaProduk =
                    item.findViewById<TextView>(
                        R.id.tvHargaProdukPiutang
                    )

                val tvNominalPiutang =
                    item.findViewById<TextView>(
                        R.id.tvNominalPiutang
                    )

                // NAMA PRODUK
                tvNamaProduk.text = riwayat.namaProduk

                // STATUS TRANSAKSI
                tvStatusTransaksi.text = "Transaksi Sukses"

                // STATUS PIUTANG
                tvLabelPiutang.text = "Piutang"

                // KETERANGAN YANG DIISI SAAT MENANDAI PIUTANG
                tvKeterangan.text =
                    riwayat.keteranganPiutang.ifBlank {
                        "Tidak ada keterangan"
                    }

                // TANGGAL DAN WAKTU
                tvTanggalWaktu.text = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale("id", "ID")
                ).format(Date(riwayat.tanggal))

                // HARGA PRODUK
                tvHargaProduk.text =
                    formatRupiah.format(riwayat.harga)

                // NOMINAL PIUTANG YANG SUDAH DIEDIT
                tvNominalPiutang.text =
                    formatRupiah.format(riwayat.nominalPiutang)

                // KLIK TRANSAKSI
                item.setOnClickListener {
                    tampilkanMenuPiutang(riwayat)
                }

                llDaftarHistoryPiutang.addView(item)
            }
        }
    }

    // MENU TINDAKAN PIUTANG
    private fun tampilkanMenuPiutang(
        riwayat: RiwayatTransaksi
    ) {

        val pilihan = arrayOf(
            "Info Detail",
            "Edit/Hapus Piutang",
            "Cetak Struk",
            "Hapus"
        )

        AlertDialog.Builder(this)
            .setTitle(riwayat.namaProduk)
            .setItems(pilihan) { _, posisi ->

                when (posisi) {

                    // INFO DETAIL
                    0 -> {
                        bukaHalaman(
                            DetailTransaksiActivity::class.java,
                            riwayat.id
                        )
                    }

                    // EDIT/HAPUS PIUTANG
                    1 -> {
                        bukaHalaman(
                            EditHapusPiutangActivity::class.java,
                            riwayat.id
                        )
                    }

                    // CETAK STRUK
                    2 -> {
                        bukaHalaman(
                            CetakStrukActivity::class.java,
                            riwayat.id
                        )
                    }

                    // HAPUS
                    3 -> {
                        bukaHalaman(
                            KonfirmasiHapusTransaksiActivity::class.java,
                            riwayat.id
                        )
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // MEMBUKA HALAMAN DENGAN ID TRANSAKSI YANG SAMA
    private fun bukaHalaman(
        tujuan: Class<*>,
        idTransaksi: Long
    ) {

        val intent = Intent(this, tujuan)

        intent.putExtra(
            "ID_TRANSAKSI",
            idTransaksi
        )

        startActivity(intent)
    }
}
