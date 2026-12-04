package com.xaser.note

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** Cihaz saat dilimine göre tarih yardımcıları (Calendar yerine, Android ve iOS'ta aynı) */
object Dates {
    private val tz get() = TimeZone.currentSystemDefault()

    fun local(t: Long): LocalDateTime = Instant.fromEpochMilliseconds(t).toLocalDateTime(tz)

    /** O günün 00:00'ı */
    fun dayStart(t: Long): Long = local(t).date.atStartOfDayIn(tz).toEpochMilliseconds()

    /** Yerel tarih/saatten epoch milisaniye; month 1..12 */
    fun of(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): Long =
        LocalDateTime(year, month, day, hour, minute).toInstant(tz).toEpochMilliseconds()

    /** UTC gece yarısı (tarih seçicinin kullandığı biçim) → yerel tarih */
    fun utcDate(ms: Long): LocalDate = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.UTC).date

    /** Yerel tarih → o günün UTC gece yarısı */
    fun utcMillis(d: LocalDate): Long = d.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    /** Tarih seçicinin başlangıç değeri: yerel [t] gününün UTC gece yarısı */
    fun toPicker(t: Long): Long = utcMillis(local(t).date)

    /** Tarih seçicinin verdiği gün → yerel saatte o günün [hour]:[minute]'ı */
    fun fromPicker(ms: Long, hour: Int, minute: Int = 0): Long {
        val d = utcDate(ms)
        return of(d.year, d.month.ordinal + 1, d.day, hour, minute)
    }
}
