
package com.example.digipay

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.view.View
import android.view.Gravity
import android.widget.TextView
import android.widget.PopupMenu
import android.widget.Toast
import android.app.ProgressDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.auth.FirebaseAuth

class DashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var mainViewPager: ViewPager2

    private lateinit var tabTransaksi: TextView
    private lateinit var tabAgen: TextView
    private lateinit var tabPanduan: TextView

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // VIEW PAGER UTAMA
        mainViewPager = findViewById(R.id.mainViewPager)
        mainViewPager.adapter = DashboardPagerAdapter(this)
        mainViewPager.offscreenPageLimit = 2


        // TAB MENU ATAS
        tabTransaksi = findViewById(R.id.tabTransaksi)
        tabAgen = findViewById(R.id.tabAgen)
        tabPanduan = findViewById(R.id.tabPanduan)

        setupTabNavigation()

        // DRAWER
        drawerLayout = findViewById(R.id.drawerLayout)

        val btnMenu = findViewById<View>(R.id.btnMenu)

        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(Gravity.START)
        }

        setupDrawerMenu()

        // NAVIGASI BAWAH
        setupBottomNavigation()

        // MENU TITIK TIGA
        setupPopupMenu()

        // TOMBOL REFRESH
        setupRefreshButton()
    }

    // NAVIGASI TAB ATAS
    private fun setupTabNavigation() {

        tabTransaksi.setOnClickListener {
            mainViewPager.currentItem = 0
        }

        tabAgen.setOnClickListener {
            mainViewPager.currentItem = 1
        }

        tabPanduan.setOnClickListener {
            mainViewPager.currentItem = 2
        }

        // SAAT HALAMAN DIGESER
        mainViewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {

                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)

                    updateTabSelected(position)
                }
            }
        )

        // TAB PERTAMA AKTIF SAAT APLIKASI DIBUKA
        updateTabSelected(0)
    }

    // MENGUBAH TAMPILAN TAB AKTIF
    private fun updateTabSelected(position: Int) {

        val daftarTab = listOf(
            tabTransaksi,
            tabAgen,
            tabPanduan
        )

        daftarTab.forEachIndexed { index, tab ->

            if (index == position) {

                tab.setBackgroundResource(R.color.warna_primary)
                tab.setTextColor(android.graphics.Color.WHITE)

            } else {

                tab.setBackgroundResource(R.color.warna_kartu)
                tab.setTextColor(
                    getColor(R.color.warna_teks)
                )
            }
        }
    }

    // LOGOUT
    private fun logoutDigiPay() {

        FirebaseAuth.getInstance().signOut()

        val intent = Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
    }

    // EXIT
    private fun exitDigiPay() {
        finishAffinity()
    }

    // MENU TITIK TIGA
    private fun setupPopupMenu() {

        val btnMore = findViewById<View>(R.id.btnMore)

        btnMore.setOnClickListener {

            val popupMenu = PopupMenu(this, btnMore)

            popupMenu.menu.add(0, 1, 0, "Logout")
            popupMenu.menu.add(0, 2, 1, "Exit")

            popupMenu.setOnMenuItemClickListener { item ->

                when (item.itemId) {

                    1 -> {
                        logoutDigiPay()
                        true
                    }

                    2 -> {
                        exitDigiPay()
                        true
                    }

                    else -> false
                }
            }

            popupMenu.show()
        }
    }

    // MENU DRAWER
    private fun setupDrawerMenu() {

        // KUNJUNGI WEBSITE
        val btnWebsite = findViewById<View>(R.id.itemWebsite)

        btnWebsite.setOnClickListener {

            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://mypulsa.co.id/")
            )

            val chooser = Intent.createChooser(
                webIntent,
                "Buka website menggunakan"
            )

            startActivity(chooser)
        }

        // PENGATURAN
        val btnPengaturan = findViewById<View>(R.id.itemPengaturan)

        btnPengaturan.setOnClickListener {

            drawerLayout.closeDrawer(Gravity.START)

            val intent = Intent(
                this,
                PengaturanActivity::class.java
            )

            startActivity(intent)
        }

        // PRIVACY POLICY
        val btnPrivacy = findViewById<View>(R.id.itemPrivacy)

        btnPrivacy.setOnClickListener {

            drawerLayout.closeDrawer(Gravity.START)

            val intent = Intent(
                this,
                PrivacyPolicyActivity::class.java
            )

            startActivity(intent)
        }

        // LOGOUT
        val btnLogout = findViewById<View>(R.id.itemLogout)

        btnLogout.setOnClickListener {
            logoutDigiPay()
        }

        // EXIT
        val btnExit = findViewById<View>(R.id.itemExit)

        btnExit.setOnClickListener {
            exitDigiPay()
        }
    }

    // NAVIGASI BAWAH
    private fun setupBottomNavigation() {

        // INFO AKUN
        val navInfoAkun = findViewById<View>(R.id.navInfoAkun)

        navInfoAkun.setOnClickListener {

            val intent = Intent(
                this,
                InfoAkunActivity::class.java
            )

            val namaPengguna =
                FirebaseAuth.getInstance().currentUser?.displayName
                    ?.takeIf { it.isNotBlank() }
                    ?: getIntent().getStringExtra("nama_pengguna")
                    ?: "Pengguna DigiPay"

            intent.putExtra(
                "nama_pengguna",
                namaPengguna
            )

            startActivity(intent)
        }

        // MESSENGER
        val navMessenger = findViewById<View>(R.id.navMessenger)

        navMessenger.setOnClickListener {

            val intent = Intent(
                this,
                MessengerActivity::class.java
            )

            startActivity(intent)
        }

        // DIGIPAY - WHATSAPP CUSTOMER SERVICE
        val navDigiPay = findViewById<View>(R.id.navDigiPay)

        navDigiPay.setOnClickListener {

            val nomorCS = "6283898695753"

            val pesan =
                "Halo Customer Service DigiPay, saya membutuhkan bantuan."

            val url = Uri.parse(
                "https://wa.me/$nomorCS?text=${Uri.encode(pesan)}"
            )

            val intentWhatsApp = Intent(
                Intent.ACTION_VIEW,
                url
            )

            intentWhatsApp.setPackage("com.whatsapp")

            try {

                startActivity(intentWhatsApp)

            } catch (e: android.content.ActivityNotFoundException) {

                Toast.makeText(
                    this,
                    "Aplikasi WhatsApp belum terpasang.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // HISTORY TRANSAKSI
        val navHistory = findViewById<View>(R.id.navHistory)

        navHistory.setOnClickListener {

            val intent = Intent(
                this,
                HistoryActivity::class.java
            )

            startActivity(intent)
        }

        // CEK MUTASI
        val navMutasi = findViewById<View>(R.id.navMutasi)

        navMutasi.setOnClickListener {

            val intent = Intent(
                this,
                MutasiActivity::class.java
            )

            startActivity(intent)
        }
    }

    // TOMBOL REFRESH
    private fun setupRefreshButton() {

        val btnRefresh = findViewById<View>(R.id.btnRefresh)

        btnRefresh.setOnClickListener {

            val progressDialog = ProgressDialog(this)

            progressDialog.setMessage("Menghubungkan ke server...")
            progressDialog.setCancelable(false)
            progressDialog.show()

            handler.postDelayed({

                if (isInternetAvailable()) {

                    progressDialog.dismiss()

                    Toast.makeText(
                        this,
                        "Koneksi internet tersedia. Memuat ulang dashboard...",
                        Toast.LENGTH_SHORT
                    ).show()

                    recreate()

                } else {

                    progressDialog.dismiss()

                    Toast.makeText(
                        this,
                        "Tidak ada koneksi internet. Periksa jaringan Anda.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            }, 1500)
        }
    }

    // CEK KONEKSI INTERNET
    private fun isInternetAvailable(): Boolean {

        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE)
                    as ConnectivityManager

        val network = connectivityManager.activeNetwork
            ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) && capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
