
package com.example.digipay

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class KonfirmasiHapusMutasiActivity : AppCompatActivity() {

    private var mutasiId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_hapus_mutasi)

        mutasiId = intent.getLongExtra("mutasiId", -1L)

        findViewById<Button>(
            R.id.btnBatalHapusMutasi
        ).setOnClickListener {
            finish()
        }

        findViewById<Button>(
            R.id.btnKonfirmasiHapusMutasi
        ).setOnClickListener {
            hapusMutasi()
        }
    }

    private fun hapusMutasi() {

        if (mutasiId == -1L) {
            Toast.makeText(
                this,
                "Data mutasi tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        val daftarMutasi = StokManager.ambilRiwayatMutasi(this).toMutableList()

        val mutasiDihapus = daftarMutasi.find {
            it.id == mutasiId
        }

        if (mutasiDihapus == null) {
            Toast.makeText(
                this,
                "Data mutasi tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        daftarMutasi.removeAll {
            it.id == mutasiId
        }

        StokManager.simpanRiwayatMutasi(
            this,
            daftarMutasi
        )

        val hasil = android.content.Intent().apply {
            putExtra("id", mutasiDihapus.id)
            putExtra("keterangan", mutasiDihapus.keterangan)
            putExtra("tanggal", mutasiDihapus.tanggal)
            putExtra("jumlah", mutasiDihapus.jumlah)
            putExtra("stokAwal", mutasiDihapus.stokAwal)
            putExtra("stokAkhir", mutasiDihapus.stokAkhir)
        }

        setResult(Activity.RESULT_OK, hasil)

        Toast.makeText(
            this,
            "Riwayat mutasi berhasil dihapus.",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
