package com.xaser.note.model

import com.xaser.note.json.JSONArray
import com.xaser.note.json.JSONObject
import com.xaser.note.newId
import com.xaser.note.nowMillis

/** Program tablosunda bir hücre: konu yazısı, soru sayısı, işaret rengi, yapıldı mı */
class ProgramCell(
    var text: String = "",
    var count: String = "",
    /** ARGB; 0 = renksiz */
    var color: Int = 0,
    var done: Boolean = false,
) {
    val isEmpty get() = text.isBlank() && count.isBlank() && color == 0 && !done

    fun copy() = ProgramCell(text, count, color, done)

    fun toJson(): JSONObject = JSONObject().apply {
        if (text.isNotEmpty()) put("t", text)
        if (count.isNotEmpty()) put("n", count)
        if (color != 0) put("c", color.toLong() and 0xFFFFFFFFL)
        if (done) put("d", true)
    }

    companion object {
        fun fromJson(o: JSONObject?) = if (o == null) ProgramCell() else ProgramCell(
            o.optString("t"), o.optString("n"), o.optLong("c", 0L).toInt(), o.optBoolean("d"),
        )
    }
}

/** Bir satır: ders adı, başlık rengi, günlere göre hücreler */
class ProgramRow(
    var name: String,
    var color: Int = 0,
    val cells: MutableList<ProgramCell> = MutableList(StudyProgram.DAYS) { ProgramCell() },
) {
    fun copy() = ProgramRow(name, color, cells.map { it.copy() }.toMutableList())

    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name)
        if (color != 0) put("color", color.toLong() and 0xFFFFFFFFL)
        put("cells", JSONArray().apply { cells.forEach { put(it.toJson()) } })
    }

    companion object {
        fun fromJson(o: JSONObject): ProgramRow {
            val a = o.optJSONArray("cells")
            val cells = MutableList(StudyProgram.DAYS) { i -> ProgramCell.fromJson(a?.optJSONObject(i)) }
            return ProgramRow(o.optString("name"), o.optLong("color", 0L).toInt(), cells)
        }
    }
}

/**
 * Haftalık çalışma programı (dershane programı gibi): satırlar dersler, sütunlar günler.
 * Öğretmen hazırlayıp .pdx dosyası olarak gönderebilir, öğrenci uygulamayla açar.
 */
class StudyProgram(
    val id: String = newId(),
    var title: String = DEFAULT_TITLE,
    var student: String = "",
    /** Hazırlayan (öğretmen / kurum) */
    var author: String = "",
    /** İlk sütunun günü (yerel gün başlangıcı, epoch ms) */
    var start: Long = com.xaser.note.Dates.dayStart(nowMillis()),
    /** Her gün yapılacak iş (ör. "Paragraf 20"); boşsa satır gösterilmez */
    var daily: String = "",
    val rows: MutableList<ProgramRow> = defaultRows(),
    var note: String = "",
    var updated: Long = nowMillis(),
) {
    fun copy(newId: Boolean = false) = StudyProgram(
        if (newId) com.xaser.note.newId() else id, title, student, author, start, daily,
        rows.map { it.copy() }.toMutableList(), note, updated,
    )

    /** [i]. sütunun günü */
    fun day(i: Int): Long = com.xaser.note.Dates.dayStart(start + i * DAY_MS + 3 * HOUR_MS)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("title", title); put("student", student); put("author", author)
        put("start", start); put("daily", daily); put("note", note); put("updated", updated)
        put("rows", JSONArray().apply { rows.forEach { put(it.toJson()) } })
    }

    /** .pdx dosyasının içeriği: biçim etiketi + program */
    fun toPdx(): String = JSONObject().apply {
        put("format", PDX_FORMAT); put("version", 1); put("program", toJson())
    }.toString()

    companion object {
        const val DAYS = 7
        const val PDX_FORMAT = "neatink-program"
        const val EXT = "pdx"
        const val DEFAULT_TITLE = "Haftalık Çalışma Programı"
        private const val HOUR_MS = 3_600_000L
        private const val DAY_MS = 24 * HOUR_MS

        fun defaultRows() = mutableListOf(
            "TYT Matematik", "AYT Matematik", "Geometri", "Biyoloji", "TYT Fizik", "AYT Fizik", "Kimya", "Dil Bilgisi / Sosyal",
        ).map { ProgramRow(it) }.toMutableList()

        fun fromJson(o: JSONObject): StudyProgram {
            val a = o.optJSONArray("rows")
            val rows = if (a == null) defaultRows() else (0 until a.length()).map { ProgramRow.fromJson(a.getJSONObject(it)) }.toMutableList()
            return StudyProgram(
                o.optString("id").ifBlank { newId() }, o.optString("title", DEFAULT_TITLE), o.optString("student"),
                o.optString("author"), o.optLong("start", com.xaser.note.Dates.dayStart(nowMillis())), o.optString("daily"),
                rows, o.optString("note"), o.optLong("updated", nowMillis()),
            )
        }

        /** .pdx içeriğini okur; NeatInk programı değilse hata fırlatır */
        fun fromPdx(text: String): StudyProgram {
            val o = JSONObject(text.trim().removePrefix("﻿"))
            require(o.optString("format") == PDX_FORMAT) { "Bu bir NeatInk programı değil" }
            return fromJson(o.getJSONObject("program"))
        }

        /** Dosya adı için güvenli hâle getir (uzantısız) */
        fun safeName(s: String) = s.trim().replace(Regex("[\\\\/:*?\"<>|\\n\\r]"), "_").ifBlank { "Program" }.take(80)
    }
}
