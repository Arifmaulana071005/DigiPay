
package com.example.digipay

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class PesanMessenger(
    val id: String,
    val isiPesan: String,
    val pengirim: String,
    val waktu: Long
)

object MessengerManager {

    private const val NAMA_PREF = "digipay_messenger"
    private const val KEY_PESAN = "daftar_pesan"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            NAMA_PREF,
            Context.MODE_PRIVATE
        )

    @Synchronized
    fun ambilSemuaPesan(
        context: Context
    ): MutableList<PesanMessenger> {

        val daftarPesan = mutableListOf<PesanMessenger>()

        val jsonString = preferences(context)
            .getString(KEY_PESAN, "[]") ?: "[]"

        try {
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                val objek = jsonArray.getJSONObject(i)

                daftarPesan.add(
                    PesanMessenger(
                        id = objek.getString("id"),
                        isiPesan = objek.getString("isiPesan"),
                        pengirim = objek.getString("pengirim"),
                        waktu = objek.getLong("waktu")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return daftarPesan.sortedBy { it.waktu }.toMutableList()
    }

    private fun simpanSemuaPesan(
        context: Context,
        daftarPesan: List<PesanMessenger>
    ) {
        val jsonArray = JSONArray()

        daftarPesan.sortedBy { it.waktu }.forEach { pesan ->
            val objek = JSONObject().apply {
                put("id", pesan.id)
                put("isiPesan", pesan.isiPesan)
                put("pengirim", pesan.pengirim)
                put("waktu", pesan.waktu)
            }

            jsonArray.put(objek)
        }

        preferences(context)
            .edit()
            .putString(KEY_PESAN, jsonArray.toString())
            .commit()
    }

    @Synchronized
    fun tambahPesan(
        context: Context,
        isiPesan: String,
        pengirim: String,
        idKhusus: String? = null
    ) {
        if (isiPesan.isBlank()) return

        val daftarPesan = ambilSemuaPesan(context)

        val idPesan = idKhusus
            ?: UUID.randomUUID().toString()

        if (daftarPesan.any { it.id == idPesan }) {
            return
        }

        val pesanBaru = PesanMessenger(
            id = idPesan,
            isiPesan = isiPesan,
            pengirim = pengirim,
            waktu = System.currentTimeMillis()
        )

        daftarPesan.add(pesanBaru)

        simpanSemuaPesan(
            context,
            daftarPesan
        )
    }
}
