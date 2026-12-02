
package com.example.digipay

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TiketStok(
    val id: Long,
    val nominal: Long,
    val tanggal: Long,
    val status: String,
    val saldoDitambahkan: Boolean = false
)

// Data untuk riwayat pembelian.
data class RiwayatTransaksi(
    val id: Long,
    val namaOperator: String,
    val namaProduk: String,
    val nomorTujuan: String,
    val harga: Long,
    val stokAwal: Long,
    val stokAkhir: Long,
    val tanggal: Long,
    val status: String = "Transaksi Sukses",
    val nominalPiutang: Long = 0L,
    val keteranganPiutang: String = "",
    val hargaJual: Long = 0L
)

// Data untuk riwayat mutasi penambahan stok.
data class RiwayatMutasi(
    val id: Long,
    val keterangan: String = "Tiket Deposit Stok",
    val tanggal: Long,
    val jumlah: Long,
    val stokAwal: Long,
    val stokAkhir: Long
)

// Data untuk riwayat penukaran poin.
data class RiwayatTukarPoin(
    val id: Long,
    val tanggal: Long,
    val poinDitukar: Int,
    val saldoDidapat: Long,
    val poinAwal: Int,
    val poinAkhir: Int,
    val saldoAwal: Long,
    val saldoAkhir: Long
)

object StokManager {

    private const val PREF_NAME = "digipay_stok"
    private const val KEY_TIKET = "daftar_tiket"
    private const val KEY_SALDO = "saldo_stok"
    private const val KEY_POIN = "jumlah_poin"
    private const val KEY_HISTORY = "riwayat_transaksi"
    private const val KEY_MUTASI = "riwayat_mutasi"
    private const val KEY_HISTORY_TUKAR_POIN = "riwayat_tukar_poin"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    private fun formatRupiah(): NumberFormat {
        return NumberFormat.getNumberInstance(Locale("id", "ID"))
    }

    // ==========================================
    // POIN DIGIPAY
    // ==========================================

    fun ambilPoin(context: Context): Int {
        return preferences(context).getInt(KEY_POIN, 0)
    }

    private fun tambahPoin(context: Context) {
        val poinSekarang = ambilPoin(context)

        preferences(context)
            .edit()
            .putInt(KEY_POIN, poinSekarang + 1)
            .apply()
    }

    // ==========================================
    // SALDO STOK
    // ==========================================

    fun ambilSaldo(context: Context): Long {
        return preferences(context).getLong(KEY_SALDO, 0L)
    }

    fun simpanSaldo(context: Context, saldo: Long) {
        preferences(context)
            .edit()
            .putLong(KEY_SALDO, saldo)
            .apply()
    }

    // ==========================================
    // RIWAYAT TRANSAKSI PEMBELIAN
    // ==========================================

