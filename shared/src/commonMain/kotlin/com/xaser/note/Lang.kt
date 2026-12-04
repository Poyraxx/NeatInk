package com.xaser.note

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Uygulama dili: "system" (cihaz diline göre), "tr" veya "en".
 * Ekran yazıları L("Türkçe", "English") ile yazılır; dil değişince arayüz kendini yeniler.
 */
object Lang {
    private const val KEY = "lang"
    private val prefs by lazy { Prefs("app") }

    /** Kullanıcının seçimi: system / tr / en */
    var mode by mutableStateOf("system")
        private set

    /** Etkin dil: tr veya en */
    var current by mutableStateOf("tr")
        private set

    val isEnglish get() = current == "en"

    fun init() {
        mode = prefs.getString(KEY, "system")
        current = resolve(mode)
    }

    fun set(newMode: String) {
        prefs.putString(KEY, newMode)
        mode = newMode
        current = resolve(newMode)
    }

    private fun resolve(m: String) = when (m) {
        "tr", "en" -> m
        else -> if (systemLanguage() == "tr") "tr" else "en"
    }
}

/** Türkçe / İngilizce metin seçer */
fun L(tr: String, en: String): String = if (Lang.isEnglish) en else tr
