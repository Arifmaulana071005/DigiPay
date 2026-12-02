
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class PengaturanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan)

        // Tombol kembali
        findViewById<View>(R.id.btnKembaliPengaturan).setOnClickListener {
            finish()
        }

        // Menu Tampilan
        findViewById<View>(R.id.btnPengaturanTampilan).setOnClickListener {
            startActivity(Intent(this, TampilanActivity::class.java))
        }

        // Menu Bantuan dan Dukungan
        findViewById<View>(R.id.btnPengaturanBantuan).setOnClickListener {
            startActivity(Intent(this, BantuanActivity::class.java))
        }

        // Menu Tentang Aplikasi
        findViewById<View>(R.id.btnPengaturanTentang).setOnClickListener {
            startActivity(Intent(this, TentangActivity::class.java))
        }
    }
}
