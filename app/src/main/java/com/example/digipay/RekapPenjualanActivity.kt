
package com.example.digipay

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RekapPenjualanActivity : AppCompatActivity() {

    private lateinit var tvPeriodeRekap: TextView
    private lateinit var tvOmzet: TextView
    private lateinit var tvKeuntungan: TextView
    private lateinit var tvModal: TextView
    private lateinit var tvJumlahTransaksi: TextView
    private lateinit var tvTotalPiutang: TextView
    private lateinit var tvProdukTerlaris: TextView

    private lateinit var grafikContainer: FrameLayout
    private lateinit var containerRincianProduk: LinearLayout

    private lateinit var btnHarian: View
    private lateinit var btnMingguan: View
    private lateinit var btnBulanan: View

    private var periode = "harian"

    private val rupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val tanggalFormat =
        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    private val modeGelap: Boolean
        get() = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    private val warnaTeks: Int
        get() = ContextCompat.getColor(this, R.color.rekap_text)

    private val warnaSekunder: Int
        get() = ContextCompat.getColor(this, R.color.rekap_secondary)

    private data class DataGrafik(
        val label: String,
        val omzet: Long,
        val keuntungan: Long
    )

    private data class Ringkasan(
        val transaksi: List<RiwayatTransaksi>,
        val omzet: Long,
        val modal: Long,
        val keuntungan: Long,
        val piutang: Long
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rekap_penjualan)

        tvPeriodeRekap = findViewById(R.id.tvPeriodeRekap)
        tvOmzet = findViewById(R.id.tvOmzet)
        tvKeuntungan = findViewById(R.id.tvKeuntungan)
        tvModal = findViewById(R.id.tvModal)
        tvJumlahTransaksi = findViewById(R.id.tvJumlahTransaksi)
        tvTotalPiutang = findViewById(R.id.tvTotalPiutang)
        tvProdukTerlaris = findViewById(R.id.tvProdukTerlaris)

        grafikContainer = findViewById(R.id.grafikContainer)
        containerRincianProduk =
            findViewById(R.id.containerRincianProduk)

        btnHarian = findViewById(R.id.btnHarian)
        btnMingguan = findViewById(R.id.btnMingguan)
        btnBulanan = findViewById(R.id.btnBulanan)

        findViewById<View>(R.id.btnKembaliRekap)
            .setOnClickListener {
                finish()
            }

        btnHarian.setOnClickListener {
            ubahPeriode("harian")
        }

        btnMingguan.setOnClickListener {
            ubahPeriode("mingguan")
        }

        btnBulanan.setOnClickListener {
            ubahPeriode("bulanan")
        }

        findViewById<View>(R.id.btnCetakRekap)
            .setOnClickListener {
                cetakRekap()
            }

        aturTampilanTombolPeriode()
        tampilkanRekap()
    }

    private fun ubahPeriode(nilai: String) {
        periode = nilai
        aturTampilanTombolPeriode()
        tampilkanRekap()
    }

    private fun aturTampilanTombolPeriode() {
        val tombol = listOf(
            "harian" to btnHarian,
            "mingguan" to btnMingguan,
            "bulanan" to btnBulanan
        )

        tombol.forEach { (nama, view) ->
            val teks = view as TextView

            if (periode == nama) {
                teks.setBackgroundResource(R.drawable.bg_tab_aktif)
                teks.setTextColor(
                    ContextCompat.getColor(this, R.color.rekap_primary)
                )
            } else {
                teks.setBackgroundResource(R.drawable.bg_tab_nonaktif)
                teks.setTextColor(warnaSekunder)
            }
        }
    }

    private fun ambilRentangTanggal(): Pair<Long, Long> {
        val awal = Calendar.getInstance()
        val akhir = Calendar.getInstance()

        when (periode) {
            "harian" -> {
                awal.set(Calendar.HOUR_OF_DAY, 0)
                awal.set(Calendar.MINUTE, 0)
                awal.set(Calendar.SECOND, 0)
                awal.set(Calendar.MILLISECOND, 0)

                akhir.timeInMillis = awal.timeInMillis
                akhir.add(Calendar.DAY_OF_MONTH, 1)
            }

            "mingguan" -> {
                awal.set(Calendar.HOUR_OF_DAY, 0)
                awal.set(Calendar.MINUTE, 0)
                awal.set(Calendar.SECOND, 0)
                awal.set(Calendar.MILLISECOND, 0)

                val selisih =
                    (awal.get(Calendar.DAY_OF_WEEK) -
                            Calendar.MONDAY + 7) % 7

                awal.add(Calendar.DAY_OF_MONTH, -selisih)

                akhir.timeInMillis = awal.timeInMillis
                akhir.add(Calendar.DAY_OF_MONTH, 7)
            }

            "bulanan" -> {
                awal.set(Calendar.DAY_OF_MONTH, 1)
                awal.set(Calendar.HOUR_OF_DAY, 0)
                awal.set(Calendar.MINUTE, 0)
                awal.set(Calendar.SECOND, 0)
                awal.set(Calendar.MILLISECOND, 0)

                akhir.timeInMillis = awal.timeInMillis
                akhir.add(Calendar.MONTH, 1)
            }
        }

        return Pair(awal.timeInMillis, akhir.timeInMillis)
    }

    private fun ambilRingkasan(): Ringkasan {
        val rentang = ambilRentangTanggal()

        val semuaTransaksi =
            StokManager.ambilRiwayatTransaksi(this)

        val transaksiPeriode = semuaTransaksi.filter {
            it.tanggal >= rentang.first &&
                    it.tanggal < rentang.second
        }

        val transaksiPiutang = transaksiPeriode.filter {
            it.status == "Sukses (Piutang)"
        }

        val transaksiDibayar = transaksiPeriode.filter {
            it.status == "Transaksi Sukses"
        }

        val omzet = transaksiDibayar.sumOf {
            if (it.hargaJual > 0L) {
                it.hargaJual
            } else {
                it.harga + 2000L
            }
        }

        val modal = transaksiDibayar.sumOf {
            it.harga
        }

        val keuntungan = omzet - modal

        val piutang = transaksiPiutang.sumOf {
            it.nominalPiutang
        }

        return Ringkasan(
            transaksi = transaksiDibayar,
            omzet = omzet,
            modal = modal,
            keuntungan = keuntungan,
            piutang = piutang
        )
    }

    private fun tampilkanRekap() {
        val ringkasan = ambilRingkasan()

        tvOmzet.text = rupiah.format(ringkasan.omzet)
        tvKeuntungan.text = rupiah.format(ringkasan.keuntungan)
        tvModal.text = rupiah.format(ringkasan.modal)

        tvJumlahTransaksi.text =
            "${ringkasan.transaksi.size} Transaksi"

        tvTotalPiutang.text =
            rupiah.format(ringkasan.piutang)

        tampilkanPeriode()
        tampilkanRincianProduk(ringkasan.transaksi)
        tampilkanProdukTerlaris(ringkasan.transaksi)
        tampilkanGrafik(ringkasan.transaksi)
    }

    private fun tampilkanPeriode() {
        val rentang = ambilRentangTanggal()
        val awal = Date(rentang.first)

        val akhir = Calendar.getInstance().apply {
            timeInMillis = rentang.second
            add(Calendar.DAY_OF_MONTH, -1)
        }.time

        tvPeriodeRekap.text = when (periode) {
            "harian" ->
                "Rekap tanggal ${tanggalFormat.format(awal)}"

            "mingguan" ->
                "${tanggalFormat.format(awal)} - ${tanggalFormat.format(akhir)}"

            else ->
                SimpleDateFormat(
                    "MMMM yyyy",
                    Locale("id", "ID")
                ).format(awal)
        }
    }

    private fun tampilkanRincianProduk(
        daftar: List<RiwayatTransaksi>
    ) {
        containerRincianProduk.removeAllViews()

        if (daftar.isEmpty()) {
            val kosong = TextView(this).apply {
                text = "Belum ada penjualan pada periode ini"
                textSize = 13f
                setTextColor(warnaSekunder)
                setPadding(12, 16, 12, 16)
            }

            containerRincianProduk.addView(kosong)
            return
        }

        val kelompok = daftar.groupBy {
            it.namaProduk
        }

        kelompok.forEach { (nama, transaksi) ->

            val omzet = transaksi.sumOf {
                if (it.hargaJual > 0L) {
                    it.hargaJual
                } else {
                    it.harga + 2000L
                }
            }

            val keuntungan = transaksi.sumOf {
                val hargaJual =
                    if (it.hargaJual > 0L) {
                        it.hargaJual
                    } else {
                        it.harga + 2000L
                    }

                hargaJual - it.harga
            }

            val baris = TextView(this).apply {
                text = "$nama\n" +
                        "${transaksi.size} transaksi  •  " +
                        "Omzet ${rupiah.format(omzet)}\n" +
                        "Keuntungan ${rupiah.format(keuntungan)}"

                textSize = 13f
                setTextColor(warnaTeks)
                setPadding(12, 14, 12, 14)
            }

            containerRincianProduk.addView(baris)
        }
    }

    private fun tampilkanProdukTerlaris(
        daftar: List<RiwayatTransaksi>
    ) {
        val terlaris = daftar
            .groupingBy { it.namaProduk }
            .eachCount()
            .maxByOrNull { it.value }

        tvProdukTerlaris.text = if (terlaris != null) {
            "${terlaris.key} (${terlaris.value} transaksi)"
        } else {
            "Belum ada penjualan"
        }
    }

    private fun tampilkanGrafik(
        daftar: List<RiwayatTransaksi>
    ) {
        grafikContainer.removeAllViews()

        val grafik = buatDataGrafik(daftar)

        grafikContainer.addView(
            GrafikRekapView(this, grafik)
        )
    }

    private fun buatDataGrafik(
        daftar: List<RiwayatTransaksi>
    ): List<DataGrafik> {

        val jumlahKolom = when (periode) {
            "harian" -> 24
            "mingguan" -> 7
            else -> Calendar.getInstance()
                .getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        val namaHari = listOf(
            "Sen", "Sel", "Rab", "Kam",
            "Jum", "Sab", "Min"
        )

        val hasil = MutableList(jumlahKolom) { index ->
            DataGrafik(
                label = when (periode) {
                    "harian" -> "%02d".format(index)
                    "mingguan" -> namaHari[index]
                    else -> (index + 1).toString()
                },
                omzet = 0L,
                keuntungan = 0L
            )
        }

        val omzet = LongArray(jumlahKolom)
        val keuntungan = LongArray(jumlahKolom)

        daftar.forEach { transaksi ->

            val kalender = Calendar.getInstance().apply {
                timeInMillis = transaksi.tanggal
            }

            val indeks = when (periode) {
                "harian" ->
                    kalender.get(Calendar.HOUR_OF_DAY)

                "mingguan" -> {
                    val hari = kalender.get(Calendar.DAY_OF_WEEK)
                    (hari + 5) % 7
                }

                else ->
                    kalender.get(Calendar.DAY_OF_MONTH) - 1
            }

            if (indeks in 0 until jumlahKolom) {
                val hargaJual =
                    if (transaksi.hargaJual > 0L) {
                        transaksi.hargaJual
                    } else {
                        transaksi.harga + 2000L
                    }

                omzet[indeks] += hargaJual
                keuntungan[indeks] +=
                    hargaJual - transaksi.harga
            }
        }

        for (i in 0 until jumlahKolom) {
            hasil[i] = hasil[i].copy(
                omzet = omzet[i],
                keuntungan = keuntungan[i]
            )
        }

        return hasil
    }

    private fun cetakRekap() {
        val ringkasan = ambilRingkasan()

        val html = """
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: Arial;
                        padding: 24px;
                        color: #222;
                    }
                    h2 { text-align: center; }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                    }
                    td {
                        padding: 10px;
                        border-bottom: 1px solid #ddd;
                    }
                </style>
            </head>
            <body>
                <h2>REKAP PENJUALAN DIGIPAY</h2>
                <p>${tvPeriodeRekap.text}</p>
                <table>
                    <tr>
                        <td>Omzet Penjualan</td>
                        <td>${rupiah.format(ringkasan.omzet)}</td>
                    </tr>
                    <tr>
                        <td>Total Modal</td>
                        <td>${rupiah.format(ringkasan.modal)}</td>
                    </tr>
                    <tr>
                        <td>Total Keuntungan</td>
                        <td>${rupiah.format(ringkasan.keuntungan)}</td>
                    </tr>
                    <tr>
                        <td>Jumlah Transaksi</td>
                        <td>${ringkasan.transaksi.size}</td>
                    </tr>
                    <tr>
                        <td>Total Piutang</td>
                        <td>${rupiah.format(ringkasan.piutang)}</td>
                    </tr>
                </table>
                <p>Dicetak melalui aplikasi DigiPay.</p>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(this)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                val printManager =
                    getSystemService(Context.PRINT_SERVICE) as PrintManager

                val adapter =
                    webView.createPrintDocumentAdapter(
                        "Rekap_Penjualan_DigiPay"
                    )

                printManager.print(
                    "Rekap Penjualan DigiPay",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }

        webView.loadDataWithBaseURL(
            null,
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private inner class GrafikRekapView(
        context: Context,
        private val data: List<DataGrafik>
    ) : View(context) {

        private val cat = Paint(Paint.ANTI_ALIAS_FLAG)

        private val biru = Color.rgb(40, 115, 220)
        private val oranye = Color.rgb(245, 145, 45)

        private fun formatSumbu(nilai: Long): String {
            return when {
                nilai >= 1_000_000L ->
                    "Rp${nilai / 1_000_000} jt"

                nilai >= 1_000L ->
                    "Rp${nilai / 1_000} rb"

                else ->
                    "Rp$nilai"
            }
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            if (data.isEmpty()) return

            val kiri = 105f
            val kanan = width - 20f
            val atas = 30f
            val bawah = height - 50f

            val tinggi = bawah - atas
            val lebar = kanan - kiri

            if (tinggi <= 0f || lebar <= 0f) return

            val maksimum = maxOf(
                data.maxOfOrNull { it.omzet } ?: 0L,
                data.maxOfOrNull { it.keuntungan } ?: 0L,
                1L
            )

            val warnaGaris =
                if (modeGelap) Color.rgb(75, 90, 105)
                else Color.LTGRAY

            val warnaLabel =
                if (modeGelap) Color.rgb(220, 230, 240)
                else Color.DKGRAY

            // Garis dan angka sumbu Y
            cat.color = warnaGaris
            cat.strokeWidth = 1f
            cat.style = Paint.Style.STROKE

            for (i in 0..4) {
                val posisiY = bawah - tinggi * i / 4f

                canvas.drawLine(
                    kiri,
                    posisiY,
                    kanan,
                    posisiY,
                    cat
                )

                cat.style = Paint.Style.FILL
                cat.color = warnaLabel
                cat.textSize = 22f
                cat.textAlign = Paint.Align.RIGHT

                val nilai = maksimum * i / 4L

                canvas.drawText(
                    formatSumbu(nilai),
                    kiri - 10f,
                    posisiY + 7f,
                    cat
                )

                cat.style = Paint.Style.STROKE
                cat.color = warnaGaris
            }

            val jarak = lebar / data.size
            val lebarBatang = minOf(jarak * 0.5f, 28f)

            // Batang omzet dan label sumbu X
            data.forEachIndexed { index, item ->

                val tengah = kiri + jarak * (index + 0.5f)

                val tinggiBatang =
                    item.omzet.toFloat() /
                            maksimum.toFloat() * tinggi

                cat.color = biru
                cat.style = Paint.Style.FILL

                canvas.drawRoundRect(
                    tengah - lebarBatang / 2,
                    bawah - tinggiBatang,
                    tengah + lebarBatang / 2,
                    bawah,
                    5f,
                    5f,
                    cat
                )

                val tampilkanLabel = when (periode) {
                    "harian" -> index % 3 == 0
                    "mingguan" -> true
                    else -> index % 3 == 0
                }

                if (tampilkanLabel) {
                    cat.color = warnaLabel
                    cat.textSize = if (data.size > 20) 20f else 24f
                    cat.textAlign = Paint.Align.CENTER

                    canvas.drawText(
                        item.label,
                        tengah,
                        height - 15f,
                        cat
                    )
                }
            }

            // Titik keuntungan
            val titik = data.mapIndexed { index, item ->

                val x = kiri + jarak * (index + 0.5f)

                val y = bawah -
                        (item.keuntungan.toFloat() /
                                maksimum.toFloat() * tinggi)

                Pair(x, y)
            }

            // Garis keuntungan
            cat.color = oranye
            cat.strokeWidth = 3f
            cat.style = Paint.Style.STROKE

            for (i in 0 until titik.size - 1) {
                canvas.drawLine(
                    titik[i].first,
                    titik[i].second,
                    titik[i + 1].first,
                    titik[i + 1].second,
                    cat
                )
            }

            // Lingkaran titik keuntungan
            cat.style = Paint.Style.FILL

            titik.forEach { (x, y) ->
                canvas.drawCircle(x, y, 4f, cat)
            }
        }
    }
}
