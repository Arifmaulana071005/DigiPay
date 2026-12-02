
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PanduanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panduan)

        findViewById<TextView>(R.id.btnKembaliPanduan).setOnClickListener {
            finish()
        }

        val daftarMenu = listOf(
            R.id.menuPanduanMemulai to "Memulai Aplikasi",
            R.id.menuPanduanStok to "Mengelola Stok",
            R.id.menuPanduanTransaksi to "Melakukan Transaksi",
            R.id.menuPanduanTarik to "Tarik Stok",
            R.id.menuPanduanRiwayat to "Riwayat Transaksi",
            R.id.menuPanduanPiutang to "Mengelola Piutang",
            R.id.menuPanduanMutasi to "Cek Mutasi",
            R.id.menuPanduanPengaturan to "Pengaturan dan Bantuan"
        )

        daftarMenu.forEach { (idMenu, judul) ->
            findViewById<TextView>(idMenu).setOnClickListener {
                val intent = Intent(this, DetailPanduanActivity::class.java)
                intent.putExtra("JUDUL_PANDUAN", judul)
                startActivity(intent)
            }
        }
    }
}
