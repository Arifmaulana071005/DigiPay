
package com.example.digipay

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetailPanduanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val judul = intent.getStringExtra("JUDUL_PANDUAN") ?: "Panduan"

        val isi = when (judul) {
            "Memulai Aplikasi" ->
                "1. Buka aplikasi DigiPay.\n\n" +
                        "2. Masukkan akun untuk login.\n\n" +
                        "3. Setelah berhasil login, Anda akan masuk ke halaman utama.\n\n" +
                        "4. Gunakan menu yang tersedia sesuai kebutuhan."

            "Mengelola Stok" ->
                "1. Buka menu pengelolaan stok.\n\n" +
                        "2. Pilih fitur tambah stok.\n\n" +
                        "3. Masukkan nominal stok yang ingin ditambahkan.\n\n" +
                        "4. Ikuti petunjuk transaksi hingga selesai.\n\n" +
                        "5. Periksa saldo dan riwayat tiket deposit."

            "Melakukan Transaksi" ->
                "1. Pilih kategori produk yang ingin dijual.\n\n" +
                        "2. Pilih produk atau nominal yang tersedia.\n\n" +
                        "3. Masukkan nomor tujuan pelanggan.\n\n" +
                        "4. Periksa kembali detail transaksi.\n\n" +
                        "5. Lanjutkan transaksi dan tunggu statusnya."

            "Tarik Stok" ->
                "1. Buka menu Tarik Stok.\n\n" +
                        "2. Pilih bank tujuan.\n\n" +
                        "3. Masukkan nominal penarikan sesuai batas yang tersedia.\n\n" +
                        "4. Masukkan informasi rekening yang diminta.\n\n" +
                        "5. Periksa kembali data sebelum mengajukan penarikan."

            "Riwayat Transaksi" ->
                "1. Buka menu Riwayat Transaksi.\n\n" +
                        "2. Lihat daftar transaksi yang pernah dilakukan.\n\n" +
                        "3. Pilih transaksi untuk melihat detailnya.\n\n" +
                        "4. Gunakan fitur cetak struk jika diperlukan."

            "Mengelola Piutang" ->
                "1. Buka menu Piutang.\n\n" +
                        "2. Lihat daftar transaksi yang berstatus piutang.\n\n" +
                        "3. Pilih data piutang untuk melihat detail.\n\n" +
                        "4. Gunakan fitur yang tersedia untuk mengedit atau menghapus data."

            "Cek Mutasi" ->
                "1. Buka menu Cek Mutasi.\n\n" +
                        "2. Lihat catatan perubahan saldo.\n\n" +
                        "3. Periksa tanggal, keterangan, dan nominal mutasi."

            "Pengaturan dan Bantuan" ->
                "1. Buka menu Pengaturan.\n\n" +
                        "2. Pilih Tampilan untuk mengatur tampilan aplikasi.\n\n" +
                        "3. Pilih Bantuan dan Dukungan jika membutuhkan bantuan.\n\n" +
                        "4. Buka Tentang Aplikasi untuk melihat informasi DigiPay."

            else -> "Panduan belum tersedia."
        }

        // HALAMAN UTAMA
        val halaman = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        // HEADER BIRU
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 28)
            setBackgroundColor(Color.rgb(23, 74, 145))
        }

        // TOMBOL KEMBALI
        val tombolKembali = TextView(this).apply {
            text = "‹  Kembali"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, 4, 0, 20)
            setOnClickListener {
                finish()
            }
        }

        // JUDUL
        val tvJudul = TextView(this).apply {
            text = judul
            textSize = 24f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        // DESKRIPSI
        val tvDeskripsi = TextView(this).apply {
            text = "Panduan penggunaan fitur DigiPay"
            textSize = 14f
            setTextColor(Color.rgb(225, 235, 250))
            setPadding(0, 8, 0, 0)
        }

        header.addView(tombolKembali)
        header.addView(tvJudul)
        header.addView(tvDeskripsi)

        // ISI PANDUAN
        val isiContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
        }

        val tvSubjudul = TextView(this).apply {
            text = "Langkah-langkah"
            textSize = 19f
            setTextColor(Color.rgb(30, 45, 65))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 18)
        }

        val tvIsi = TextView(this).apply {
            text = isi
            textSize = 16f
            setTextColor(Color.rgb(65, 75, 90))
            setLineSpacing(8f, 1f)
        }

        isiContainer.addView(tvSubjudul)
        isiContainer.addView(tvIsi)

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            addView(isiContainer)
        }

        halaman.addView(header)
        halaman.addView(scrollView)

        setContentView(halaman)
    }
}
