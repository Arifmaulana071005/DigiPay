
package com.example.digipay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class MenuAgenFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_menu_agen,
            container,
            false
        )

        // WHATSAPP CS
        view.findViewById<View>(R.id.menuWhatsappCs).setOnClickListener {

            val nomorCS = "6283898695753"
            val pesan = "Halo Customer Service DigiPay, saya membutuhkan bantuan."

            val url = Uri.parse(
                "https://wa.me/$nomorCS?text=${Uri.encode(pesan)}"
            )

            startActivity(Intent(Intent.ACTION_VIEW, url))
        }

        // INFO AKUN
        view.findViewById<View>(R.id.menuInfoAkun).setOnClickListener {
            startActivity(
                Intent(requireContext(), InfoAkunActivity::class.java)
            )
        }

        // HISTORY TRANSAKSI
        view.findViewById<View>(R.id.menuHistoryTransaksi).setOnClickListener {
            startActivity(
                Intent(requireContext(), HistoryActivity::class.java)
            )
        }

        // HISTORY PIUTANG
        view.findViewById<View>(R.id.menuHistoryPiutang).setOnClickListener {
            startActivity(
                Intent(requireContext(), HistoryPiutangActivity::class.java)
            )
        }

        // WEBSITE
        view.findViewById<View>(R.id.menuWebsite).setOnClickListener {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://mypulsa.co.id/")
            )

            startActivity(intent)
        }

        // REKAP PENJUALAN
        view.findViewById<View>(R.id.menuRekapPenjualan).setOnClickListener {
            startActivity(
                Intent(requireContext(), RekapPenjualanActivity::class.java)
            )
        }

        // PESAN
        view.findViewById<View>(R.id.menuPesan).setOnClickListener {
            startActivity(
                Intent(requireContext(), MessengerActivity::class.java)
            )
        }

        // HISTORY TAMBAH SALDO
        view.findViewById<View>(R.id.menuHistoryTambahSaldo).setOnClickListener {
            startActivity(
                Intent(requireContext(), MutasiActivity::class.java)
            )
        }

        // HISTORY TUKAR POIN
        view.findViewById<View>(R.id.menuHistoryTukarPoin).setOnClickListener {
            startActivity(
                Intent(requireContext(), HistoryTukarPoinActivity::class.java)
            )
        }

        return view
    }
}
