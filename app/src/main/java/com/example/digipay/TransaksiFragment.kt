
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

class TransaksiFragment : Fragment() {

    private lateinit var bannerViewPager: ViewPager2
    private lateinit var btnLihatSaldo: TextView
    private lateinit var tvJumlahKoin: TextView

    private var saldoDitampilkan = false

    private val handler = Handler(Looper.getMainLooper())

    private val bannerRunnable = object : Runnable {
        override fun run() {

            if (!isAdded || !::bannerViewPager.isInitialized) {
                return
            }

            val jumlahBanner = bannerViewPager.adapter?.itemCount ?: 0

            if (jumlahBanner > 1) {
                val halamanBerikutnya =
                    (bannerViewPager.currentItem + 1) % jumlahBanner

                bannerViewPager.currentItem = halamanBerikutnya
            }

            handler.postDelayed(this, 3000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_transaksi,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // SALDO DIGIPAY
        btnLihatSaldo = view.findViewById(R.id.btnLihatSaldo)

        tampilkanSaldoDashboard()

        btnLihatSaldo.setOnClickListener {
            saldoDitampilkan = !saldoDitampilkan
            tampilkanSaldoDashboard()
        }

        // POIN DIGIPAY
        tvJumlahKoin = view.findViewById(R.id.tvJumlahKoin)

        tampilkanPoinDashboard()

        // TOMBOL TUKAR POIN
        view.findViewById<View>(R.id.btnTukarKoin)
            .setOnClickListener {

                val intent = Intent(
                    requireContext(),
                    TukarKoinActivity::class.java
                )

                startActivity(intent)
            }

        // TOMBOL TAMBAH STOK
        view.findViewById<View>(R.id.btnTambahStok)
            .setOnClickListener {

                val intent = Intent(
                    requireContext(),
                    TambahStokActivity::class.java
                )

                startActivity(intent)
            }

        // TOMBOL PAKET DATA
        view.findViewById<View>(R.id.item_menu_data)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), PaketDataActivity::class.java)
                )
            }

        // TOMBOL PULSA
        view.findViewById<View>(R.id.item_menu_pulsa)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), PulsaActivity::class.java)
                )
            }

        // TOMBOL TELEPON DAN SMS
        view.findViewById<View>(R.id.item_menu_telpon)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), TelponSmsActivity::class.java)
                )
            }

        // TOMBOL E-WALLET
        view.findViewById<View>(R.id.item_menu_ewallet)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), EwalletActivity::class.java)
                )
            }

        // TOMBOL TARIK STOK
        view.findViewById<View>(R.id.item_menu_tarik)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), TarikStokActivity::class.java)
                )
            }

        // TOMBOL GAME
        view.findViewById<View>(R.id.item_menu_game)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), GameActivity::class.java)
                )
            }

        // TOMBOL PLN
        view.findViewById<View>(R.id.item_menu_token)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), ProdukPlnActivity::class.java)
                )
            }

        // TOMBOL PDAM
        view.findViewById<View>(R.id.item_menu_pdam)
            .setOnClickListener {

                startActivity(
                    Intent(requireContext(), ProdukPdamActivity::class.java)
                )
            }

        // UCAPAN SELAMAT DATANG
        tampilkanUcapan(view)

        // BANNER PROMO
        setupBanner(view)
    }

    // MENAMPILKAN DAN MENYEMBUNYIKAN SALDO
    private fun tampilkanSaldoDashboard() {

        if (!::btnLihatSaldo.isInitialized || !isAdded) {
            return
        }

        val saldo = StokManager.ambilSaldo(requireContext())

        val formatRupiah =
            NumberFormat.getNumberInstance(Locale("in", "ID"))

        if (saldoDitampilkan) {

            btnLihatSaldo.text =
                "Rp ${formatRupiah.format(saldo)}"

            btnLihatSaldo.setCompoundDrawablesWithIntrinsicBounds(
                0,
                0,
                R.drawable.ic_visibility,
                0
            )

        } else {

            btnLihatSaldo.text = "******"

            btnLihatSaldo.setCompoundDrawablesWithIntrinsicBounds(
                0,
                0,
                R.drawable.ic_visibility_off,
                0
            )
        }

        btnLihatSaldo.compoundDrawablePadding =
            (8 * resources.displayMetrics.density).toInt()
    }

    // MENAMPILKAN JUMLAH POIN
    private fun tampilkanPoinDashboard() {

        if (!::tvJumlahKoin.isInitialized || !isAdded) {
            return
        }

        val jumlahPoin = StokManager.ambilPoin(requireContext())

        tvJumlahKoin.text = "🪙 $jumlahPoin"
    }

    // UCAPAN SELAMAT DATANG
    private fun tampilkanUcapan(view: View) {

        val ucapan = view.findViewById<TextView>(R.id.tvUcapan)

        val nama = FirebaseAuth.getInstance().currentUser?.displayName
            ?.takeIf { it.isNotBlank() }
            ?: requireActivity().intent.getStringExtra("nama_pengguna")
                ?.takeIf { it.isNotBlank() }
            ?: "Pengguna DigiPay"

        ucapan.text =
            "Halo, $nama! Selamat datang di aplikasi DigiPay. Nikmati kemudahan transaksi bersama DigiPay."

        ucapan.isSingleLine = true
        ucapan.ellipsize = TextUtils.TruncateAt.MARQUEE
        ucapan.marqueeRepeatLimit = -1

        ucapan.post {
            ucapan.requestFocus()
            ucapan.isSelected = true
        }
    }

    // BANNER PROMO
    private fun setupBanner(view: View) {

        bannerViewPager = view.findViewById(R.id.bannerViewPager)

        val daftarBanner = listOf(

            BannerItem(
                "SELAMAT DATANG DI DIGIPAY",
                "Nikmati kemudahan transaksi dalam satu aplikasi.",
                "CEPAT • MUDAH • AMAN",
                R.drawable.bg_banner_biru
            ),

            BannerItem(
                "PROMO MENARIK DIGIPAY",
                "Dapatkan kemudahan transaksi pulsa dan paket data.",
                "HARGA TERBAIK UNTUK ANDA",
                R.drawable.bg_banner_oranye
            ),

            BannerItem(
                "LAYANAN DIGITAL LENGKAP",
                "Isi pulsa, token listrik, e-wallet, dan lainnya.",
                "SEMUA ADA DI DIGIPAY",
                R.drawable.bg_banner_ungu
            )
        )

        bannerViewPager.adapter = BannerAdapter(daftarBanner)

// Mengatur agar geseran banner tidak mengganggu halaman utama
        bannerViewPager.setOnTouchListener { _, event ->

            when (event.actionMasked) {

                android.view.MotionEvent.ACTION_DOWN,
                android.view.MotionEvent.ACTION_MOVE -> {
                    bannerViewPager.parent
                        ?.requestDisallowInterceptTouchEvent(true)
                }

                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    bannerViewPager.parent
                        ?.requestDisallowInterceptTouchEvent(false)
                }
            }

            false
        }
    }

    // MEMPERBARUI SALDO DAN POIN
    override fun onResume() {
        super.onResume()

        tampilkanSaldoDashboard()
        tampilkanPoinDashboard()

        handler.removeCallbacks(bannerRunnable)

        if (::bannerViewPager.isInitialized) {
            handler.postDelayed(bannerRunnable, 3000)
        }
    }

    // MENGHENTIKAN BANNER SAAT HALAMAN TIDAK AKTIF
    override fun onPause() {
        handler.removeCallbacks(bannerRunnable)
        super.onPause()
    }

    override fun onDestroyView() {
        handler.removeCallbacks(bannerRunnable)

        if (::bannerViewPager.isInitialized) {
            bannerViewPager.adapter = null
        }

        super.onDestroyView()
    }
}
