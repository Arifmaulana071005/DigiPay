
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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AxisPaketActivity : AppCompatActivity() {

    private lateinit var llDaftarPaket: LinearLayout
    private lateinit var btnLanjutkan: Button
    private lateinit var tvJudul: TextView

    private var paketTerpilih: Int = -1
    private var hargaTerpilih: Int = 0
    private var keteranganTerpilih: String = ""

    private var namaOperator = "Axis"

    private val daftarPaketOperator = mapOf(

        "Axis" to listOf(
            "Data 4GB 3 Hari",
            "Data 7GB 7 Hari",
            "Data 10GB 12 Hari",
            "Data 15GB 14 Hari",
            "Data 25GB 18 Hari",
            "Data 30GB 25 Hari",
            "Data 35GB 28 Hari",
            "Data 40GB 30 Hari",
            "Data 50GB 30 Hari",
            "Data 65GB 30 Hari"
        ),

        "By.U" to listOf(
            "Data 3GB 7 Hari",
            "Data 5GB 7 Hari",
            "Data 8GB 10 Hari",
            "Data 12GB 14 Hari",
            "Data 15GB 20 Hari",
            "Data 20GB 25 Hari",
            "Data 25GB 30 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 50GB 30 Hari"
        ),

        "Indosat" to listOf(
            "Data 3GB 3 Hari",
            "Data 5GB 5 Hari",
            "Data 7GB 7 Hari",
            "Data 10GB 10 Hari",
            "Data 15GB 15 Hari",
            "Data 20GB 20 Hari",
            "Data 25GB 25 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 50GB 30 Hari"
        ),

        "Smartfren" to listOf(
            "Data 2GB 3 Hari",
            "Data 4GB 7 Hari",
            "Data 6GB 10 Hari",
            "Data 10GB 15 Hari",
            "Data 15GB 20 Hari",
            "Data 20GB 25 Hari",
            "Data 25GB 30 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 50GB 30 Hari"
        ),

        "Telkomsel" to listOf(
            "Data 2GB 3 Hari",
            "Data 3GB 7 Hari",
            "Data 5GB 7 Hari",
            "Data 8GB 10 Hari",
            "Data 12GB 14 Hari",
            "Data 18GB 20 Hari",
            "Data 25GB 25 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 50GB 30 Hari"
        ),

        "Tri" to listOf(
            "Data 3GB 3 Hari",
            "Data 5GB 7 Hari",
            "Data 8GB 10 Hari",
            "Data 12GB 14 Hari",
            "Data 15GB 20 Hari",
            "Data 20GB 25 Hari",
            "Data 25GB 30 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 60GB 30 Hari"
        ),

        "XL" to listOf(
            "Data 2GB 3 Hari",
            "Data 4GB 7 Hari",
            "Data 6GB 10 Hari",
            "Data 10GB 14 Hari",
            "Data 15GB 20 Hari",
            "Data 20GB 25 Hari",
            "Data 25GB 30 Hari",
            "Data 30GB 30 Hari",
            "Data 40GB 30 Hari",
            "Data 60GB 30 Hari"
        )
    )

    private val daftarHarga = listOf(
        10000, 20000, 30000, 40000, 50000,
        60000, 70000, 80000, 90000, 100000
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_axis_paket)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"

        llDaftarPaket = findViewById(R.id.llDaftarPaketAxis)
        btnLanjutkan = findViewById(R.id.btnLanjutkanAxis)
        tvJudul = findViewById(R.id.tvJudulAxisPaket)

        tvJudul.text = "Paket Data $namaOperator"

        findViewById<View>(R.id.btnKembaliAxisPaket)
            .setOnClickListener {
                finish()
            }

        tampilkanDaftarPaket()

        btnLanjutkan.isEnabled = false

        btnLanjutkan.setOnClickListener {
            if (paketTerpilih != -1) {

                val intent = android.content.Intent(
                    this,
                    NomorPaketDataActivity::class.java
                )

                intent.putExtra("nama_operator", namaOperator)
                intent.putExtra("keterangan_paket", keteranganTerpilih)
                intent.putExtra("harga_paket", hargaTerpilih)

                startActivity(intent)
            }
        }
    }

    private fun tampilkanDaftarPaket() {

        llDaftarPaket.removeAllViews()

        val daftarPaket = daftarPaketOperator[namaOperator]
            ?: daftarPaketOperator["Axis"]!!

        for (i in daftarPaket.indices) {

            val harga = daftarHarga[i]
            val keterangan = daftarPaket[i]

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
                text = "$namaOperator Paket Data"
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

            llDaftarPaket.addView(kartu, params)

            kartu.setOnClickListener {
                paketTerpilih = i
                hargaTerpilih = harga
                keteranganTerpilih = keterangan

                perbaruiPilihanPaket()
            }
        }
    }

    private fun perbaruiPilihanPaket() {

        for (i in 0 until llDaftarPaket.childCount) {

            val kartu = llDaftarPaket.getChildAt(i)

            if (i == paketTerpilih) {
                kartu.background = buatBackground(
                    Color.rgb(227, 242, 253),
                    Color.rgb(21, 101, 192),
                    2
                )
            } else {
                kartu.background = buatBackground(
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
