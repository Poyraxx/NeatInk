package com.xaser.note.model

import org.json.JSONObject
import java.util.UUID

/**
 * Elle girilen bir deneme sınavı sonucu.
 * kind: "TYT" ya da AYT alanı ("SAY", "EA", "SÖZ"). Her ders için doğru / yanlış tutulur, boş = soru − doğru − yanlış.
 */
class MockExam(
    val id: String = UUID.randomUUID().toString(),
    var time: Long = System.currentTimeMillis(),
    var name: String = "",
    var kind: String = "TYT",
    /** ders anahtarı → (doğru, yanlış) */
    val answers: MutableMap<String, Pair<Int, Int>> = linkedMapOf(),
) {
    val tests: List<Yks.Test> get() = testsFor(kind)

    fun correct(key: String) = answers[key]?.first ?: 0
    fun wrong(key: String) = answers[key]?.second ?: 0
    fun blank(t: Yks.Test) = (t.questions - correct(t.key) - wrong(t.key)).coerceAtLeast(0)
    fun net(key: String) = Yks.net(correct(key), wrong(key))

    val totalNet get() = tests.sumOf { net(it.key) }
    val totalCorrect get() = tests.sumOf { correct(it.key) }
    val totalWrong get() = tests.sumOf { wrong(it.key) }
    val totalBlank get() = tests.sumOf { blank(it) }
    val totalQuestions get() = tests.sumOf { it.questions }

    /** Bir derste doğru + yanlış soru sayısını aşıyorsa hatalı giriş */
    fun invalidTests() = tests.filter { correct(it.key) + wrong(it.key) > it.questions }

    fun toJson() = JSONObject().apply {
        put("id", id); put("t", time); put("n", name); put("k", kind)
        put("a", JSONObject().apply { answers.forEach { (k, v) -> put(k, "${v.first},${v.second}") } })
    }

    companion object {
        val KINDS = listOf("TYT", "SAY", "EA", "SÖZ")

        fun testsFor(kind: String): List<Yks.Test> = if (kind == "TYT") Yks.TYT_TESTS else Yks.AYT_TESTS[kind] ?: emptyList()

        fun kindLabel(kind: String) = if (kind == "TYT") "TYT" else "AYT $kind"

        fun fromJson(o: JSONObject): MockExam {
            val a = linkedMapOf<String, Pair<Int, Int>>()
            o.optJSONObject("a")?.let { j ->
                j.keys().forEach { k ->
                    val p = j.getString(k).split(',')
                    a[k] = (p.getOrNull(0)?.toIntOrNull() ?: 0) to (p.getOrNull(1)?.toIntOrNull() ?: 0)
                }
            }
            return MockExam(o.getString("id"), o.getLong("t"), o.optString("n"), o.optString("k", "TYT"), a)
        }
    }
}

/** Aynı türdeki denemeler üzerinden ortalama, en iyi, değişim ve ortalamanın altında kalan dersler */
class ExamStats(exams: List<MockExam>) {
    /** Tarihe göre eskiden yeniye */
    val list = exams.sortedBy { it.time }
    val count get() = list.size
    val last get() = list.lastOrNull()
    val previous get() = list.getOrNull(list.size - 2)

    /** key == null → toplam net */
    fun series(key: String?): List<Double> = list.map { if (key == null) it.totalNet else it.net(key) }

    fun average(key: String?): Double = series(key).let { if (it.isEmpty()) 0.0 else it.average() }
    fun best(key: String?): Double = series(key).maxOrNull() ?: 0.0
    fun worst(key: String?): Double = series(key).minOrNull() ?: 0.0

    /** Son denemenin bir öncekine göre farkı */
    fun change(key: String?): Double? {
        val s = series(key)
        return if (s.size < 2) null else s[s.size - 1] - s[s.size - 2]
    }

    /** Verilen denemenin, kendisi hariç diğer denemelerin ortalamasına göre farkı (tek deneme varsa null) */
    fun vsOthers(exam: MockExam, key: String?): Double? {
        val others = list.filter { it.id != exam.id }
        if (others.isEmpty()) return null
        val v = if (key == null) exam.totalNet else exam.net(key)
        return v - others.map { if (key == null) it.totalNet else it.net(key) }.average()
    }

    /** Son denemede ortalamanın altında kalan dersler (en çok düşenden) */
    fun belowAverage(exam: MockExam? = last): List<Pair<Yks.Test, Double>> {
        exam ?: return emptyList()
        return exam.tests.mapNotNull { t -> vsOthers(exam, t.key)?.takeIf { it < -0.001 }?.let { t to it } }.sortedBy { it.second }
    }

    /** Son N denemenin eğimi (net / deneme), en az 3 deneme gerekir */
    fun trend(key: String?, n: Int = 5): Double? {
        val s = series(key).takeLast(n)
        if (s.size < 3) return null
        val xm = (s.size - 1) / 2.0; val ym = s.average()
        var num = 0.0; var den = 0.0
        s.forEachIndexed { i, y -> num += (i - xm) * (y - ym); den += (i - xm) * (i - xm) }
        return num / den
    }
}
