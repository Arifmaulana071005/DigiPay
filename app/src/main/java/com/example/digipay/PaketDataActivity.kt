
package com.example.digipay

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class PaketDataActivity : AppCompatActivity() {

    private lateinit var edtCariOperator: EditText
    private lateinit var daftarBaris: List<LinearLayout>
    private lateinit var btnCariOperator: ImageButton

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
        setContentView(R.layout.activity_paket_data)

        edtCariOperator = findViewById(R.id.edtCariOperator)
        btnCariOperator = findViewById(R.id.btnCariOperator)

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
        findViewById<View>(R.id.btnKembaliPaketData)
            .setOnClickListener {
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
            }
        }

        // PENCARIAN OPERATOR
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

        // KLIK SEMUA OPERATOR
        for (i in daftarBaris.indices) {
            daftarBaris[i].setOnClickListener {

                val intent = android.content.Intent(
                    this,
                    AxisPaketActivity::class.java
                )

                intent.putExtra(
                    "nama_operator",
                    namaOperator[i]
                )

                startActivity(intent)
            }
        }

        // PASANG LOGO OPERATOR
        pasangLogoOperator()
    }

    private fun cariOperator(kataKunci: String) {

        for (i in daftarBaris.indices) {

            val cocok = namaOperator[i].contains(
                kataKunci.trim(),
                ignoreCase = true
            )

            daftarBaris[i].visibility =
                if (cocok) View.VISIBLE else View.GONE
        }
    }

    private fun pasangLogoOperator() {

        val daftarLogo = listOf(
            R.id.logoAxis to "logo_axis",
            R.id.logoByu to "logo_byu",
            R.id.logoIndosat to "logo_indosat",
            R.id.logoSmartfren to "logo_smartfren",
            R.id.logoTelkomsel to "logo_telkomsel",
            R.id.logoTri to "logo_tri",
            R.id.logoXl to "logo_xl"
        )

        for ((idView, namaFile) in daftarLogo) {

            val idGambar = resources.getIdentifier(
                namaFile,
                "drawable",
                packageName
            )

            if (idGambar != 0) {
                findViewById<ImageView>(idView)
                    .setImageResource(idGambar)
            }
        }
    }
}
