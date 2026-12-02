
package com.example.digipay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TambahStokActivity : AppCompatActivity() {

    private lateinit var layoutFormTambahStok: LinearLayout
    private lateinit var etNominalTambahStok: EditText
    private lateinit var btnTiketTambahStok: Button
    private lateinit var btnKirimTambahStok: Button
    private lateinit var btnCancelTambahStok: Button
    private lateinit var llRiwayatTambahStok: LinearLayout
    private lateinit var tvJumlahRiwayatStok: TextView
    private lateinit var tvRiwayatKosong: TextView

    // Jumlah data yang ditampilkan pertama kali
    private var jumlahDitampilkan = 10

    private val handler = Handler(Looper.getMainLooper())

    private val pemeriksaTiket = object : Runnable {
        override fun run() {
            StokManager.prosesTiketBerhasil(this@TambahStokActivity)
            tampilkanRiwayat()

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_stok)

        layoutFormTambahStok =
            findViewById(R.id.layoutFormTambahStok)

        etNominalTambahStok =
            findViewById(R.id.etNominalTambahStok)

        btnTiketTambahStok =
            findViewById(R.id.btnTiketTambahStok)

        btnKirimTambahStok =
            findViewById(R.id.btnKirimTambahStok)

        btnCancelTambahStok =
            findViewById(R.id.btnCancelTambahStok)

        llRiwayatTambahStok =
            findViewById(R.id.llRiwayatTambahStok)

        tvJumlahRiwayatStok =
            findViewById(R.id.tvJumlahRiwayatStok)

        tvRiwayatKosong =
            findViewById(R.id.tvRiwayatKosong)

        findViewById<View>(R.id.btnKembaliTambahStok)
            .setOnClickListener {
                finish()
            }

        btnTiketTambahStok.setOnClickListener {
            layoutFormTambahStok.visibility = View.VISIBLE
            etNominalTambahStok.requestFocus()
        }

        btnCancelTambahStok.setOnClickListener {
            etNominalTambahStok.text.clear()
            layoutFormTambahStok.visibility = View.GONE
        }

        btnKirimTambahStok.setOnClickListener {
            prosesTambahStok()
        }

        findViewById<View>(R.id.btnRefreshTambahStok)
            .setOnClickListener {

                StokManager.prosesTiketBerhasil(this)
                tampilkanRiwayat()

                Toast.makeText(
                    this,
                    "Riwayat berhasil diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
            }

        StokManager.prosesTiketBerhasil(this)
        tampilkanRiwayat()
    }

    private fun prosesTambahStok() {

        val nominalInput =
            etNominalTambahStok.text.toString().trim()

        if (nominalInput.isEmpty()) {
            etNominalTambahStok.error =
                "Nominal tidak boleh kosong"
            return
        }

        val nominal = nominalInput.toLongOrNull()

        if (nominal == null) {
            etNominalTambahStok.error =
                "Nominal tidak valid"
            return
        }

        if (nominal < 10000L) {
            etNominalTambahStok.error =
                "Minimal tambah stok Rp10.000"
            return
        }

        tampilkanTiket(nominal)
    }

    private fun tampilkanTiket(
        nominal: Long,
        tiketLama: TiketStok? = null
    ) {

        val formatRupiah =
            NumberFormat.getNumberInstance(Locale("in", "ID"))

        val tampilan = layoutInflater.inflate(
            R.layout.dialog_tiket_tambah_stok,
            null
        )

        tampilan.findViewById<TextView>(
            R.id.tvNominalTiket
        ).text = "Rp ${formatRupiah.format(nominal)}"

        val rekening = listOf(
            R.id.btnSalinBCA to "8269011206",
            R.id.btnSalinMandiri to "1380022928456",
            R.id.btnSalinBNI to "1787129329",
            R.id.btnSalinBRI to "061201000412561",
            R.id.btnSalinBSI to "7241429223"
        )

        val dialog = AlertDialog.Builder(this)
            .setView(tampilan)
            .create()

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        for ((idTombol, nomor) in rekening) {

            tampilan.findViewById<View>(idTombol)
                .setOnClickListener {

                    val clipboard = getSystemService(
                        Context.CLIPBOARD_SERVICE
                    ) as ClipboardManager

                    clipboard.setPrimaryClip(
                        ClipData.newPlainText(
                            "Nomor rekening",
                            nomor
                        )
                    )

                    Toast.makeText(
                        this,
                        "Nomor rekening berhasil disalin",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

        tampilan.findViewById<Button>(
            R.id.btnOkeTiket
        ).setOnClickListener {

            // Tiket baru hanya dibuat ketika OK ditekan.
            if (tiketLama == null) {

                StokManager.buatTiket(
                    this,
                    nominal
                )

                etNominalTambahStok.text.clear()
                layoutFormTambahStok.visibility = View.GONE

                tampilkanRiwayat()
            }

            dialog.dismiss()
        }
    }

    private fun tampilkanRiwayat() {

        val daftar = StokManager.ambilDaftarTiket(this)

        // Menghapus item tampilan sebelumnya.
        llRiwayatTambahStok.removeAllViews()

        if (daftar.isEmpty()) {

            tvJumlahRiwayatStok.text =
                "Menampilkan 0 dari 0 data"

            llRiwayatTambahStok.addView(tvRiwayatKosong)
            tvRiwayatKosong.visibility = View.VISIBLE

            return
        }

        tvRiwayatKosong.visibility = View.GONE

        // Membatasi jumlah data yang ditampilkan.
        val jumlahData = minOf(jumlahDitampilkan, daftar.size)

        tvJumlahRiwayatStok.text =
            "Menampilkan $jumlahData dari ${daftar.size} data"

        val formatRupiah =
            NumberFormat.getNumberInstance(Locale("in", "ID"))

        val formatTanggal =
            SimpleDateFormat(
                "dd/MM/yyyy HH:mm:ss",
                Locale("id", "ID")
            )

        // Menampilkan data sesuai batas jumlah.
        for (tiket in daftar.take(jumlahData)) {

            val item = layoutInflater.inflate(
                R.layout.item_riwayat_tiket_stok,
                llRiwayatTambahStok,
                false
            )

            item.findViewById<TextView>(
                R.id.tvNominalRiwayat
            ).text = "Rp ${formatRupiah.format(tiket.nominal)}"

            item.findViewById<TextView>(
                R.id.tvTanggalRiwayat
            ).text = formatTanggal.format(Date(tiket.tanggal))

            val status = item.findViewById<TextView>(
                R.id.tvStatusRiwayat
            )

            status.text = tiket.status

            if (tiket.status == "Open") {

                status.setTextColor(
                    android.graphics.Color.parseColor("#39B34A")
                )

            } else {

                status.setTextColor(
                    android.graphics.Color.parseColor("#333333")
                )

                status.setTypeface(
                    null,
                    android.graphics.Typeface.NORMAL
                )
            }

            item.setOnClickListener {

                if (tiket.status == "Open") {

                    tampilkanTiket(tiket.nominal, tiket)

                } else {

                    val intent = android.content.Intent(
                        this,
                        DetailTiketActivity::class.java
                    )

                    intent.putExtra("nominal_tiket", tiket.nominal)
                    intent.putExtra("tanggal_tiket", tiket.tanggal)
                    intent.putExtra("status_tiket", tiket.status)

                    startActivity(intent)
                }
            }

            llRiwayatTambahStok.addView(item)
        }

        // Tombol tampilkan lebih banyak.
        if (jumlahData < daftar.size) {

            val btnLebihBanyak = Button(this)

            btnLebihBanyak.text = "Tampilkan Lebih Banyak"
            btnLebihBanyak.isAllCaps = false

            val ukuran = resources.displayMetrics.density

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.topMargin = (12 * ukuran).toInt()
            params.bottomMargin = (12 * ukuran).toInt()

            btnLebihBanyak.layoutParams = params

            btnLebihBanyak.setOnClickListener {

                jumlahDitampilkan += 10

                tampilkanRiwayat()
            }

            llRiwayatTambahStok.addView(btnLebihBanyak)
        }
    }

    override fun onResume() {
        super.onResume()

        StokManager.prosesTiketBerhasil(this)
        tampilkanRiwayat()

        handler.removeCallbacks(pemeriksaTiket)
        handler.post(pemeriksaTiket)
    }

    override fun onPause() {
        handler.removeCallbacks(pemeriksaTiket)
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacks(pemeriksaTiket)
        super.onDestroy()
    }
}
