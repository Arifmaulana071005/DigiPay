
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

class TelponSmsActivity : AppCompatActivity() {

    private lateinit var edtCariOperator: EditText
    private lateinit var daftarBaris: List<LinearLayout>

    private val namaOperator = listOf(
        "Axis",
        "By.U",
        "Indosat",
        "Smartfren",
        "Telkomsel",
        "Tri",
        "XL"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_telpon_sms)

        edtCariOperator = findViewById(R.id.edtCariOperator)

        val btnCari = findViewById<ImageButton>(R.id.btnCariOperator)

        findViewById<TextView>(R.id.btnKembaliTelpon).setOnClickListener {
            finish()
        }

        // Memasang logo operator
        findViewById<ImageView>(R.id.logoAxis)
            .setImageResource(R.drawable.logo_axis)

        findViewById<ImageView>(R.id.logoByu)
            .setImageResource(R.drawable.logo_byu)

        findViewById<ImageView>(R.id.logoIndosat)
            .setImageResource(R.drawable.logo_indosat)

        findViewById<ImageView>(R.id.logoSmartfren)
            .setImageResource(R.drawable.logo_smartfren)

        findViewById<ImageView>(R.id.logoTelkomsel)
            .setImageResource(R.drawable.logo_telkomsel)

        findViewById<ImageView>(R.id.logoTri)
            .setImageResource(R.drawable.logo_tri)

        findViewById<ImageView>(R.id.logoXl)
            .setImageResource(R.drawable.logo_xl)

        // Daftar baris operator
        daftarBaris = listOf(
            findViewById(R.id.rowAxis),
            findViewById(R.id.rowByu),
            findViewById(R.id.rowIndosat),
            findViewById(R.id.rowSmartfren),
            findViewById(R.id.rowTelkomsel),
            findViewById(R.id.rowTri),
            findViewById(R.id.rowXl)
        )

        // Tombol pencarian
        btnCari.setOnClickListener {
            if (edtCariOperator.visibility == View.GONE) {
                edtCariOperator.visibility = View.VISIBLE
                edtCariOperator.requestFocus()
            } else {
                edtCariOperator.text.clear()
                edtCariOperator.visibility = View.GONE
                tampilkanSemuaOperator()
            }
        }

        // Fitur pencarian operator
        edtCariOperator.addTextChangedListener(object : TextWatcher {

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
                cariOperator(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Klik operator
        daftarBaris.forEachIndexed { index, baris ->

            baris.setOnClickListener {

                val intent = Intent(
                    this,
                    ProdukTelponSmsActivity::class.java
                )

                intent.putExtra(
                    "nama_operator",
                    namaOperator[index]
                )

                startActivity(intent)
            }
        }
    }

    private fun cariOperator(kataKunci: String) {
        daftarBaris.forEachIndexed { index, baris ->

            val cocok = namaOperator[index].contains(
                kataKunci.trim(),
                ignoreCase = true
            )

            baris.visibility =
                if (cocok) View.VISIBLE else View.GONE
        }
    }

    private fun tampilkanSemuaOperator() {
        daftarBaris.forEach { baris ->
            baris.visibility = View.VISIBLE
        }
    }
}
