
package com.example.digipay

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class ProdukEwalletActivity : AppCompatActivity() {

    private lateinit var llDaftarProduk: LinearLayout
    private lateinit var btnLanjutkan: Button
    private lateinit var tvJudul: TextView

    private var namaEwallet = ""
    private var hargaDipilih = 0
    private var produkDipilih = ""

    private val daftarHarga = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk_ewallet)

        llDaftarProduk = findViewById(R.id.llDaftarProdukEwallet)
        btnLanjutkan = findViewById(R.id.btnLanjutkanProdukEwallet)
        tvJudul = findViewById(R.id.tvJudulProdukEwallet)

        namaEwallet = intent.getStringExtra("nama_ewallet") ?: "DANA"

        tvJudul.text = "Topup $namaEwallet"

        findViewById<TextView>(R.id.btnKembaliProdukEwallet)
            .setOnClickListener {
                finish()
            }

        // Nominal Rp10.000 sampai Rp100.000.
        for (harga in 10_000..100_000 step 10_000) {
            daftarHarga.add(harga)
        }

        // Nominal Rp150.000 sampai Rp1.000.000.
        for (harga in 150_000..1_000_000 step 50_000) {
            daftarHarga.add(harga)
        }

        tampilkanProduk()

        // Tombol awal berwarna abu-abu.
        btnLanjutkan.isEnabled = false
        btnLanjutkan.alpha = 1f
        btnLanjutkan.backgroundTintList =
            ColorStateList.valueOf(Color.GRAY)

        btnLanjutkan.setOnClickListener {
            if (hargaDipilih > 0) {

                val intent = Intent(
                    this,
                    NomorEwalletActivity::class.java
                )

                intent.putExtra("nama_ewallet", namaEwallet)
                intent.putExtra("nama_produk", produkDipilih)
                intent.putExtra("harga_produk", hargaDipilih)

                startActivity(intent)
            }
        }
    }

    private fun tampilkanProduk() {

        llDaftarProduk.removeAllViews()

        daftarHarga.forEach { harga ->

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)

                background = buatBackground(
                    Color.WHITE,
                    10,
                    "#D5DDE5"
                )

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                }

                isClickable = true
                isFocusable = true
            }

            // Baris atas hanya berisi label nama E-Wallet.
            val barisAtas = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val label = TextView(this).apply {
                text = namaEwallet
                textSize = 11f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER_VERTICAL
                setPadding(10, 5, 10, 5)

                background = buatBackground(
                    Color.rgb(46, 173, 98),
                    5
                )
            }

            barisAtas.addView(
                label,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(27)
                )
            )

            // Baris bawah berisi harga dan status.
            val barisBawah = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            // Kolom kiri: harga dan keterangan.
            val kolomKiri = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            val hargaText = TextView(this).apply {
                text = "Rp${formatHarga(harga)}"
                textSize = 21f
                setTextColor(Color.rgb(21, 101, 192))
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 10, 0, 4)
            }

            val keterangan = TextView(this).apply {
                text = "Topup $namaEwallet"
                textSize = 13f
                setTextColor(Color.DKGRAY)
            }

            kolomKiri.addView(hargaText)
            kolomKiri.addView(keterangan)

            // Kolom kanan: Open dan 1 poin.
            val kolomKanan = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }

            val status = TextView(this).apply {
                text = "Open"
                textSize = 12f
                setTextColor(Color.rgb(46, 173, 98))
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
            }

            val poin = TextView(this).apply {
                text = "1 poin"
                textSize = 11f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
            }

            // Setiap komponen hanya dimasukkan ke satu parent.
            kolomKanan.addView(
                status,
                LinearLayout.LayoutParams(
                    dp(65),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            kolomKanan.addView(
                poin,
                LinearLayout.LayoutParams(
                    dp(65),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            barisBawah.addView(
                kolomKiri,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            barisBawah.addView(
                kolomKanan,
                LinearLayout.LayoutParams(
                    dp(65),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            kartu.addView(barisAtas)
            kartu.addView(barisBawah)

            // Klik kartu untuk memilih produk.
            kartu.setOnClickListener {

                hargaDipilih = harga
                produkDipilih = "Topup $namaEwallet"

                // Kembalikan semua kartu ke warna putih.
                for (i in 0 until llDaftarProduk.childCount) {
                    val item = llDaftarProduk.getChildAt(i)

                    item.background = buatBackground(
                        Color.WHITE,
                        10,
                        "#D5DDE5"
                    )
                }

                // Tandai kartu yang dipilih.
                kartu.background = buatBackground(
                    Color.rgb(227, 242, 253),
                    10,
                    "#1565C0"
                )

                // Tombol berubah menjadi hijau.
                btnLanjutkan.isEnabled = true
                btnLanjutkan.alpha = 1f
                btnLanjutkan.backgroundTintList =
                    ColorStateList.valueOf(
                        Color.rgb(46, 173, 98)
                    )
            }

            llDaftarProduk.addView(kartu)
        }
    }

    private fun buatBackground(
        warna: Int,
        radius: Int,
        warnaGaris: String? = null
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = dp(radius).toFloat()

            if (warnaGaris != null) {
                setStroke(
                    dp(1),
                    Color.parseColor(warnaGaris)
                )
            }
        }
    }

    private fun formatHarga(harga: Int): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(harga)
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
