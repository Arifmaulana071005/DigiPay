
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class EwalletActivity : AppCompatActivity() {

    private lateinit var edtCariEwallet: EditText
    private lateinit var btnCariEwallet: ImageButton

    private val daftarBaris = mutableListOf<LinearLayout>()

    private val namaEwallet = listOf(
        "DANA",
        "Maxim",
        "GoPay",
        "ShopeePay",
        "OVO",
        "LinkAja"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ewallet)

        // Tombol kembali
        findViewById<TextView>(R.id.btnKembaliEwallet)
            .setOnClickListener {
                finish()
            }

        // Menghubungkan pencarian
        edtCariEwallet = findViewById(R.id.edtCariEwallet)
        btnCariEwallet = findViewById(R.id.btnCariEwallet)

        // Daftar baris E-Wallet
        daftarBaris.addAll(
            listOf(
                findViewById(R.id.rowDana),
                findViewById(R.id.rowMaxim),
                findViewById(R.id.rowGopay),
                findViewById(R.id.rowShopee),
                findViewById(R.id.rowOvo),
                findViewById(R.id.rowLinkaja)
            )
        )

        // Memasang logo
        findViewById<ImageView>(R.id.logoDana)
            .setImageResource(R.drawable.logo_dana)

        findViewById<ImageView>(R.id.logoMaxim)
            .setImageResource(R.drawable.logo_maxim)

        findViewById<ImageView>(R.id.logoGopay)
            .setImageResource(R.drawable.logo_gopay)

        findViewById<ImageView>(R.id.logoShopee)
            .setImageResource(R.drawable.logo_shopeepay)

        findViewById<ImageView>(R.id.logoOvo)
            .setImageResource(R.drawable.logo_ovo)

        findViewById<ImageView>(R.id.logoLinkaja)
            .setImageResource(R.drawable.logo_linkaja)

        // Tombol pencarian
        btnCariEwallet.setOnClickListener {
            if (edtCariEwallet.visibility == View.GONE) {
                edtCariEwallet.visibility = View.VISIBLE
                edtCariEwallet.requestFocus()
            } else {
                edtCariEwallet.text.clear()
                edtCariEwallet.visibility = View.GONE
                tampilkanSemuaEwallet()
            }
        }

        // Fungsi pencarian
        edtCariEwallet.addTextChangedListener(object : TextWatcher {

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
                cariEwallet(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Klik setiap E-Wallet untuk membuka halaman produk
        daftarBaris.forEachIndexed { index, baris ->

            baris.setOnClickListener {
                val intent = Intent(
                    this,
                    ProdukEwalletActivity::class.java
                )

                intent.putExtra(
                    "nama_ewallet",
                    namaEwallet[index]
                )

                startActivity(intent)
            }
        }
    }

    // Fungsi pencarian E-Wallet
    private fun cariEwallet(kataKunci: String) {

        val daftarNama = listOf(
            "dana",
            "maxim",
            "gopay",
            "shopeepay",
            "ovo",
            "linkaja"
        )

        daftarBaris.forEachIndexed { index, baris ->

            val cocok = daftarNama[index].contains(
                kataKunci.trim().lowercase()
            )

            baris.visibility = if (cocok) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    // Menampilkan semua E-Wallet
    private fun tampilkanSemuaEwallet() {
        daftarBaris.forEach {
            it.visibility = View.VISIBLE
        }
    }
}
