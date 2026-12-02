
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class TukarKoinActivity : AppCompatActivity() {

    private lateinit var tvPoinTersedia: TextView
    private lateinit var rgPilihanTukar: RadioGroup
    private lateinit var btnLanjutTukar: Button

    private var poinDipilih = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tukar_koin)

        tvPoinTersedia = findViewById(R.id.tvPoinTersedia)
        rgPilihanTukar = findViewById(R.id.rgPilihanTukar)
        btnLanjutTukar = findViewById(R.id.btnLanjutTukar)

        tampilkanPoin()

        // Tombol kembali
        findViewById<View>(R.id.btnKembaliTukar).setOnClickListener {
            finish()
        }

        // Pilihan jumlah poin
        rgPilihanTukar.setOnCheckedChangeListener { group, checkedId ->

            if (checkedId == -1) {
                return@setOnCheckedChangeListener
            }

            val radioDipilih =
                group.findViewById<RadioButton>(checkedId)

            poinDipilih = radioDipilih.tag.toString().toInt()

            val poinTersedia = StokManager.ambilPoin(this)

            if (poinDipilih > poinTersedia) {
                Toast.makeText(
                    this,
                    "Poin Anda tidak mencukupi",
                    Toast.LENGTH_SHORT
                ).show()

                group.clearCheck()
                poinDipilih = 0
                btnLanjutTukar.isEnabled = false
                btnLanjutTukar.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#9E9E9E")
                    )

                return@setOnCheckedChangeListener
            }

            // Aktifkan tombol jika poin mencukupi
            btnLanjutTukar.isEnabled = true
            btnLanjutTukar.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2EAD62")
                )
        }

        // Tombol lanjut ke konfirmasi
        btnLanjutTukar.setOnClickListener {

            if (poinDipilih <= 0) {
                return@setOnClickListener
            }

            val intent = Intent(
                this,
                KonfirmasiTukarKoinActivity::class.java
            )

            intent.putExtra("poin_ditukar", poinDipilih)

            startActivity(intent)
        }
    }

    private fun tampilkanPoin() {
        val jumlahPoin = StokManager.ambilPoin(this)

        val formatAngka = NumberFormat.getNumberInstance(
            Locale("in", "ID")
        )

        tvPoinTersedia.text = "🪙 ${formatAngka.format(jumlahPoin)}"
    }

    override fun onResume() {
        super.onResume()
        tampilkanPoin()
    }
}
