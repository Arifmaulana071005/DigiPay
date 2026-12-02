package com.example.digipay

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class PrivacyPolicyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_privacy_policy)

        // Tombol kembali
        val btnBack = findViewById<ImageView>(
            R.id.btnBackPrivacy
        )

        btnBack.setOnClickListener {
            finish()
        }
    }
}
