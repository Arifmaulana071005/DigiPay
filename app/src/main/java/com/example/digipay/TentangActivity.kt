
package com.example.digipay

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class TentangActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tentang)

        findViewById<View>(R.id.btnKembaliTentang).setOnClickListener {
            finish()
        }
    }
}
