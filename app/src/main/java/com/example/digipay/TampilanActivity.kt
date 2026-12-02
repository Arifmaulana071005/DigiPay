
package com.example.digipay

import android.os.Bundle
import android.view.View
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class TampilanActivity : AppCompatActivity() {

    private lateinit var radioGroupTema: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tampilan)

        radioGroupTema = findViewById(R.id.radioGroupTema)

        val preferences = getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        )

        // Ambil tema yang tersimpan
        val tema = preferences.getString("tema", "terang")

        // Tampilkan pilihan tema aktif
        when (tema) {
            "terang" -> radioGroupTema.check(R.id.radioTemaTerang)
            "gelap" -> radioGroupTema.check(R.id.radioTemaGelap)
            "perangkat" -> radioGroupTema.check(R.id.radioTemaPerangkat)
        }

        // Tombol kembali
        findViewById<View>(R.id.btnKembaliTampilan).setOnClickListener {
            finish()
        }

        // Ganti tema
        radioGroupTema.setOnCheckedChangeListener { _, checkedId ->

            val temaBaru = when (checkedId) {
                R.id.radioTemaTerang -> "terang"
                R.id.radioTemaGelap -> "gelap"
                R.id.radioTemaPerangkat -> "perangkat"
                else -> return@setOnCheckedChangeListener
            }

            // Simpan pilihan tema
            preferences.edit()
                .putString("tema", temaBaru)
                .apply()

            // Terapkan tema
            when (temaBaru) {
                "terang" -> AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )

                "gelap" -> AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )

                "perangkat" -> AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                )
            }
        }
    }
}
