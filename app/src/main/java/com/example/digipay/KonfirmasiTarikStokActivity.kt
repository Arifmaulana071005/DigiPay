
package com.example.digipay

import android.os.Bundle
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class KonfirmasiTarikStokActivity : AppCompatActivity() {

    private var penarikanSedangDiproses = false

    private var namaBank = ""
    private var nomorRekening = ""
    private var nominalTarik = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_konfirmasi_tarik_stok)

        namaBank = intent.getStringExtra("nama_bank") ?: "BCA"
        nomorRekening =
            intent.getStringExtra("nomor_rekening") ?: ""

        nominalTarik =
            intent.getLongExtra("nominal_tarik", 0L)

        val btnKembali =
            findViewById<TextView>(R.id.btnKembaliKonfirmasiTarik)

        val btnKonfirmasi =
            findViewById<Button>(R.id.btnKonfirmasiTarik)

        val btnBatal =
            findViewById<Button>(R.id.btnBatalKonfirmasiTarik)

        val tvBank =
            findViewById<TextView>(R.id.tvBankKonfirmasiTarik)

        val tvRekening =
            findViewById<TextView>(R.id.tvRekeningKonfirmasiTarik)

        val tvNominal =
            findViewById<TextView>(R.id.tvNominalKonfirmasiTarik)

        val formatRupiah =
            NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        tvBank.text = namaBank
        tvRekening.text = nomorRekening
        tvNominal.text = formatRupiah.format(nominalTarik)

        btnKembali.setOnClickListener {
            finish()
        }

        btnBatal.setOnClickListener {
            finish()
        }

        btnKonfirmasi.setOnClickListener {

            if (penarikanSedangDiproses) {
                return@setOnClickListener
            }

            if (nomorRekening.isBlank() || nominalTarik <= 0L) {
                Toast.makeText(
                    this,
                    "Data penarikan tidak valid",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            penarikanSedangDiproses = true
            btnKonfirmasi.isEnabled = false

            val berhasil = StokManager.prosesPenarikan(
                context = this,
                namaBank = namaBank,
                nomorRekening = nomorRekening,
                nominal = nominalTarik
            )

            if (berhasil) {

                Toast.makeText(
                    applicationContext,
                    "Penarikan Stok Berhasil",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                penarikanSedangDiproses = false
                btnKonfirmasi.isEnabled = true

                AlertDialog.Builder(this)
                    .setTitle("Penarikan Gagal")
                    .setMessage(
                        "Saldo stok DigiPay tidak mencukupi atau data penarikan tidak valid."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }
}
