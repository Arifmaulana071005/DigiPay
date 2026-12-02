
package com.example.digipay

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailTransaksiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_transaksi)

        findViewById<TextView>(R.id.btnKembaliDetailTransaksi)
            .setOnClickListener {
                finish()
            }

        val idTransaksi = intent.getLongExtra("ID_TRANSAKSI", -1L)

        val daftar = StokManager.ambilRiwayatTransaksi(this)
        val transaksi = daftar.find { it.id == idTransaksi }

        if (transaksi == null) {
            finish()
            return
        }

        val rupiah = NumberFormat.getNumberInstance(Locale("id", "ID"))

        val tanggal = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale("id", "ID")
        ).format(Date(transaksi.tanggal))

        findViewById<TextView>(R.id.tvDetailTanggal).text = tanggal

        findViewById<TextView>(R.id.tvDetailProduk).text =
            transaksi.namaProduk

        findViewById<TextView>(R.id.tvDetailNomorTujuan).text =
            transaksi.nomorTujuan

        val tvStatus = findViewById<TextView>(R.id.tvDetailStatus)

        if (transaksi.status == "Sukses (Piutang)") {
            tvStatus.text = "Sukses (Piutang)"
            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#E53935")
            )
        } else {
            tvStatus.text = "Transaksi Sukses"
            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#159447")
            )
        }

        findViewById<TextView>(R.id.tvDetailHarga).text =
            "Rp${rupiah.format(transaksi.harga)}"

        findViewById<TextView>(R.id.tvDetailStokAwal).text =
            "Rp${rupiah.format(transaksi.stokAwal)}"

        findViewById<TextView>(R.id.tvDetailStokAkhir).text =
            "Rp${rupiah.format(transaksi.stokAkhir)}"
    }
}
