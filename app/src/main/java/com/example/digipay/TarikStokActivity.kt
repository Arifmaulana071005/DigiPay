
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity

class TarikStokActivity : AppCompatActivity() {

    private lateinit var edtCariBank: EditText

    private val daftarBank = listOf(
        Pair(R.id.rowBca, R.id.logoBca),
        Pair(R.id.rowSeabank, R.id.logoSeabank),
        Pair(R.id.rowBri, R.id.logoBri),
        Pair(R.id.rowMandiri, R.id.logoMandiri),
        Pair(R.id.rowBni, R.id.logoBni),
        Pair(R.id.rowBsi, R.id.logoBsi)
    )

    private val namaBank = listOf(
        "BCA",
        "SEABANK",
        "BRI",
        "MANDIRI",
        "BNI",
        "BSI"
    )

    private val logoBank = listOf(
        R.drawable.logo_bca,
        R.drawable.logo_seabank,
        R.drawable.logo_bri,
        R.drawable.logo_mandiri,
        R.drawable.logo_bni,
        R.drawable.logo_bsi
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tarik_stok)

        val btnKembali = findViewById<TextView>(R.id.btnKembaliTarik)
        val btnCari = findViewById<ImageButton>(R.id.btnCariBank)
        edtCariBank = findViewById(R.id.edtCariBank)

        btnKembali.setOnClickListener {
            finish()
        }

        // Menampilkan logo dan mengatur klik setiap bank.
        for (i in daftarBank.indices) {

            val row = findViewById<LinearLayout>(daftarBank[i].first)
            val logo = findViewById<ImageView>(daftarBank[i].second)

            logo.setImageResource(logoBank[i])

            row.setOnClickListener {

                val intent = Intent(
                    this,
                    NominalTarikStokActivity::class.java
                )

                intent.putExtra("nama_bank", namaBank[i])

                startActivity(intent)
            }
        }

        // Tombol pencarian.
        btnCari.setOnClickListener {
            if (edtCariBank.visibility == View.GONE) {
                edtCariBank.visibility = View.VISIBLE
                edtCariBank.requestFocus()
            } else {
                edtCariBank.text.clear()
                edtCariBank.visibility = View.GONE
            }
        }

        // Filter daftar bank.
        edtCariBank.addTextChangedListener(object : TextWatcher {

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
                val kataKunci = s.toString().trim().lowercase()

                for (i in daftarBank.indices) {
                    val row = findViewById<View>(daftarBank[i].first)

                    row.visibility = if (
                        namaBank[i].lowercase().contains(kataKunci)
                    ) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
