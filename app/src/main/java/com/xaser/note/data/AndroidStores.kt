package com.xaser.note.data

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

/** Bitmap → PNG baytları */
fun Bitmap.toPng(quality: Int = 100): ByteArray =
    ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.PNG, quality, it) }.toByteArray()

fun NoteStore.saveBitmap(id: String, bmp: Bitmap): String = saveImage(id, bmp.toPng())
fun NoteStore.saveThumb(id: String, bmp: Bitmap) = saveThumb(id, bmp.toPng(90))
fun MistakeStore.add(bmp: Bitmap, subject: String, topic: String, sourceNoteId: String, sourceTitle: String,
                     sourcePage: Int, questionNo: Int = 0, correctAnswer: String = ""): Mistake =
    add(bmp.toPng(95), subject, topic, sourceNoteId, sourceTitle, sourcePage, questionNo, correctAnswer)

/** Ortak dosya nesnesinin java.io.File karşılığı */
val com.xaser.note.io.File.jfile: java.io.File get() = java.io.File(absolutePath)
