
package com.example.digipay

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class BantuanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bantuan)

        findViewById<View>(R.id.btnKembaliBantuan).setOnClickListener {
            finish()
        }
    }
}
