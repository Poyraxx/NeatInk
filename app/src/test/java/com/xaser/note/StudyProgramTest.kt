package com.xaser.note

import com.xaser.note.model.ProgramCell
import com.xaser.note.model.StudyProgram
import com.xaser.note.model.YksTopics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyProgramTest {
    @Test
    fun pdxRoundTrip() {
        val p = StudyProgram(title = "Hafta 12", student = "Ayşe", author = "Mehmet Hoca", daily = "Paragraf 20")
        p.rows[1].cells[2] = ProgramCell("Logaritma", "36", 0xFFFFF59D.toInt(), done = true)
        p.rows[0].color = 0xFF90CAF9.toInt()
        val back = StudyProgram.fromPdx("﻿" + p.toPdx())
        assertEquals(p.toJson().toString(), back.toJson().toString())
        assertEquals(0xFFFFF59D.toInt(), back.rows[1].cells[2].color)
        assertTrue(back.rows[1].cells[2].done)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOtherJson() {
        StudyProgram.fromPdx("{\"notes\":[]}")
    }

    @Test
    fun daysAreConsecutive() {
        val p = StudyProgram()
        for (i in 1 until StudyProgram.DAYS) {
            val gapHours = (p.day(i) - p.day(i - 1)) / 3_600_000L
            assertTrue(gapHours in 23..25)
        }
    }

    @Test
    fun topicSuggestions() {
        assertEquals(listOf("AYT Fizik"), YksTopics.forRow("AYT Fizik").map { it.name })
        assertEquals(listOf("TYT Kimya", "AYT Kimya"), YksTopics.forRow("Kimya").map { it.name })
        assertEquals("Türkçe", YksTopics.forRow("Dil Bilgisi / Sosyal").first().name)
        assertEquals(listOf("Geometri"), YksTopics.forRow("Geometri").map { it.name })
        assertEquals("Program", StudyProgram.safeName("  "))
        assertEquals("a_b", StudyProgram.safeName("a/b"))
    }
}
