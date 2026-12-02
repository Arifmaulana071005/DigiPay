
package com.example.digipay

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MenuAgenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_agen)

        findViewById<TextView>(R.id.btnKembaliAgen).setOnClickListener {
            finish()
        }
    }
}
