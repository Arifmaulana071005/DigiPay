
package com.example.digipay

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent

class GameActivity : AppCompatActivity() {

    private lateinit var edtCariGame: EditText
    private lateinit var rowTopupGame: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val btnKembali = findViewById<TextView>(R.id.btnKembaliGame)
        val btnCari = findViewById<ImageButton>(R.id.btnCariGame)

        edtCariGame = findViewById(R.id.edtCariGame)
        rowTopupGame = findViewById(R.id.rowTopupGame)

        // Tombol kembali
        btnKembali.setOnClickListener {
            finish()
        }

        // Tombol pencarian
        btnCari.setOnClickListener {
            if (edtCariGame.visibility == View.GONE) {
                edtCariGame.visibility = View.VISIBLE
                edtCariGame.requestFocus()
            } else {
                edtCariGame.text.clear()
                edtCariGame.visibility = View.GONE
            }
        }

        // Fungsi pencarian TOPUP
        edtCariGame.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                val kataKunci = s.toString().trim().lowercase()

                rowTopupGame.visibility =
                    if ("topup".contains(kataKunci) ||
                        "top up".contains(kataKunci) ||
                        "otomatis masuk ke akun game".contains(kataKunci)
                    ) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Membuka pilihan game
        rowTopupGame.setOnClickListener {
            val intent = Intent(this, TopupGameActivity::class.java)
            startActivity(intent)
        }
    }
}
