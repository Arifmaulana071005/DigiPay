
package com.example.digipay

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
import android.content.Intent

class PulsaActivity : AppCompatActivity() {

    private lateinit var edtCariOperator: EditText
    private lateinit var btnCariOperator: ImageButton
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
        setContentView(R.layout.activity_pulsa)

        val btnKembali = findViewById<TextView>(R.id.btnKembaliPulsa)

        btnCariOperator = findViewById(R.id.btnCariOperator)
        edtCariOperator = findViewById(R.id.edtCariOperator)

        // MEMASANG LOGO OPERATOR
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

        // DAFTAR BARIS OPERATOR
        daftarBaris = listOf(
            findViewById(R.id.rowAxis),
            findViewById(R.id.rowByu),
            findViewById(R.id.rowIndosat),
            findViewById(R.id.rowSmartfren),
            findViewById(R.id.rowTelkomsel),
            findViewById(R.id.rowTri),
            findViewById(R.id.rowXl)
        )

        // TOMBOL KEMBALI
        btnKembali.setOnClickListener {
            finish()
        }

        // TOMBOL PENCARIAN
        btnCariOperator.setOnClickListener {
            if (edtCariOperator.visibility == View.GONE) {
                edtCariOperator.visibility = View.VISIBLE
                edtCariOperator.requestFocus()
            } else {
                edtCariOperator.text.clear()
                edtCariOperator.visibility = View.GONE
                tampilkanSemuaOperator()
            }
        }

        // FUNGSI PENCARIAN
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

        // KLIK SETIAP OPERATOR
        daftarBaris.forEachIndexed { index, baris ->

            baris.setOnClickListener {
                val operator = namaOperator[index]

                val intent = Intent(this, AxisPulsaActivity::class.java)
                intent.putExtra("nama_operator", operator)
                startActivity(intent)
            }
        }
    }

    // MENYARING OPERATOR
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

    // MENAMPILKAN SEMUA OPERATOR
    private fun tampilkanSemuaOperator() {

        daftarBaris.forEach { baris ->
            baris.visibility = View.VISIBLE
        }
    }
}
