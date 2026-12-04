package com.xaser.note.data

import com.xaser.note.io.File
import com.xaser.note.json.JSONArray
import com.xaser.note.model.StudyProgram

/** files/notes/_study/programs.json — çalışma programları, yedeklemeye otomatik dahil */
class ProgramStore(notesRoot: File) {
    val dir = File(notesRoot, "_study").apply { mkdirs() }
    private val file = File(dir, "programs.json")
    val programs = mutableListOf<StudyProgram>()

    init { load() }

    fun load() {
        programs.clear()
        programs.addAll(readFile(file))
        programs.sortByDescending { it.updated }
    }

    @com.xaser.note.Sync
    fun save() {
        val tmp = File(dir, "programs.json.tmp")
        tmp.writeText(JSONArray().apply { programs.forEach { put(it.toJson()) } }.toString())
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
    }

    fun get(id: String) = programs.firstOrNull { it.id == id }

    /** Ekler ya da aynı kimlikliyi günceller (öğretmenin gönderdiği yeni sürüm eskisinin yerine geçer) */
    fun put(p: StudyProgram) {
        val i = programs.indexOfFirst { it.id == p.id }
        if (i >= 0) programs[i] = p else programs.add(0, p)
        programs.sortByDescending { it.updated }
        save()
    }

    fun remove(id: String) { programs.removeAll { it.id == id }; save() }

    fun merge(other: List<StudyProgram>): Int {
        val have = programs.map { it.id }.toHashSet()
        val add = other.filter { it.id !in have }
        programs.addAll(add); programs.sortByDescending { it.updated }; save()
        return add.size
    }

    companion object {
        fun readFile(f: File): List<StudyProgram> = runCatching {
            val a = JSONArray(f.readText()); (0 until a.length()).map { StudyProgram.fromJson(a.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }
}
