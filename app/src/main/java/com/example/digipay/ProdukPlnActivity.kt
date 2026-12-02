
package com.example.digipay

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class ProdukPlnActivity : AppCompatActivity() {

    private lateinit var llDaftarProduk: LinearLayout
    private lateinit var btnLanjutkan: Button

    private var nominalDipilih = 0L

    private val daftarHarga = buildList {
        add(15000L)
        add(25000L)

        var harga = 50000L
        while (harga <= 1000000L) {
            add(harga)
            harga += 50000L
        }
    }

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk_pln)

        llDaftarProduk = findViewById(R.id.llDaftarProdukPln)
        btnLanjutkan = findViewById(R.id.btnLanjutkanProdukPln)

        findViewById<View>(R.id.btnKembaliProdukPln).setOnClickListener {
            finish()
        }

        tampilkanProduk()

        btnLanjutkan.setOnClickListener {
            if (nominalDipilih > 0L) {
                val intent = android.content.Intent(
                    this,
                    NomorMeteranPlnActivity::class.java
                )

                intent.putExtra("harga_produk", nominalDipilih)
                intent.putExtra(
                    "nama_produk",
                    "Token PLN ${formatRupiah.format(nominalDipilih)}"
                )

                startActivity(intent)
            }
        }
    }

    private fun tampilkanProduk() {
        llDaftarProduk.removeAllViews()

        daftarHarga.forEach { harga ->

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 10, 14, 10)

                background = buatBackground(
                    if (nominalDipilih == harga) "#D5E9FF" else "#FFFFFF",
                    if (nominalDipilih == harga) "#1976D2" else "#DCE5EE"
                )

                isClickable = true
                isFocusable = true
            }

            // Label PLN memanjang horizontal
            val barisAtas = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val label = TextView(this).apply {
                text = "PLN"
                textSize = 12f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setPadding(10, 5, 0, 5)
                background = buatBackground("#2E9D59", "#2E9D59")
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            barisAtas.addView(label)
            kartu.addView(barisAtas)

            // Informasi harga dan status
            val barisBawah = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 9, 0, 0)
            }

            val informasi = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val tvHarga = TextView(this).apply {
                text = formatRupiah.format(harga)
                textSize = 17f
                setTextColor(Color.parseColor("#263238"))
                typeface = Typeface.DEFAULT_BOLD
            }

            val tvProduk = TextView(this).apply {
                text = "Token PLN"
                textSize = 12f
                setTextColor(Color.parseColor("#607D8B"))
            }

            informasi.addView(tvHarga)
            informasi.addView(tvProduk)

            // Open dan 1 poin tanpa kotak
            val statusPoin = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(12, 0, 5, 0)
            }

            val status = TextView(this).apply {
                text = "Open"
                textSize = 12f
                setTextColor(Color.parseColor("#269653"))
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
            }

            val poin = TextView(this).apply {
                text = "1 poin"
                textSize = 11f
                setTextColor(Color.parseColor("#607D8B"))
                gravity = Gravity.CENTER
            }

            statusPoin.addView(status)
            statusPoin.addView(poin)

            barisBawah.addView(informasi)
            barisBawah.addView(statusPoin)

            kartu.addView(barisBawah)

            val parameter = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parameter.bottomMargin = 9

            llDaftarProduk.addView(kartu, parameter)

            kartu.setOnClickListener {
                nominalDipilih = harga
                tampilkanProduk()

                btnLanjutkan.isEnabled = true

                btnLanjutkan.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#269653")
                    )
            }
        }
    }

    private fun buatBackground(
        warna: String,
        warnaGaris: String
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(warna))
            cornerRadius = 12f
            setStroke(1, Color.parseColor(warnaGaris))
        }
    }
}
