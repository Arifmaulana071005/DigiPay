
package com.example.digipay

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import java.text.NumberFormat
import java.util.Locale

class InfoAkunActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private val penyimpananFoto = "digipay_foto_profil"

    private val pilihFoto =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                    simpanFotoProfil(uri)

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Gagal memilih foto profil.",
                        Toast.LENGTH_SHORT
                    ).show()
                    e.printStackTrace()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info_akun)

        auth = FirebaseAuth.getInstance()

        val pengguna = auth.currentUser

        val namaFirebase = pengguna?.displayName
            ?.takeIf { it.isNotBlank() }

        if (namaFirebase != null) {
            tampilkanInformasiAkun(namaFirebase)
        } else {
            tampilkanDialogNama()
        }

        // Tampilkan foto yang sudah tersimpan
        tampilkanFotoTersimpan()

        // Klik tombol edit foto
        findViewById<TextView>(R.id.btnEditFoto)
            .setOnClickListener {
                tampilkanMenuFoto()
            }

        // Klik foto untuk memperbesar
        findViewById<ImageView>(R.id.ivFotoProfil)
            .setOnClickListener {
                tampilkanFotoBesar()
            }

        // Kembali
        findViewById<TextView>(R.id.btnKembaliInfo)
            .setOnClickListener {
                finish()
            }
    }

    // MENU EDIT FOTO
    private fun tampilkanMenuFoto() {

        val fotoTersimpan = getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        ).getString(penyimpananFoto, null)

        val pilihan = if (fotoTersimpan != null) {
            arrayOf("Ganti Foto", "Hapus Foto", "Batal")
        } else {
            arrayOf("Pilih Foto", "Batal")
        }

        AlertDialog.Builder(this)
            .setTitle("Foto Profil")
            .setItems(pilihan) { dialog, posisi ->

                if (fotoTersimpan != null) {
                    when (posisi) {
                        0 -> bukaGaleri()
                        1 -> konfirmasiHapusFoto()
                    }
                } else {
                    when (posisi) {
                        0 -> bukaGaleri()
                    }
                }
            }
            .show()
    }

    // BUKA GALERI
    private fun bukaGaleri() {
        pilihFoto.launch(arrayOf("image/*"))
    }

    // SIMPAN FOTO BARU
    private fun simpanFotoProfil(uri: Uri) {

        getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        ).edit()
            .putString(penyimpananFoto, uri.toString())
            .apply()

        findViewById<ImageView>(R.id.ivFotoProfil)
            .setImageURI(uri)

        Toast.makeText(
            this,
            "Foto profil berhasil diperbarui.",
            Toast.LENGTH_SHORT
        ).show()
    }

    // TAMPILKAN FOTO TERSIMPAN
    private fun tampilkanFotoTersimpan() {

        val fotoTersimpan = getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        ).getString(penyimpananFoto, null)

        val ivFoto = findViewById<ImageView>(R.id.ivFotoProfil)

        if (fotoTersimpan != null) {
            try {
                ivFoto.setImageURI(Uri.parse(fotoTersimpan))
            } catch (e: Exception) {
                ivFoto.setImageResource(R.drawable.ic_nav_user)
                e.printStackTrace()
            }
        } else {
            ivFoto.setImageResource(R.drawable.ic_nav_user)
        }
    }

    // KONFIRMASI HAPUS FOTO
    private fun konfirmasiHapusFoto() {

        AlertDialog.Builder(this)
            .setTitle("Hapus Foto Profil")
            .setMessage(
                "Apakah kamu yakin ingin menghapus foto profil?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                getSharedPreferences(
                    "pengaturan_digipay",
                    MODE_PRIVATE
                ).edit()
                    .remove(penyimpananFoto)
                    .apply()

                findViewById<ImageView>(R.id.ivFotoProfil)
                    .setImageResource(R.drawable.ic_nav_user)

                Toast.makeText(
                    this,
                    "Foto profil berhasil dihapus.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    // TAMPILKAN FOTO DALAM UKURAN BESAR
    private fun tampilkanFotoBesar() {

        val fotoTersimpan = getSharedPreferences(
            "pengaturan_digipay",
            MODE_PRIVATE
        ).getString(penyimpananFoto, null)

        val dialog = Dialog(this)

        val layout = FrameLayout(this)
        layout.setBackgroundColor(Color.BLACK)

        val gambar = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.BLACK)

            if (fotoTersimpan != null) {
                try {
                    setImageURI(Uri.parse(fotoTersimpan))
                } catch (e: Exception) {
                    setImageResource(R.drawable.ic_nav_user)
                }
            } else {
                setImageResource(R.drawable.ic_nav_user)
            }
        }

        val tombolTutup = TextView(this).apply {
            text = "✕"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 8, 12, 8)
            setOnClickListener {
                dialog.dismiss()
            }
        }

        layout.addView(
            gambar,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val posisiTutup = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            topMargin = 24
            marginEnd = 20
        }

        layout.addView(tombolTutup, posisiTutup)

        dialog.setContentView(layout)
        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        dialog.setCancelable(true)
        dialog.show()

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    // MEMINTA NAMA JIKA PROFIL FIREBASE BELUM MEMILIKINYA
    private fun tampilkanDialogNama() {

        val inputNama = EditText(this)
        inputNama.hint = "Masukkan nama lengkap"
        inputNama.setSingleLine(true)

        AlertDialog.Builder(this)
            .setTitle("Lengkapi Nama Pengguna")
            .setMessage(
                "Nama lengkap belum tersimpan pada profil akun. " +
                        "Masukkan nama lengkap agar dapat ditampilkan di DigiPay."
            )
            .setView(inputNama)
            .setCancelable(false)
            .setPositiveButton("Simpan", null)
            .create()
            .also { dialog ->

                dialog.setOnShowListener {

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {

                            val namaBaru =
                                inputNama.text.toString().trim()

                            if (namaBaru.isEmpty()) {
                                inputNama.error =
                                    "Nama lengkap wajib diisi"
                                return@setOnClickListener
                            }

                            val pengguna = auth.currentUser

                            if (pengguna == null) {
                                Toast.makeText(
                                    this,
                                    "Silakan login kembali.",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@setOnClickListener
                            }

                            val perubahanProfil =
                                userProfileChangeRequest {
                                    displayName = namaBaru
                                }

                            pengguna.updateProfile(perubahanProfil)
                                .addOnCompleteListener { task ->

                                    if (task.isSuccessful) {

                                        tampilkanInformasiAkun(namaBaru)

                                        Toast.makeText(
                                            this,
                                            "Nama berhasil disimpan.",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        dialog.dismiss()

                                    } else {

                                        Toast.makeText(
                                            this,
                                            task.exception?.localizedMessage
                                                ?: "Gagal menyimpan nama.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                        }
                }

                dialog.show()
            }
    }

    // MENAMPILKAN INFORMASI AKUN
    private fun tampilkanInformasiAkun(nama: String) {

        val pengguna = auth.currentUser

        val email = pengguna?.email ?: "-"
        val idPengguna = pengguna?.uid ?: "-"

        val saldo = StokManager.ambilSaldo(this)
        val poin = StokManager.ambilPoin(this)

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        findViewById<TextView>(R.id.tvNamaInfo).text = nama

        findViewById<TextView>(R.id.tvStatusInfo).text =
            "Akun DigiPay"

        findViewById<TextView>(R.id.tvDetailNama).text = nama

        findViewById<TextView>(R.id.tvDetailEmail).text = email

        findViewById<TextView>(R.id.tvDetailSaldo).text =
            formatRupiah.format(saldo)

        findViewById<TextView>(R.id.tvDetailPoin).text =
            "$poin Poin"

        findViewById<TextView>(R.id.tvDetailId).text =
            idPengguna
    }
}
