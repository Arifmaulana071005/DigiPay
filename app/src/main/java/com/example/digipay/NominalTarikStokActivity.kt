
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class NominalTarikStokActivity : AppCompatActivity() {

    private lateinit var edtNominal: EditText
    private lateinit var btnLanjut: Button
    private lateinit var gridNominal: GridLayout

    private var namaBank = ""
    private var nominalDipilih = 0L

    private val daftarNominal = listOf(
        10000L,
        20000L,
        50000L,
        100000L,
        200000L,
        300000L,
        500000L,
        1000000L
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nominal_tarik_stok)

        edtNominal = findViewById(R.id.edtNominalTarik)
        btnLanjut = findViewById(R.id.btnLanjutNominalTarik)
        gridNominal = findViewById(R.id.gridNominalTarik)

        namaBank = intent.getStringExtra("nama_bank") ?: "BCA"

        findViewById<TextView>(R.id.tvBankNominalTarik).text =
            "Bank $namaBank"

        findViewById<TextView>(R.id.btnKembaliNominalTarik)
            .setOnClickListener {
                finish()
            }

        tampilkanPilihanNominal()

        edtNominal.addTextChangedListener(object : TextWatcher {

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
                nominalDipilih =
                    s.toString().toLongOrNull() ?: 0L

                perbaruiTombol()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnLanjut.setOnClickListener {

            if (nominalDipilih < 10000L ||
                nominalDipilih > 2000000L
            ) {
                edtNominal.error =
                    "Nominal harus Rp10.000 sampai Rp2.000.000"
                return@setOnClickListener
            }

            val intent = Intent(
                this,
                RekeningTarikStokActivity::class.java
            )

            intent.putExtra("nama_bank", namaBank)
            intent.putExtra("nominal_tarik", nominalDipilih)

            startActivity(intent)
        }
    }

    private fun tampilkanPilihanNominal() {

        daftarNominal.forEach { nominal ->

            val tombol = TextView(this).apply {
                text = "Rp${formatHarga(nominal)}"
                textSize = 14f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(21, 101, 192))

                background = buatBackground(
                    Color.WHITE,
                    "#1565C0"
                )

                setPadding(8, 15, 8, 15)
                isClickable = true
                isFocusable = true
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(55)

                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED,
                    1f
                )

                setMargins(dp(4), dp(4), dp(4), dp(4))
            }

            tombol.layoutParams = params

            tombol.setOnClickListener {

                nominalDipilih = nominal

                edtNominal.setText(nominal.toString())
                edtNominal.setSelection(edtNominal.text.length)

                // Tandai nominal yang dipilih.
                for (i in 0 until gridNominal.childCount) {
                    val item =
                        gridNominal.getChildAt(i) as TextView

                    item.setTextColor(Color.rgb(21, 101, 192))

                    item.background = buatBackground(
                        Color.WHITE,
                        "#1565C0"
                    )
                }

                tombol.setTextColor(Color.WHITE)

                tombol.background = buatBackground(
                    Color.rgb(21, 101, 192),
                    "#1565C0"
                )

                perbaruiTombol()
            }

            gridNominal.addView(tombol)
        }
    }

    private fun perbaruiTombol() {

        val valid = nominalDipilih in 10000L..2000000L

        btnLanjut.isEnabled = valid

        btnLanjut.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                if (valid) Color.rgb(46, 173, 98)
                else Color.GRAY
            )
    }

    private fun buatBackground(
        warna: Int,
        garis: String
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = dp(8).toFloat()
            setStroke(dp(1), Color.parseColor(garis))
        }
    }

    private fun formatHarga(harga: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(harga)
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
