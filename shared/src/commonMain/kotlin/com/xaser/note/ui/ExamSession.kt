package com.xaser.note.ui

import com.xaser.note.io.File
import com.xaser.note.json.JSONArray
import com.xaser.note.json.JSONObject

/** Bir deneme oturumu (nota bağlı, files/notes/<id>/exams.json) */
class ExamSession(
    val id: String = com.xaser.note.newId(),
    var name: String = "",
    var count: Int = 40,
    var firstNo: Int = 1,
    /** 4 veya 5 şık */
    var choices: Int = 5,
    /** Kaç yanlış bir doğruyu götürür (0 = götürmez) */
    var penalty: Int = 4,
    var limitMin: Int = 0,
    var elapsedMs: Long = 0,
    val answers: MutableMap<Int, String> = mutableMapOf(),
    val key: MutableMap<Int, String> = mutableMapOf(),
    /** Soru no → işaretlendiği sayfa */
    val pages: MutableMap<Int, Int> = mutableMapOf(),
    val created: Long = com.xaser.note.nowMillis(),
    var addedToMistakes: Boolean = false,
) {
    val numbers get() = (firstNo until firstNo + count).toList()

    class Result(val correct: Int, val wrong: Int, val empty: Int, val net: Double, val wrongNos: List<Int>, val keyed: Int)

    fun result(): Result {
        var d = 0; var y = 0; var b = 0; var keyed = 0
        val wrong = mutableListOf<Int>()
        for (n in numbers) {
            val k = key[n] ?: continue
            keyed++
            val a = answers[n]
            when {
                a == null -> b++
                a == k -> d++
                else -> { y++; wrong.add(n) }
            }
        }
        val net = if (penalty > 0) d - y.toDouble() / penalty else d.toDouble()
        return Result(d, y, b, net, wrong, keyed)
    }

    fun toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("count", count); put("first", firstNo); put("choices", choices)
        put("penalty", penalty); put("limit", limitMin); put("elapsed", elapsedMs); put("created", created); put("added", addedToMistakes)
        put("answers", JSONObject().apply { answers.forEach { (k, v) -> put(k.toString(), v) } })
        put("key", JSONObject().apply { key.forEach { (k, v) -> put(k.toString(), v) } })
        put("pages", JSONObject().apply { pages.forEach { (k, v) -> put(k.toString(), v) } })
    }

    companion object {
        fun fromJson(o: JSONObject): ExamSession {
            val s = ExamSession(o.getString("id"), o.optString("name"), o.optInt("count", 40), o.optInt("first", 1),
                o.optInt("choices", 5), o.optInt("penalty", 4), o.optInt("limit"), o.optLong("elapsed"),
                created = o.optLong("created"), addedToMistakes = o.optBoolean("added"))
            o.optJSONObject("answers")?.let { a -> a.keys().forEach { s.answers[it.toInt()] = a.getString(it) } }
            o.optJSONObject("key")?.let { a -> a.keys().forEach { s.key[it.toInt()] = a.getString(it) } }
            o.optJSONObject("pages")?.let { a -> a.keys().forEach { s.pages[it.toInt()] = a.getInt(it) } }
            return s
        }

        fun load(dir: File): MutableList<ExamSession> = runCatching {
            val a = JSONArray(File(dir, "exams.json").readText())
            (0 until a.length()).map { fromJson(a.getJSONObject(it)) }.toMutableList()
        }.getOrElse { mutableListOf() }

        /** Tüm notlardaki denemeler (not başlığıyla) — net gelişim grafiği için */
        fun loadAll(store: com.xaser.note.data.NoteStore): List<Pair<String, ExamSession>> =
            store.notes.flatMap { n ->
                val f = File(File(store.root, n.id), "exams.json")
                if (!f.exists()) emptyList() else load(f.parentFile!!).map { n.title to it }
            }

        fun save(dir: File, list: List<ExamSession>) {
            runCatching { File(dir, "exams.json").writeText(JSONArray().apply { list.forEach { put(it.toJson()) } }.toString()) }
        }
    }
}
