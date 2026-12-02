
package com.example.digipay

import android.content.Intent
import android.content.res.ColorStateList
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

class AxisPulsaActivity : AppCompatActivity() {

    private lateinit var llDaftarPulsa: LinearLayout
    private lateinit var btnLanjutkan: Button
    private lateinit var tvJudul: TextView

    private var pulsaTerpilih: Int = -1
    private var hargaTerpilih: Int = 0
    private var keteranganTerpilih: String = ""

    private var namaOperator = "Axis"

    private val daftarHarga = listOf(
        5000, 10000, 15000, 20000, 25000,
        30000, 35000, 40000, 45000, 50000,
        55000, 60000, 65000, 70000, 75000,
        80000, 85000, 90000, 95000, 100000
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_axis_pulsa)

        namaOperator = intent.getStringExtra("nama_operator") ?: "Axis"

        llDaftarPulsa = findViewById(R.id.llDaftarPulsaAxis)
        btnLanjutkan = findViewById(R.id.btnLanjutkanAxisPulsa)
        tvJudul = findViewById(R.id.tvJudulAxisPulsa)

        tvJudul.text = "Pulsa $namaOperator"

        findViewById<View>(R.id.btnKembaliAxisPulsa)
            .setOnClickListener {
                finish()
            }

        tampilkanDaftarPulsa()

        btnLanjutkan.isEnabled = false

        btnLanjutkan.setOnClickListener {
            if (pulsaTerpilih != -1) {
                val intent = Intent(this, NomorPulsaActivity::class.java)

                intent.putExtra("nama_operator", namaOperator)
                intent.putExtra("keterangan_pulsa", keteranganTerpilih)
                intent.putExtra("harga_pulsa", hargaTerpilih)

                startActivity(intent)
            }
        }
    }

    private fun tampilkanDaftarPulsa() {

        llDaftarPulsa.removeAllViews()

        for (i in daftarHarga.indices) {

            val harga = daftarHarga[i]
            val keterangan = "$namaOperator Pulsa Reguler"

            // KARTU PRODUK
            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(8), dp(5), dp(8), dp(5))

                background = buatBackground(
                    if (i % 2 == 0) Color.WHITE
                    else Color.rgb(234, 243, 252),
                    Color.rgb(180, 195, 205),
                    1
                )

                isClickable = true
                isFocusable = true
            }

            // LABEL HIJAU MEMANJANG
            val label = TextView(this).apply {
                text = keterangan
                textSize = 10f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(9), dp(3), dp(9), dp(3))

                background = buatBackground(
                    Color.rgb(0, 137, 123),
                    Color.TRANSPARENT,
                    0
                )

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            // BAGIAN INFORMASI PRODUK
            val isi = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            // BAGIAN KIRI: HARGA DAN KETERANGAN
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
                text = "Pulsa $namaOperator"
                textSize = 11f
                setTextColor(Color.rgb(65, 75, 85))
            }

            bagianKiri.addView(hargaText)
            bagianKiri.addView(keteranganText)

            // BAGIAN KANAN: STATUS DAN POIN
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

            llDaftarPulsa.addView(kartu, params)

            // MEMILIH PRODUK
            kartu.setOnClickListener {
                pulsaTerpilih = i
                hargaTerpilih = harga
                keteranganTerpilih = keterangan

                perbaruiPilihanPulsa()
            }
        }
    }

    private fun perbaruiPilihanPulsa() {

        for (i in 0 until llDaftarPulsa.childCount) {

            val kartu = llDaftarPulsa.getChildAt(i)

            if (i == pulsaTerpilih) {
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
            ColorStateList.valueOf(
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
