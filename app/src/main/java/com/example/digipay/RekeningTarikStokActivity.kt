
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class RekeningTarikStokActivity : AppCompatActivity() {

    private lateinit var edtNomorRekening: EditText

    private var namaBank = ""
    private var nominalTarik = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rekening_tarik_stok)

        edtNomorRekening =
            findViewById(R.id.edtNomorRekeningTarik)

        namaBank =
            intent.getStringExtra("nama_bank") ?: "BCA"

        nominalTarik =
            intent.getLongExtra("nominal_tarik", 0L)

        findViewById<TextView>(R.id.tvBankRekeningTarik).text =
            "Bank $namaBank"

        findViewById<TextView>(R.id.tvNominalRekeningTarik).text =
            "Nominal: Rp${formatHarga(nominalTarik)}"

        findViewById<TextView>(R.id.btnKembaliRekeningTarik)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnLanjutRekeningTarik)
            .setOnClickListener {

                val nomorRekening =
                    edtNomorRekening.text.toString().trim()

                if (nomorRekening.isEmpty()) {
                    edtNomorRekening.error =
                        "Nomor rekening wajib diisi"
                    return@setOnClickListener
                }

                if (nomorRekening.length < 6) {
                    edtNomorRekening.error =
                        "Nomor rekening minimal 6 digit"
                    return@setOnClickListener
                }

                val intent = Intent(
                    this,
                    KonfirmasiTarikStokActivity::class.java
                )

                intent.putExtra("nama_bank", namaBank)
                intent.putExtra("nominal_tarik", nominalTarik)
                intent.putExtra("nomor_rekening", nomorRekening)

                startActivity(intent)
            }
    }

    private fun formatHarga(harga: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(harga)
    }
}
