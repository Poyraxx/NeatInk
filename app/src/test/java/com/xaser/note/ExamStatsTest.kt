package com.xaser.note

import com.xaser.note.model.ExamStats
import com.xaser.note.model.MockExam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamStatsTest {
    private fun tyt(t: Long, tr: Pair<Int, Int>, mat: Pair<Int, Int>, sos: Pair<Int, Int> = 0 to 0, fen: Pair<Int, Int> = 0 to 0) =
        MockExam(time = t, kind = "TYT", answers = linkedMapOf("tr" to tr, "sos" to sos, "mat" to mat, "fen" to fen))

    @Test fun netsAndBlanks() {
        val e = tyt(1, 30 to 8, 20 to 4)
        assertEquals(28.0, e.net("tr"), 1e-9)
        assertEquals(19.0, e.net("mat"), 1e-9)
        assertEquals(47.0, e.totalNet, 1e-9)
        assertEquals(2, e.blank(e.tests.first { it.key == "tr" }))
        assertEquals(120 - 50 - 12, e.totalBlank)
        assertTrue(e.invalidTests().isEmpty())
        assertEquals(listOf("tr"), tyt(1, 35 to 6, 0 to 0).invalidTests().map { it.key })
    }

    @Test fun averagesChangeAndBelowAverage() {
        val a = tyt(3, 30 to 0, 20 to 0)   // 50
        val b = tyt(1, 20 to 0, 30 to 0)   // 50
        val c = tyt(2, 25 to 0, 10 to 0)   // 35 (en son eklenen ama tarih sırasıyla ortada)
        val s = ExamStats(listOf(a, b, c))
        assertEquals(listOf(b, c, a), s.list)
        assertEquals(45.0, s.average(null), 1e-9)
        assertEquals(15.0, s.change(null)!!, 1e-9)          // son (a) − önceki (c)
        assertEquals(50.0, s.best(null), 1e-9)
        // a'nın matematiği diğerlerinin ortalamasının (20) altında değil; Türkçe (22,5) üstünde
        assertTrue(s.belowAverage(a).isEmpty())
        // c: Türkçe 25 vs 25 → eşit, Matematik 10 vs 25 → düşük
        val below = s.belowAverage(c)
        assertEquals(listOf("mat"), below.map { it.first.key })
        assertEquals(-15.0, below.first().second, 1e-9)
        assertNull(ExamStats(listOf(a)).vsOthers(a, null))
        assertNull(ExamStats(listOf(a)).change(null))
    }

    @Test fun trendSlope() {
        val s = ExamStats((0 until 4).map { tyt(it.toLong(), (20 + it * 2) to 0, 10 to 0) })
        assertEquals(2.0, s.trend(null)!!, 1e-9)
        assertNull(ExamStats(listOf(tyt(1, 1 to 0, 1 to 0))).trend(null))
    }

    @Test fun aytKinds() {
        val e = MockExam(kind = "SAY", answers = linkedMapOf("amat" to (30 to 4)))
        assertEquals(listOf("amat", "fiz", "kim", "biy"), e.tests.map { it.key })
        assertEquals(29.0, e.totalNet, 1e-9)
        assertEquals("AYT SAY", MockExam.kindLabel("SAY"))
    }
}
