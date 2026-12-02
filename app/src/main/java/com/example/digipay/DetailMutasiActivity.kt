
package com.example.digipay

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailMutasiActivity : AppCompatActivity() {

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_mutasi)

        val tanggal = intent.getLongExtra("tanggal", 0L)
        val jumlah = intent.getLongExtra("jumlah", 0L)
        val stokAwal = intent.getLongExtra("stokAwal", 0L)
        val stokAkhir = intent.getLongExtra("stokAkhir", 0L)

        findViewById<TextView>(
            R.id.btnKembaliDetailMutasi
        ).setOnClickListener {
            finish()
        }

        findViewById<TextView>(
            R.id.tvDetailKeteranganMutasi
        ).text = "Tiket Deposit Stok"

        findViewById<TextView>(
            R.id.tvDetailTanggalMutasi
        ).text = SimpleDateFormat(
            "EEEE, dd MMMM yyyy - HH:mm",
            Locale("id", "ID")
        ).format(Date(tanggal))

        findViewById<TextView>(
            R.id.tvDetailJumlahMutasi
        ).text = "+ ${formatRupiah.format(jumlah)}"

        findViewById<TextView>(
            R.id.tvDetailStokAwalMutasi
        ).text = formatRupiah.format(stokAwal)

        findViewById<TextView>(
            R.id.tvDetailStokAkhirMutasi
        ).text = formatRupiah.format(stokAkhir)
    }
}
