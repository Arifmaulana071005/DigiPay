
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class NomorGameActivity : AppCompatActivity() {

    private var namaGame = ""
    private var namaProduk = ""
    private var hargaProduk = 0L

    private lateinit var edtIdGame: EditText

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nomor_game)

        namaGame = intent.getStringExtra("nama_game") ?: "Game"
        namaProduk = intent.getStringExtra("keterangan_produk") ?: "Top Up Game"
        hargaProduk = intent.getLongExtra("harga_produk", 0L)

        val tvGame = findViewById<TextView>(R.id.tvGameNomorGame)
        val tvProduk = findViewById<TextView>(R.id.tvProdukNomorGame)
        val tvHarga = findViewById<TextView>(R.id.tvHargaNomorGame)

        edtIdGame = findViewById(R.id.edtIdGame)

        val btnKembali = findViewById<TextView>(
            R.id.btnKembaliNomorGame
        )

        val btnLanjut = findViewById<Button>(
            R.id.btnLanjutNomorGame
        )

        tvGame.text = "Game: $namaGame"
        tvProduk.text = "Produk: $namaProduk"
        tvHarga.text = formatRupiah.format(hargaProduk)

        btnKembali.setOnClickListener {
            finish()
        }

        btnLanjut.setOnClickListener {
            val idGame = edtIdGame.text.toString().trim()

            if (idGame.isEmpty()) {
                edtIdGame.error = "ID Game wajib diisi"
                edtIdGame.requestFocus()
                return@setOnClickListener
            }

            if (!idGame.matches(Regex("^[0-9]{5,20}$"))) {
                edtIdGame.error = "Masukkan ID Game yang valid"
                edtIdGame.requestFocus()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Konfirmasi ID Game")
                .setMessage(
                    "Game: $namaGame\n" +
                            "ID Game: $idGame\n" +
                            "Produk: $namaProduk\n" +
                            "Harga: ${formatRupiah.format(hargaProduk)}\n\n" +
                            "Apakah data sudah benar?"
                )
                .setPositiveButton("Lanjutkan") { _, _ ->

                    val intent = Intent(
                        this,
                        KonfirmasiGameActivity::class.java
                    )

                    intent.putExtra("nama_game", namaGame)
                    intent.putExtra("nama_produk", namaProduk)
                    intent.putExtra("harga_produk", hargaProduk)
                    intent.putExtra("id_game", idGame)

                    startActivity(intent)
                }
                .setNegativeButton("Periksa Kembali", null)
                .show()
        }
    }
}
