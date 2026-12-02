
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

class TopupGameActivity : AppCompatActivity() {

    private lateinit var edtCari: EditText

    private val daftarGame = listOf(
        Triple(R.id.rowFreeFire, R.id.logoFreeFire, "Free Fire"),
        Triple(R.id.rowMobileLegend, R.id.logoMobileLegend, "Mobile Legends"),
        Triple(R.id.rowPubg, R.id.logoPubg, "PUBG Mobile"),
        Triple(R.id.rowHonorKings, R.id.logoHonorKings, "Honor of Kings")
    )

    private val daftarLogo = listOf(
        R.drawable.logo_freefire,
        R.drawable.logo_mobile_legend,
        R.drawable.logo_pubg,
        R.drawable.logo_honor_kings
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topup_game)

        val btnKembali =
            findViewById<TextView>(R.id.btnKembaliTopupGame)

        val btnCari =
            findViewById<ImageButton>(R.id.btnCariTopupGame)

        edtCari = findViewById(R.id.edtCariTopupGame)

        // Tombol kembali
        btnKembali.setOnClickListener {
            finish()
        }

        // Memasang logo dan fungsi pilihan game
        for (i in daftarGame.indices) {

            val row = findViewById<LinearLayout>(
                daftarGame[i].first
            )

            val logo = findViewById<ImageView>(
                daftarGame[i].second
            )

            logo.setImageResource(daftarLogo[i])

            row.setOnClickListener {

                val intent = Intent(
                    this,
                    ProdukTopupGameActivity::class.java
                )

                intent.putExtra(
                    "nama_game",
                    daftarGame[i].third
                )

                startActivity(intent)
            }
        }

        // Tombol pencarian
        btnCari.setOnClickListener {
            if (edtCari.visibility == View.GONE) {
                edtCari.visibility = View.VISIBLE
                edtCari.requestFocus()
            } else {
                edtCari.text.clear()
                edtCari.visibility = View.GONE
            }
        }

        // Filter nama game
        edtCari.addTextChangedListener(object : TextWatcher {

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
                val kataKunci = s.toString().trim()

                for (i in daftarGame.indices) {

                    val row = findViewById<View>(
                        daftarGame[i].first
                    )

                    row.visibility =
                        if (daftarGame[i].third.contains(
                                kataKunci,
                                ignoreCase = true
                            )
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
