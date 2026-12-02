
package com.example.digipay

import android.content.Intent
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

class ProdukTopupGameActivity : AppCompatActivity() {

    private lateinit var daftarProduk: LinearLayout
    private lateinit var btnLanjutkan: Button

    private var namaGame = ""
    private var hargaDipilih = 0L
    private var keteranganDipilih = ""

    private val daftarHarga = (10000L..500000L step 10000L).toList()

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk_topup_game)

        namaGame = intent.getStringExtra("nama_game") ?: "Game"

        daftarProduk = findViewById(R.id.llDaftarProdukGame)
        btnLanjutkan = findViewById(R.id.btnLanjutkanProdukGame)

        findViewById<TextView>(R.id.tvJudulProdukGame).text =
            "Top Up $namaGame"

        findViewById<View>(R.id.btnKembaliProdukGame).setOnClickListener {
            finish()
        }

        btnLanjutkan.isEnabled = false

        tampilkanDaftarProduk()

        btnLanjutkan.setOnClickListener {
            if (hargaDipilih > 0L) {
                val intent = Intent(
                    this,
                    NomorGameActivity::class.java
                )

                intent.putExtra("nama_game", namaGame)
                intent.putExtra("harga_produk", hargaDipilih)
                intent.putExtra("keterangan_produk", keteranganDipilih)

                startActivity(intent)
            }
        }
    }

    private fun tampilkanDaftarProduk() {

        daftarProduk.removeAllViews()

        for (harga in daftarHarga) {

            val jumlahDiamond = (harga / 10000L) * 75L

            val keterangan = "$jumlahDiamond Diamond"

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(8), dp(12), dp(8))
                background = buatBackground(
                    if (harga == hargaDipilih) "#D6E9FF" else "#FFFFFF",
                    10
                )
                isClickable = true
                isFocusable = true
            }

            // Label produk
            val label = TextView(this).apply {
                text = namaGame
                textSize = 12f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setPadding(dp(10), dp(5), 0, dp(5))
                background = buatBackground("#168B50", 5)
            }

            kartu.addView(
                label,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(28)
                )
            )

            // Informasi harga dan produk
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(7), 0, dp(3))
            }

            val informasi = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val teksHarga = TextView(this).apply {
                text = formatRupiah.format(harga)
                textSize = 17f
                setTextColor(Color.BLACK)
                setTypeface(null, Typeface.BOLD)
            }

            val teksKeterangan = TextView(this).apply {
                text = keterangan
                textSize = 12f
                setTextColor(Color.DKGRAY)
                setPadding(0, dp(3), 0, 0)
            }

            informasi.addView(teksHarga)
            informasi.addView(teksKeterangan)

            val status = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), 0, dp(4), 0)
            }

            val teksOpen = TextView(this).apply {
                text = "Open"
                textSize = 12f
                setTextColor(Color.rgb(22, 139, 80))
                setTypeface(null, Typeface.BOLD)
            }

            val teksPoin = TextView(this).apply {
                text = "1 poin"
                textSize = 11f
                setTextColor(Color.GRAY)
                setPadding(0, dp(3), 0, 0)
            }

            status.addView(teksOpen)
            status.addView(teksPoin)

            baris.addView(informasi)
            baris.addView(status)

            kartu.addView(baris)

            kartu.setOnClickListener {
                hargaDipilih = harga
                keteranganDipilih = keterangan

                tampilkanDaftarProduk()

                btnLanjutkan.isEnabled = true
                btnLanjutkan.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        Color.rgb(22, 139, 80)
                    )
                )
            }

            val parameter = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parameter.bottomMargin = dp(7)

            daftarProduk.addView(kartu, parameter)
        }

        if (hargaDipilih == 0L) {
            btnLanjutkan.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    Color.LTGRAY
                )
            )
        }
    }

    private fun buatBackground(
        warna: String,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(warna))
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
