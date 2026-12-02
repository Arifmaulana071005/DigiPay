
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

class ProdukTelponSmsActivity : AppCompatActivity() {

    private lateinit var llDaftarProduk: LinearLayout
    private lateinit var btnLanjutkan: Button
    private lateinit var tvJudul: TextView

    private var namaOperator = "Axis"
    private var produkTerpilih = -1
    private var hargaTerpilih = 0
    private var keteranganTerpilih = ""

    private val daftarHarga = listOf(
        10000, 20000, 30000, 40000, 50000,
        60000, 70000, 80000, 90000, 100000
    )

    private val daftarHari = listOf(
        3, 7, 12, 18, 25, 33, 42, 52, 63, 75
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk_telpon_sms)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"

        llDaftarProduk = findViewById(R.id.llDaftarProdukTelponSms)
        btnLanjutkan = findViewById(R.id.btnLanjutkanProdukTelponSms)
        tvJudul = findViewById(R.id.tvJudulProdukTelponSms)

        tvJudul.text = "Telepon & SMS $namaOperator"

        findViewById<TextView>(R.id.btnKembaliProdukTelponSms)
            .setOnClickListener {
                finish()
            }

        tampilkanDaftarProduk()

        btnLanjutkan.isEnabled = false

        btnLanjutkan.setOnClickListener {
            if (produkTerpilih != -1) {
                val intent = Intent(
                    this,
                    NomorTelponSmsActivity::class.java
                )

                intent.putExtra("nama_operator", namaOperator)
                intent.putExtra("keterangan_produk", keteranganTerpilih)
                intent.putExtra("harga_produk", hargaTerpilih)

                startActivity(intent)
            }
        }
    }

    private fun tampilkanDaftarProduk() {

        llDaftarProduk.removeAllViews()

        for (i in daftarHarga.indices) {

            val harga = daftarHarga[i]
            val hari = daftarHari[i]

            val keterangan =
                "$namaOperator Telepon & SMS Sepuasnya / $hari Hari"

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(5), dp(10), dp(5))
                background = buatBackground(
                    if (i % 2 == 0) Color.WHITE
                    else Color.rgb(234, 243, 252),
                    Color.rgb(180, 195, 205),
                    1
                )
                isClickable = true
                isFocusable = true
            }

            val label = TextView(this).apply {
                text = "$namaOperator Telepon & SMS"
                textSize = 10f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(9), dp(3), dp(9), dp(3))
                background = buatBackground(
                    Color.rgb(0, 137, 123),
                    Color.TRANSPARENT,
                    0
                )
            }

            val isi = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val bagianKiri = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val hargaText = TextView(this).apply {
                text = "Rp${formatHarga(harga)}"
                textSize = 17f
                setTextColor(Color.rgb(35, 45, 55))
                setTypeface(null, Typeface.BOLD)
            }

            val keteranganText = TextView(this).apply {
                text = keterangan
                textSize = 12f
                setTextColor(Color.rgb(65, 75, 85))
            }

            bagianKiri.addView(hargaText)
            bagianKiri.addView(keteranganText)

            val bagianKanan = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.END
            }

            val status = TextView(this).apply {
                text = "Open"
                textSize = 11f
                setTextColor(Color.rgb(46, 125, 50))
            }

            val poin = TextView(this).apply {
                text = "1 poin"
                textSize = 11f
                setTextColor(Color.rgb(65, 75, 85))
            }

            bagianKanan.addView(status)
            bagianKanan.addView(poin)

            isi.addView(bagianKiri)
            isi.addView(bagianKanan)

            kartu.addView(label)
            kartu.addView(isi)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(78)
            )

            params.bottomMargin = dp(7)

            llDaftarProduk.addView(kartu, params)

            kartu.setOnClickListener {
                produkTerpilih = i
                hargaTerpilih = harga
                keteranganTerpilih = keterangan

                perbaruiPilihanProduk()
            }
        }
    }

    private fun perbaruiPilihanProduk() {

        for (i in 0 until llDaftarProduk.childCount) {

            val kartu = llDaftarProduk.getChildAt(i)

            kartu.background = if (i == produkTerpilih) {
                buatBackground(
                    Color.rgb(227, 242, 253),
                    Color.rgb(21, 101, 192),
                    2
                )
            } else {
                buatBackground(
                    if (i % 2 == 0) Color.WHITE
                    else Color.rgb(234, 243, 252),
                    Color.rgb(180, 195, 205),
                    1
                )
            }
        }

        btnLanjutkan.isEnabled = true
        btnLanjutkan.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                Color.rgb(46, 170, 70)
            )
    }

    private fun buatBackground(
        warna: Int,
        warnaGaris: Int,
        ketebalan: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = dp(7).toFloat()

            if (ketebalan > 0) {
                setStroke(dp(ketebalan), warnaGaris)
            }
        }
    }

    private fun formatHarga(harga: Int): String {
        return "%,d".format(harga).replace(",", ".")
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
