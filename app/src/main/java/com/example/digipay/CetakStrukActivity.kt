
package com.example.digipay

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.OutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CetakStrukActivity : AppCompatActivity() {

    private var idTransaksi: Long = -1L

    private lateinit var etStrukHarga: EditText
    private lateinit var tvStrukHargaTampil: TextView
    private lateinit var tvStrukHargaAsli: TextView

    private var hargaAwal: Long = 0L

    companion object {
        private const val REQUEST_STORAGE = 100
    }

    private val formatRupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cetak_struk)

        idTransaksi = intent.getLongExtra(
            "ID_TRANSAKSI",
            -1L
        )

        etStrukHarga = findViewById(R.id.etStrukHarga)

        tvStrukHargaTampil = findViewById(
            R.id.tvStrukHargaTampil
        )

        tvStrukHargaAsli = findViewById(
            R.id.tvStrukHargaAsli
        )

        findViewById<TextView>(R.id.btnKembaliStruk)
            .setOnClickListener {
                finish()
            }

        tampilkanDataStruk()

        etStrukHarga.addTextChangedListener(
            object : TextWatcher {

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

                    val nominal = s.toString().toLongOrNull()

                    tvStrukHargaTampil.text =
                        if (nominal != null) {
                            formatRupiah.format(nominal)
                        } else {
                            formatRupiah.format(0L)
                        }
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        findViewById<Button>(R.id.btnSimpanStruk)
            .setOnClickListener {
                periksaIzinPenyimpanan()
            }

        findViewById<Button>(R.id.btnPrintStruk)
            .setOnClickListener {
                cetakStruk()
            }
    }

    // ==================================
    // TAMPILKAN DATA STRUK
    // ==================================

    private fun tampilkanDataStruk() {

        val transaksi = StokManager
            .ambilRiwayatTransaksi(this)
            .find { it.id == idTransaksi }

        if (transaksi == null) {

            Toast.makeText(
                this,
                "Data transaksi tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        val pengguna = FirebaseAuth
            .getInstance()
            .currentUser

        val namaPengguna =
            pengguna?.displayName?.takeIf {
                it.isNotBlank()
            } ?: pengguna?.email?.substringBefore("@")
            ?: "DigiPay"

        findViewById<TextView>(
            R.id.tvStrukNamaPengguna
        ).text = namaPengguna

        val tanggal = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale("id", "ID")
        ).format(Date(transaksi.tanggal))

        findViewById<TextView>(
            R.id.tvStrukTanggal
        ).text = tanggal

        findViewById<TextView>(
            R.id.tvStrukNomorTujuan
        ).text = transaksi.nomorTujuan

        findViewById<TextView>(
            R.id.tvStrukProduk
        ).text = transaksi.namaProduk

        val tvStatus = findViewById<TextView>(
            R.id.tvStrukStatus
        )

        if (transaksi.status == "Sukses (Piutang)") {

            tvStatus.text = "Sukses (Piutang)"

            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#E53935")
            )

        } else {

            tvStatus.text = "Transaksi Sukses"

            tvStatus.setTextColor(
                android.graphics.Color.parseColor("#159447")
            )
        }

        // HARGA ASLI PRODUK
        hargaAwal = transaksi.harga

        tvStrukHargaAsli.text =
            formatRupiah.format(hargaAwal)

        // HARGA JUAL
        // Jika sudah pernah diedit, gunakan harga tersimpan.
        // Jika belum, tambahkan Rp2.000.

        val hargaJual = if (transaksi.hargaJual > 0L) {
            transaksi.hargaJual
        } else {
            hargaAwal + 2000L
        }

        etStrukHarga.setText(
            hargaJual.toString()
        )

        tvStrukHargaTampil.text =
            formatRupiah.format(hargaJual)
    }

    // ==================================
    // AMBIL DAN SIMPAN HARGA JUAL
    // ==================================

    private fun ambilHargaStruk(): Long? {

        val hargaJual = etStrukHarga.text
            .toString()
            .trim()
            .toLongOrNull()

        if (hargaJual == null || hargaJual <= 0L) {

            Toast.makeText(
                this,
                "Masukkan harga jual yang benar",
                Toast.LENGTH_SHORT
            ).show()

            return null
        }

        // Simpan harga jual ke riwayat transaksi.
        StokManager.simpanHargaJual(
            this,
            idTransaksi,
            hargaJual
        )

        return hargaJual
    }

    // ==================================
    // IZIN PENYIMPANAN
    // ==================================

    private fun periksaIzinPenyimpanan() {

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    REQUEST_STORAGE
                )

            } else {

                simpanStrukKeGaleri()
            }

        } else {

            simpanStrukKeGaleri()
        }
    }

    // ==================================
    // SIMPAN STRUK KE GALERI
    // ==================================

    private fun simpanStrukKeGaleri() {

        val hargaJual = ambilHargaStruk() ?: return

        tvStrukHargaAsli.text =
            formatRupiah.format(hargaAwal)

        tvStrukHargaTampil.text =
            formatRupiah.format(hargaJual)

        val layoutStruk = findViewById<LinearLayout>(
            R.id.layoutStruk
        )

        layoutStruk.post {

            if (layoutStruk.width <= 0 ||
                layoutStruk.height <= 0
            ) {

                Toast.makeText(
                    this,
                    "Struk belum siap disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                return@post
            }

            val bitmap = Bitmap.createBitmap(
                layoutStruk.width,
                layoutStruk.height,
                Bitmap.Config.ARGB_8888
            )

            layoutStruk.draw(Canvas(bitmap))

            val namaFile =
                "Struk_DigiPay_${System.currentTimeMillis()}.png"

            var uri: Uri? = null

            try {

                val values = ContentValues().apply {

                    put(
                        MediaStore.Images.Media.DISPLAY_NAME,
                        namaFile
                    )

                    put(
                        MediaStore.Images.Media.MIME_TYPE,
                        "image/png"
                    )

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/DigiPay"
                        )

                        put(
                            MediaStore.Images.Media.IS_PENDING,
                            1
                        )

                    } else {

                        val folder = File(
                            Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_PICTURES
                            ),
                            "DigiPay"
                        )

                        if (!folder.exists()) {
                            folder.mkdirs()
                        }

                        put(
                            MediaStore.Images.Media.DATA,
                            File(folder, namaFile).absolutePath
                        )
                    }
                }

                uri = contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                ) ?: throw Exception("Gagal membuat file gambar")

                val outputStream: OutputStream =
                    contentResolver.openOutputStream(uri)
                        ?: throw Exception("Gagal membuka file gambar")

                outputStream.use {
                    bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        it
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                    val selesai = ContentValues().apply {
                        put(
                            MediaStore.Images.Media.IS_PENDING,
                            0
                        )
                    }

                    contentResolver.update(
                        uri,
                        selesai,
                        null,
                        null
                    )
                }

                Toast.makeText(
                    this,
                    "Struk berhasil disimpan ke Galeri",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                uri?.let {
                    contentResolver.delete(it, null, null)
                }

                Toast.makeText(
                    this,
                    "Gagal menyimpan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                bitmap.recycle()
            }
        }
    }

    // ==================================
    // CETAK STRUK
    // ==================================

    private fun cetakStruk() {

        val hargaJual = ambilHargaStruk() ?: return

        tvStrukHargaAsli.text =
            formatRupiah.format(hargaAwal)

        tvStrukHargaTampil.text =
            formatRupiah.format(hargaJual)

        val layoutStruk = findViewById<LinearLayout>(
            R.id.layoutStruk
        )

        layoutStruk.post {

            if (layoutStruk.width <= 0 ||
                layoutStruk.height <= 0
            ) {

                Toast.makeText(
                    this,
                    "Struk belum siap dicetak",
                    Toast.LENGTH_SHORT
                ).show()

                return@post
            }

            val bitmap = Bitmap.createBitmap(
                layoutStruk.width,
                layoutStruk.height,
                Bitmap.Config.ARGB_8888
            )

            layoutStruk.draw(Canvas(bitmap))

            val printManager = getSystemService(
                Context.PRINT_SERVICE
            ) as PrintManager

            val adapter = object : PrintDocumentAdapter() {

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {

                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }

                    val info = PrintDocumentInfo.Builder(
                        "Struk_DigiPay.pdf"
                    )
                        .setContentType(
                            PrintDocumentInfo.CONTENT_TYPE_DOCUMENT
                        )
                        .setPageCount(1)
                        .build()

                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal,
                    callback: WriteResultCallback
                ) {

                    val pdf = PdfDocument()

                    try {

                        if (cancellationSignal.isCanceled) {
                            callback.onWriteCancelled()
                            return
                        }

                        val pageInfo =
                            PdfDocument.PageInfo.Builder(
                                595,
                                842,
                                1
                            ).create()

                        val page = pdf.startPage(pageInfo)

                        val paint = Paint(
                            Paint.ANTI_ALIAS_FLAG
                        )

                        val batas = 40f
                        val lebar = 595f - (batas * 2)
                        val tinggi = 842f - (batas * 2)

                        val rasio = minOf(
                            lebar / bitmap.width,
                            tinggi / bitmap.height
                        )

                        val lebarGambar =
                            bitmap.width * rasio

                        val tinggiGambar =
                            bitmap.height * rasio

                        val kiri =
                            (595f - lebarGambar) / 2

                        val atas =
                            (842f - tinggiGambar) / 2

                        val tujuan = RectF(
                            kiri,
                            atas,
                            kiri + lebarGambar,
                            atas + tinggiGambar
                        )

                        page.canvas.drawBitmap(
                            bitmap,
                            null,
                            tujuan,
                            paint
                        )

                        pdf.finishPage(page)

                        if (cancellationSignal.isCanceled) {
                            callback.onWriteCancelled()
                            return
                        }

                        ParcelFileDescriptor
                            .AutoCloseOutputStream(destination)
                            .use { output ->
                                pdf.writeTo(output)
                            }

                        callback.onWriteFinished(
                            arrayOf(PageRange.ALL_PAGES)
                        )

                    } catch (e: Exception) {

                        callback.onWriteFailed(
                            e.message ?: "Gagal mencetak struk"
                        )

                    } finally {

                        pdf.close()
                        bitmap.recycle()
                    }
                }
            }

            try {

                printManager.print(
                    "Cetak Struk DigiPay",
                    adapter,
                    PrintAttributes.Builder()
                        .setMediaSize(
                            PrintAttributes.MediaSize.ISO_A4
                        )
                        .setColorMode(
                            PrintAttributes.COLOR_MODE_COLOR
                        )
                        .build()
                )

            } catch (e: Exception) {

                bitmap.recycle()

                Toast.makeText(
                    this,
                    "Layanan printer tidak tersedia",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ==================================
    // HASIL IZIN PENYIMPANAN
    // ==================================

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_STORAGE) {

            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                simpanStrukKeGaleri()

            } else {

                Toast.makeText(
                    this,
                    "Izin penyimpanan diperlukan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
