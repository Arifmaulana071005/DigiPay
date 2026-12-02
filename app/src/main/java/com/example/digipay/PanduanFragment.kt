
package com.example.digipay

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class PanduanFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_panduan,
            container,
            false
        )

        val daftarMenu = listOf(
            R.id.menuPanduanMemulai to "Memulai Aplikasi",
            R.id.menuPanduanStok to "Mengelola Stok",
            R.id.menuPanduanTransaksi to "Melakukan Transaksi",
            R.id.menuPanduanTarik to "Tarik Stok",
            R.id.menuPanduanRiwayat to "Riwayat Transaksi",
            R.id.menuPanduanPiutang to "Mengelola Piutang",
            R.id.menuPanduanMutasi to "Cek Mutasi",
            R.id.menuPanduanPengaturan to "Pengaturan dan Bantuan"
        )

        daftarMenu.forEach { (idMenu, judul) ->

            view.findViewById<TextView>(idMenu).setOnClickListener {

                val intent = Intent(
                    requireContext(),
                    DetailPanduanActivity::class.java
                )

                intent.putExtra("JUDUL_PANDUAN", judul)

                startActivity(intent)
            }
        }

        return view
    }
}
