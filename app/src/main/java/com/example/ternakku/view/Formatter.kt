package com.example.ternakku.view

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val localeId = Locale("id", "ID")
private val zonaUtc = TimeZone.getTimeZone("UTC")

private fun parseTanggal(isoDate: String) =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = zonaUtc
        isLenient = false
    }.parse(isoDate)

fun formatRupiah(value: Int): String {
    val format = NumberFormat.getCurrencyInstance(localeId)
    format.maximumFractionDigits = 0
    return format.format(value)
}

fun formatTanggal(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    return try {
        val tanggal = parseTanggal(isoDate) ?: return isoDate
        SimpleDateFormat("d MMMM yyyy", localeId).apply { timeZone = zonaUtc }.format(tanggal)
    } catch (e: Exception) {
        isoDate
    }
}

fun formatTimestamp(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val polaMasuk = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
    for (pola in polaMasuk) {
        try {
            val waktu = SimpleDateFormat(pola, Locale.US).apply { timeZone = zonaUtc }.parse(iso)
            if (waktu != null) {
                return SimpleDateFormat("d MMM yyyy, HH:mm", localeId).format(waktu)
            }
        } catch (e: Exception) {
            // coba pola berikutnya
        }
    }
    return iso
}

fun hitungUmur(isoDate: String?): String? {
    if (isoDate.isNullOrBlank()) return null
    return try {
        val lahir = Calendar.getInstance(zonaUtc).apply { time = parseTanggal(isoDate) ?: return null }
        val hariIni = Calendar.getInstance(zonaUtc)
        if (lahir.after(hariIni)) return null

        var bulanTotal = (hariIni.get(Calendar.YEAR) - lahir.get(Calendar.YEAR)) * 12 +
                (hariIni.get(Calendar.MONTH) - lahir.get(Calendar.MONTH))
        if (hariIni.get(Calendar.DAY_OF_MONTH) < lahir.get(Calendar.DAY_OF_MONTH)) bulanTotal -= 1

        val tahun = bulanTotal / 12
        val bulan = bulanTotal % 12
        when {
            tahun > 0 && bulan > 0 -> "$tahun tahun $bulan bulan"
            tahun > 0 -> "$tahun tahun"
            bulan > 0 -> "$bulan bulan"
            else -> {
                val hari = (hariIni.timeInMillis - lahir.timeInMillis) / (24L * 60 * 60 * 1000)
                "$hari hari"
            }
        }
    } catch (e: Exception) {
        null
    }
}

fun millisToIsoDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zonaUtc }.format(millis)

fun isoDateToMillis(isoDate: String): Long? = try {
    parseTanggal(isoDate)?.time
} catch (e: Exception) {
    null
}