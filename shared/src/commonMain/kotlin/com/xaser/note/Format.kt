package com.xaser.note

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Tarih ve sayı biçimleri (SimpleDateFormat / String.format yerine, Android ve iOS'ta aynı).
 * Türkçe arayüzde ondalık ayıracı virgül, binlik ayıracı noktadır.
 */
object Fmt {
    private val monthsTr = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
    private val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    private val daysTr = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    private val daysEn = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private val daysShortTr = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    private fun pad(n: Int, w: Int = 2) = n.toString().padStart(w, '0')

    /**
     * Desteklenen kalıplar: yyyy, MMMM, MMM, MM, M, dd, d, EEEE, EEE, HH, mm.
     * [english] null ise uygulama dili kullanılır.
     */
    fun date(t: Long, pattern: String, english: Boolean? = null): String {
        val en = english ?: Lang.isEnglish
        val d = Dates.local(t)
        val month = d.month.ordinal // 0..11
        val dow = d.dayOfWeek.ordinal // 0 = Pazartesi
        val sb = StringBuilder()
        var i = 0
        while (i < pattern.length) {
            val c = pattern[i]
            var n = 1
            while (i + n < pattern.length && pattern[i + n] == c) n++
            when (c) {
                'y' -> sb.append(if (n == 2) pad(d.year % 100) else d.year.toString())
                'M' -> sb.append(when {
                    n >= 4 -> (if (en) monthsEn else monthsTr)[month]
                    n == 3 -> (if (en) monthsEn[month].take(3) else monthsTr[month].take(3))
                    n == 2 -> pad(month + 1)
                    else -> (month + 1).toString()
                })
                'd' -> sb.append(if (n >= 2) pad(d.day) else d.day.toString())
                'E' -> sb.append(if (n >= 4) (if (en) daysEn else daysTr)[dow] else if (en) daysEn[dow].take(3) else daysShortTr[dow])
                'H' -> sb.append(pad(d.hour))
                'm' -> sb.append(pad(d.minute))
                else -> sb.append(c.toString().repeat(n))
            }
            i += n
        }
        return sb.toString()
    }

    /** [digits] basamaklı ondalık sayı; tr=true ise virgül ayıraç */
    fun dec(v: Double, digits: Int, tr: Boolean = !Lang.isEnglish): String {
        if (v.isNaN()) return "NaN"
        var m = 1L; repeat(digits) { m *= 10 }
        val neg = v < 0
        val scaled = (abs(v) * m).roundToLong()
        val whole = scaled / m
        val frac = scaled % m
        val s = if (digits == 0) whole.toString() else whole.toString() + (if (tr) "," else ".") + frac.toString().padStart(digits, '0')
        return if (neg && scaled != 0L) "-$s" else s
    }

    /** Tam sayıysa ondalıksız, değilse 2 basamak (net gösterimi) */
    fun net(v: Double, tr: Boolean = !Lang.isEnglish): String =
        if (abs(v - kotlin.math.round(v)) < 0.001) kotlin.math.round(v).toLong().toString() else dec(v, 2, tr)

    /** Binlik ayraçlı tam sayı (tr: 12.345, en: 12,345) */
    fun thousands(n: Long, tr: Boolean = true): String {
        val s = abs(n).toString().reversed().chunked(3).joinToString(if (tr) "." else ",").reversed()
        return if (n < 0) "-$s" else s
    }

    fun pad2(n: Long) = n.toString().padStart(2, '0')
}
