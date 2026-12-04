package com.xaser.note.ui

import android.content.Context
import com.xaser.note.ink.PageRenderer
import com.xaser.note.recognition.InkRecognizer

/** Yalnızca Android editörünün kullandığı nesneler (çizici, el yazısı tanıma) */
object EditorDeps {
    lateinit var renderer: PageRenderer
    private val recognizerTr by lazy { InkRecognizer("tr") }
    private val recognizerEn by lazy { InkRecognizer("en") }
    /** Uygulama diline göre el yazısı modeli (Türkçe / İngilizce) */
    val recognizer: InkRecognizer get() = if (com.xaser.note.Lang.isEnglish) recognizerEn else recognizerTr

    fun init(context: Context) {
        if (!::renderer.isInitialized) renderer = PageRenderer(context.applicationContext)
    }
}
