
package com.example.digipay

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailTiketActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_tiket)

        val nominal = intent.getLongExtra("nominal_tiket", 0L)
        val tanggal = intent.getLongExtra("tanggal_tiket", 0L)
        val status = intent.getStringExtra("status_tiket") ?: "Berhasil"

        val formatRupiah =
            NumberFormat.getNumberInstance(Locale("in", "ID"))

        val formatTanggal =
            SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("id", "ID"))

        findViewById<TextView>(R.id.tvNominalDetailTiket).text =
            "Rp ${formatRupiah.format(nominal)}"

        findViewById<TextView>(R.id.tvTanggalDetailTiket).text =
            formatTanggal.format(Date(tanggal))

        findViewById<TextView>(R.id.tvStatusDetailTiket).text = status

        findViewById<TextView>(R.id.tvKeteranganDetailTiket).text =
            if (status == "Berhasil") {
                "Tiket tambah stok berhasil diproses."
            } else {
                "Tiket tambah stok sedang menunggu proses."
            }

        findViewById<TextView>(R.id.btnKembaliDetailTiket)
            .setOnClickListener {
                finish()
            }
    }
}
