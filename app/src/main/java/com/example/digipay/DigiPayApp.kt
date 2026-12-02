
package com.example.digipay

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class DigiPayApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val preferences = getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        )

        val tema = preferences.getString("tema", "terang")

        when (tema) {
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
