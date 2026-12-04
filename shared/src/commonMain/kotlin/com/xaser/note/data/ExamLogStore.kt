package com.xaser.note.data

import com.xaser.note.model.MockExam
import com.xaser.note.json.JSONArray
import com.xaser.note.io.File

/** files/notes/_study/exams.json — elle girilen deneme sonuçları, yedeklemeye otomatik dahil */
class ExamLogStore(notesRoot: File) {
    val dir = File(notesRoot, "_study").apply { mkdirs() }
    private val file = File(dir, "exams.json")
    val exams = mutableListOf<MockExam>()

    init { load() }

    fun load() {
        exams.clear()
        exams.addAll(readFile(file))
        exams.sortBy { it.time }
    }

    @com.xaser.note.Sync
    fun save() {
        val tmp = File(dir, "exams.json.tmp")
        tmp.writeText(JSONArray().apply { exams.forEach { put(it.toJson()) } }.toString())
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
    }

    /** Ekler ya da aynı kimlikliyi günceller */
    fun put(e: MockExam) {
        val i = exams.indexOfFirst { it.id == e.id }
        if (i >= 0) exams[i] = e else exams.add(e)
        exams.sortBy { it.time }
        save()
    }

    fun remove(id: String) { exams.removeAll { it.id == id }; save() }

    fun ofKind(kind: String) = exams.filter { it.kind == kind }

    fun merge(other: List<MockExam>): Int {
        val have = exams.map { it.id }.toHashSet()
        val add = other.filter { it.id !in have }
        exams.addAll(add); exams.sortBy { it.time }; save()
        return add.size
    }

    companion object {
        fun readFile(f: File): List<MockExam> = runCatching {
            val a = JSONArray(f.readText()); (0 until a.length()).map { MockExam.fromJson(a.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }
}