    fun ambilRiwayatTransaksi(
        context: Context
    ): MutableList<RiwayatTransaksi> {

        val json = preferences(context)
            .getString(KEY_HISTORY, "[]") ?: "[]"

        val hasil = mutableListOf<RiwayatTransaksi>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                val harga = item.optLong("harga", 0L)

                hasil.add(
                    RiwayatTransaksi(
                        id = item.getLong("id"),
                        namaOperator = item.optString("namaOperator", ""),
                        namaProduk = item.optString("namaProduk", ""),
                        nomorTujuan = item.optString("nomorTujuan", ""),
                        harga = harga,
                        stokAwal = item.optLong("stokAwal", 0L),
                        stokAkhir = item.optLong("stokAkhir", 0L),
                        tanggal = item.optLong("tanggal", 0L),
                        status = item.optString(
                            "status",
                            "Transaksi Sukses"
                        ),
                        nominalPiutang = item.optLong(
                            "nominalPiutang",
                            0L
                        ),
                        keteranganPiutang = item.optString(
                            "keteranganPiutang",
                            ""
                        ),
                        hargaJual = item.optLong(
                            "hargaJual",
                            harga + 2000L
                        )
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return hasil.sortedByDescending { it.tanggal }.toMutableList()
    }

    fun simpanRiwayatTransaksi(
        context: Context,
        daftar: List<RiwayatTransaksi>
    ) {
        val array = JSONArray()

        daftar.forEach { riwayat ->
            val item = JSONObject().apply {
                put("id", riwayat.id)
                put("namaOperator", riwayat.namaOperator)
                put("namaProduk", riwayat.namaProduk)
                put("nomorTujuan", riwayat.nomorTujuan)
                put("harga", riwayat.harga)
                put("stokAwal", riwayat.stokAwal)
                put("stokAkhir", riwayat.stokAkhir)
                put("tanggal", riwayat.tanggal)
                put("status", riwayat.status)
                put("nominalPiutang", riwayat.nominalPiutang)
                put("keteranganPiutang", riwayat.keteranganPiutang)
                put("hargaJual", riwayat.hargaJual)
            }

            array.put(item)
        }

        preferences(context)
            .edit()
            .putString(KEY_HISTORY, array.toString())
            .apply()
    }

    // ==========================================
    // MEMPERBARUI HARGA JUAL TRANSAKSI
    // ==========================================

    fun perbaruiHargaJual(
        context: Context,
        idTransaksi: Long,
        hargaJualBaru: Long
    ): Boolean {

        if (hargaJualBaru <= 0L) return false

        val daftar = ambilRiwayatTransaksi(context)

        val posisi = daftar.indexOfFirst {
            it.id == idTransaksi
        }

        if (posisi == -1) return false

        daftar[posisi] = daftar[posisi].copy(
            hargaJual = hargaJualBaru
        )

        simpanRiwayatTransaksi(context, daftar)

        return true
    }

    // ==========================================
    // RIWAYAT MUTASI PENAMBAHAN STOK
    // ==========================================

    fun ambilRiwayatMutasi(
        context: Context
    ): MutableList<RiwayatMutasi> {

        val json = preferences(context)
            .getString(KEY_MUTASI, "[]") ?: "[]"

        val hasil = mutableListOf<RiwayatMutasi>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                hasil.add(
                    RiwayatMutasi(
                        id = item.getLong("id"),
                        keterangan = item.optString(
                            "keterangan",
                            "Tiket Deposit Stok"
                        ),
                        tanggal = item.getLong("tanggal"),
                        jumlah = item.getLong("jumlah"),
                        stokAwal = item.getLong("stokAwal"),
                        stokAkhir = item.getLong("stokAkhir")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return hasil.sortedByDescending { it.tanggal }.toMutableList()
    }

    fun simpanRiwayatMutasi(
        context: Context,
        daftar: List<RiwayatMutasi>
    ) {
        val array = JSONArray()

        daftar.forEach { mutasi ->
            val item = JSONObject().apply {
                put("id", mutasi.id)
                put("keterangan", mutasi.keterangan)
                put("tanggal", mutasi.tanggal)
                put("jumlah", mutasi.jumlah)
                put("stokAwal", mutasi.stokAwal)
                put("stokAkhir", mutasi.stokAkhir)
            }

            array.put(item)
        }

        preferences(context)
            .edit()
            .putString(KEY_MUTASI, array.toString())
            .apply()
    }

    // ==========================================
    // RIWAYAT TUKAR POIN
    // ==========================================

    fun ambilRiwayatTukarPoin(
        context: Context
    ): MutableList<RiwayatTukarPoin> {

        val json = preferences(context)
            .getString(KEY_HISTORY_TUKAR_POIN, "[]") ?: "[]"

        val hasil = mutableListOf<RiwayatTukarPoin>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                hasil.add(
                    RiwayatTukarPoin(
                        id = item.getLong("id"),
                        tanggal = item.getLong("tanggal"),
                        poinDitukar = item.getInt("poinDitukar"),
                        saldoDidapat = item.getLong("saldoDidapat"),
                        poinAwal = item.getInt("poinAwal"),
                        poinAkhir = item.getInt("poinAkhir"),
                        saldoAwal = item.getLong("saldoAwal"),
                        saldoAkhir = item.getLong("saldoAkhir")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return hasil.sortedByDescending { it.tanggal }.toMutableList()
    }

    // ==========================================
    // TIKET TAMBAH STOK
    // ==========================================

    fun ambilDaftarTiket(
        context: Context
    ): MutableList<TiketStok> {

        val json = preferences(context)
            .getString(KEY_TIKET, "[]") ?: "[]"

        val hasil = mutableListOf<TiketStok>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                hasil.add(
                    TiketStok(
                        id = item.getLong("id"),
                        nominal = item.getLong("nominal"),
                        tanggal = item.getLong("tanggal"),
                        status = item.getString("status"),
                        saldoDitambahkan = item.optBoolean(
                            "saldoDitambahkan",
                            false
                        )
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return hasil
    }

    fun simpanDaftarTiket(
        context: Context,
        daftar: List<TiketStok>
    ) {
        val array = JSONArray()

        daftar.forEach { tiket ->
            val item = JSONObject().apply {
                put("id", tiket.id)
                put("nominal", tiket.nominal)
                put("tanggal", tiket.tanggal)
                put("status", tiket.status)
                put("saldoDitambahkan", tiket.saldoDitambahkan)
            }

            array.put(item)
        }

        preferences(context)
            .edit()
            .putString(KEY_TIKET, array.toString())
            .apply()
    }

    // ==========================================
    // PENUKARAN POIN
    // ==========================================

    @Synchronized
    fun prosesTukarPoin(
        context: Context,
        poinDitukar: Int
    ): Boolean {

        if (
            poinDitukar < 100 ||
            poinDitukar > 1000 ||
            poinDitukar % 100 != 0
        ) {
            return false
        }

        val pref = preferences(context)

        val poinSekarang = pref.getInt(KEY_POIN, 0)
        val saldoSekarang = pref.getLong(KEY_SALDO, 0L)

        if (poinSekarang < poinDitukar) {
            return false
        }

        // 1 poin = Rp100.
        val saldoDidapat = poinDitukar.toLong() * 100L

        if (saldoSekarang > Long.MAX_VALUE - saldoDidapat) {
            return false
        }

        val poinSisa = poinSekarang - poinDitukar
        val saldoBaru = saldoSekarang + saldoDidapat
        val waktuSekarang = System.currentTimeMillis()

        val riwayat = RiwayatTukarPoin(
            id = waktuSekarang,
            tanggal = waktuSekarang,
            poinDitukar = poinDitukar,
            saldoDidapat = saldoDidapat,
            poinAwal = poinSekarang,
            poinAkhir = poinSisa,
            saldoAwal = saldoSekarang,
            saldoAkhir = saldoBaru
        )

        val daftarRiwayat = ambilRiwayatTukarPoin(context)
        daftarRiwayat.add(0, riwayat)

        val array = JSONArray()

        daftarRiwayat.forEach { item ->
            val objek = JSONObject().apply {
                put("id", item.id)
                put("tanggal", item.tanggal)
                put("poinDitukar", item.poinDitukar)
                put("saldoDidapat", item.saldoDidapat)
                put("poinAwal", item.poinAwal)
                put("poinAkhir", item.poinAkhir)
                put("saldoAwal", item.saldoAwal)
                put("saldoAkhir", item.saldoAkhir)
            }

            array.put(objek)
        }

        return pref.edit()
            .putInt(KEY_POIN, poinSisa)
            .putLong(KEY_SALDO, saldoBaru)
            .putString(KEY_HISTORY_TUKAR_POIN, array.toString())
            .commit()
    }

    // ==========================================
    // MEMBUAT TIKET TAMBAH STOK
    // ==========================================

    @Synchronized
    fun buatTiket(
        context: Context,
        nominal: Long
    ): TiketStok {

        val waktuSekarang = System.currentTimeMillis()

        val tiket = TiketStok(
            id = waktuSekarang,
            nominal = nominal,
            tanggal = waktuSekarang,
            status = "Open",
            saldoDitambahkan = false
        )

        val daftar = ambilDaftarTiket(context)
        daftar.add(0, tiket)

        simpanDaftarTiket(context, daftar)

        MessengerManager.tambahPesan(
            context = context,
            isiPesan = "TIKET.$nominal",
            pengirim = "USER",
            idKhusus = "tiket_${tiket.id}_user"
        )

        val instruksi = """
            Terima kasih telah melakukan permintaan tambah stok DigiPay.

            Nomor Tiket: ${tiket.id}
            Nominal: Rp ${formatRupiah().format(nominal)}
            Status: OPEN

            Silakan lakukan transfer sesuai nominal tiket ke salah satu rekening berikut:

            BCA: 8269011206
            Mandiri: 1380022928456
            BNI: 1787129329
            BRI: 061201000412561
            BSI: 7241429223

            Atas Nama: PT DIGIPAY PAYMENT

            Mohon transfer sesuai nominal yang tertera pada tiket.

            Catatan: Informasi rekening dan proses transaksi ini merupakan simulasi untuk demonstrasi aplikasi DigiPay, bukan transaksi perbankan sungguhan.
        """.trimIndent()

        MessengerManager.tambahPesan(
            context = context,
            isiPesan = instruksi,
            pengirim = "APP",
            idKhusus = "tiket_${tiket.id}_instruksi"
        )

        return tiket
    }

    // ==========================================
    // MEMPERBARUI TIKET
    // ==========================================

    fun perbaruiTiket(
        context: Context,
        tiketBaru: TiketStok
    ) {
        val daftar = ambilDaftarTiket(context)

        val index = daftar.indexOfFirst {
            it.id == tiketBaru.id
        }

        if (index != -1) {
            daftar[index] = tiketBaru
            simpanDaftarTiket(context, daftar)
        }
    }

    // ==========================================
    // MEMPROSES TIKET BERHASIL
    // ==========================================

    @Synchronized
    fun prosesTiketBerhasil(context: Context) {

        val daftar = ambilDaftarTiket(context)
        val daftarMutasi = ambilRiwayatMutasi(context)
        val sekarang = System.currentTimeMillis()

        daftar.forEachIndexed { index, tiket ->

            val sudah20Detik =
                sekarang - tiket.tanggal >= 20_000L

            if (tiket.status == "Open" && sudah20Detik) {

                var saldoSudahDitambahkan =
                    tiket.saldoDitambahkan

                val saldoSebelum = ambilSaldo(context)

                if (!saldoSudahDitambahkan) {

                    if (saldoSebelum > Long.MAX_VALUE - tiket.nominal) {
                        return@forEachIndexed
                    }

                    val saldoSesudah =
                        saldoSebelum + tiket.nominal

                    simpanSaldo(
                        context,
                        saldoSesudah
                    )

                    saldoSudahDitambahkan = true

                    if (daftarMutasi.none { it.id == tiket.id }) {

                        val mutasi = RiwayatMutasi(
                            id = tiket.id,
                            keterangan = "Tiket Deposit Stok",
                            tanggal = sekarang,
                            jumlah = tiket.nominal,
                            stokAwal = saldoSebelum,
                            stokAkhir = saldoSesudah
                        )

                        daftarMutasi.add(mutasi)
                    }
                }

                daftar[index] = tiket.copy(
                    status = "Berhasil",
                    saldoDitambahkan = saldoSudahDitambahkan
                )

                val saldoSesudah = ambilSaldo(context)

                val formatTanggal = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm:ss",
                    Locale("id", "ID")
                )

                val pesanBerhasil = """
                    TRANSAKSI BERHASIL

                    Permintaan tambah stok kamu telah berhasil diproses.

                    Nomor Tiket: ${tiket.id}
                    Nominal: Rp ${formatRupiah().format(tiket.nominal)}
                    Status: BERHASIL

                    Saldo sebelum: Rp ${formatRupiah().format(saldoSebelum)}
                    Saldo sekarang: Rp ${formatRupiah().format(saldoSesudah)}

                    Tanggal: ${formatTanggal.format(Date(sekarang))}

                    Terima kasih telah menggunakan DigiPay.
                """.trimIndent()

                MessengerManager.tambahPesan(
                    context = context,
                    isiPesan = pesanBerhasil,
                    pengirim = "APP",
                    idKhusus = "tiket_${tiket.id}_berhasil"
                )
            }
        }

        simpanDaftarTiket(context, daftar)
        simpanRiwayatMutasi(context, daftarMutasi)
    }

    // ==========================================
    // PROSES PEMBELIAN PRODUK
    // ==========================================

    @Synchronized
    fun prosesPembelian(
        context: Context,
        namaOperator: String,
        namaProduk: String,
        nomorTujuan: String,
        harga: Long
    ): Boolean {

        if (harga <= 0L) return false

        val saldoSebelum = ambilSaldo(context)

        if (saldoSebelum < harga) {
            return false
        }

        val saldoSesudah = saldoSebelum - harga
        val waktuSekarang = System.currentTimeMillis()

        // Kurangi saldo.
        simpanSaldo(context, saldoSesudah)

        // Tambahkan satu poin karena pembelian berhasil.
        tambahPoin(context)

        // Simpan riwayat pembelian.
        val riwayat = RiwayatTransaksi(
            id = waktuSekarang,
            namaOperator = namaOperator,
            namaProduk = namaProduk,
            nomorTujuan = nomorTujuan,
            harga = harga,
            stokAwal = saldoSebelum,
            stokAkhir = saldoSesudah,
            tanggal = waktuSekarang,
            status = "Transaksi Sukses",
            hargaJual = harga + 2000L
        )

        val daftarRiwayat = ambilRiwayatTransaksi(context)
        daftarRiwayat.add(0, riwayat)

        simpanRiwayatTransaksi(context, daftarRiwayat)

        val formatWaktu = SimpleDateFormat(
            "dd/MM/yy HH:mm",
            Locale("id", "ID")
        )

        val jenisTransaksi = when {

            namaOperator.equals("PLN", ignoreCase = true) ||
                    namaProduk.contains("token pln", ignoreCase = true) -> {
                "Pembelian Token PLN Sukses."
            }

            namaOperator.equals("PDAM", ignoreCase = true) ||
                    namaProduk.contains("tagihan pdam", ignoreCase = true) -> {
                "Pembayaran Tagihan PDAM Berhasil."
            }

            namaProduk.contains("telepon", ignoreCase = true) ||
                    namaProduk.contains("sms", ignoreCase = true) -> {
                "Pembelian Paket Telepon & SMS $namaOperator Sukses."
            }

            namaProduk.contains("pulsa", ignoreCase = true) -> {
                "Pengisian Pulsa $namaOperator Sukses."
            }

            namaProduk.contains("topup", ignoreCase = true) ||
                    namaProduk.contains("top up", ignoreCase = true) -> {
                "Top Up $namaOperator Berhasil."
            }

            else -> {
                "Pembelian Paket Data $namaOperator Sukses."
            }
        }

        val pesanPembelian = """
            $jenisTransaksi

            Nama Operator/Game: $namaOperator
            Nomor Tujuan / ID Pelanggan: $nomorTujuan
            Nama Produk: $namaProduk
            Harga Produk: Rp ${formatRupiah().format(harga)}

            Stok sebelum: Rp ${formatRupiah().format(saldoSebelum)}
            Pengurangan: Rp ${formatRupiah().format(harga)}
            Stok sekarang: Rp ${formatRupiah().format(saldoSesudah)}

            Waktu Transaksi: ${formatWaktu.format(Date(waktuSekarang))}

            Catatan: Transaksi ini merupakan simulasi aplikasi DigiPay.
        """.trimIndent()

        MessengerManager.tambahPesan(
            context = context,
            isiPesan = pesanPembelian,
            pengirim = "APP",
            idKhusus = "pembelian_$waktuSekarang"
        )

        return true
    }

    // ==========================================
    // PROSES PENARIKAN STOK
    // ==========================================

    @Synchronized
    fun prosesPenarikan(
        context: Context,
        namaBank: String,
        nomorRekening: String,
        nominal: Long
    ): Boolean {

        if (nominal < 10000L || nominal > 2000000L) {
            return false
        }

        val saldoSebelum = ambilSaldo(context)

        if (saldoSebelum < nominal) {
            return false
        }

        val saldoSesudah = saldoSebelum - nominal

        simpanSaldo(context, saldoSesudah)

        val formatWaktu = SimpleDateFormat(
            "dd/MM/yy HH:mm",
            Locale("id", "ID")
        )

        val waktuSekarang = System.currentTimeMillis()

        val rekeningAman = if (nomorRekening.length > 4) {
            "*".repeat(nomorRekening.length - 4) +
                    nomorRekening.takeLast(4)
        } else {
            nomorRekening
        }

        val pesanPenarikan = """
            PENARIKAN STOK BERHASIL

            Permintaan penarikan stok DigiPay telah diproses.

            Bank Tujuan: $namaBank
            Nomor Rekening: $rekeningAman
            Nominal Penarikan: Rp ${formatRupiah().format(nominal)}

            Saldo sebelum: Rp ${formatRupiah().format(saldoSebelum)}
            Saldo sekarang: Rp ${formatRupiah().format(saldoSesudah)}

            Tanggal: ${formatWaktu.format(Date(waktuSekarang))}

            Catatan: Transaksi ini merupakan simulasi aplikasi DigiPay.
        """.trimIndent()

        MessengerManager.tambahPesan(
            context = context,
            isiPesan = pesanPenarikan,
            pengirim = "APP",
            idKhusus = "penarikan_$waktuSekarang"
        )

        return true
    }

    fun simpanHargaJual(
        context: Context,
        idTransaksi: Long,
        hargaJual: Long
    ) {
        val daftarRiwayat = ambilRiwayatTransaksi(context).toMutableList()

        val posisi = daftarRiwayat.indexOfFirst {
            it.id == idTransaksi
        }

        if (posisi != -1) {
            daftarRiwayat[posisi] = daftarRiwayat[posisi].copy(
                hargaJual = hargaJual
            )

            simpanRiwayatTransaksi(
                context,
                daftarRiwayat
            )
        }
    }

}
