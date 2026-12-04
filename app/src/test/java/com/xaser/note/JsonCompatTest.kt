package com.xaser.note

import com.xaser.note.json.JSONArray
import com.xaser.note.json.JSONObject
import com.xaser.note.model.FontIds
import com.xaser.note.model.InkDocument
import com.xaser.note.model.MockExam
import com.xaser.note.model.NoteMeta
import com.xaser.note.model.NoteType
import com.xaser.note.model.PageTemplate
import com.xaser.note.model.PenType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Eski sürümlerin (org.json) yazdığı kayıtlar ortak JSON katmanıyla aynen okunmalı */
class JsonCompatTest {
    private val oldDoc = """{"pages":[{"tpl":"LINED","pdf":-1,"bh":1414,"er":0,"eb":200.5,
        "strokes":[{"pen":"FOUNTAIN","color":-16777216,"w":3.5,"p":[10.25,20,0.5,11,21.75,0.62]}],
        "images":[{"file":"img_ab12cd34.png","x":50,"y":60.5,"w":300,"h":200}],
        "texts":[{"t":"Merhaba ğüşıöç","x":100,"y":120,"s":32,"c":-65536,"f":""}]},
        {"tpl":"GRID"}]}"""

    @Test fun readsOldDocument() {
        val d = InkDocument.fromJson(JSONObject(oldDoc))
        assertEquals(2, d.pages.size)
        val p = d.pages[0]
        assertEquals(PageTemplate.LINED, p.template)
        assertEquals(200.5f, p.extraBottom, 0f)
        val s = p.strokes.single()
        assertEquals(PenType.FOUNTAIN, s.pen)
        assertEquals(-16777216, s.color)
        assertEquals(3.5f, s.width, 0f)
        assertEquals(2, s.pointCount)
        assertEquals(21.75f, s.points[4], 0f)
        assertEquals("img_ab12cd34.png", p.images.single().file)
        val t = p.texts.single()
        assertEquals("Merhaba ğüşıöç", t.text)
        assertEquals(FontIds.PLAIN, t.font)
        assertEquals(PageTemplate.GRID, d.pages[1].template)
    }

    @Test fun roundTripKeepsEverything() {
        val d = InkDocument.fromJson(JSONObject(oldDoc))
        val again = InkDocument.fromJson(JSONObject(d.toJson().toString()))
        assertEquals(d.toJson().toString(), again.toJson().toString())
        // Tam sayılar "2.0" değil "2" yazılır (org.json gibi)
        assertTrue(d.toJson().toString().contains("\"p\":[10.25,20,0.5,11,21.75,0.62]"))
    }

    @Test fun noteMetaAndExams() {
        val m = NoteMeta.fromJson(JSONObject("""{"id":"x1","title":"Fizik","type":"PDF","folder":"YKS","created":1700000000000,"updated":1700000000001,"pinned":true,"body":""}"""))
        assertEquals(NoteType.PDF, m.type); assertEquals(1700000000001L, m.updated); assertTrue(m.pinned)
        val e = MockExam.fromJson(JSONObject("""{"id":"e1","t":1700000000000,"n":"Deneme 1","k":"TYT","a":{"tr":"30,5","mat":"25,3"}}"""))
        assertEquals(30, e.correct("tr")); assertEquals(3, e.wrong("mat"))
        val back = MockExam.fromJson(JSONObject(e.toJson().toString()))
        assertEquals(e.toJson().toString(), back.toJson().toString())
        assertEquals(2, JSONArray("[1,{\"a\":null}]").length())
    }
}
