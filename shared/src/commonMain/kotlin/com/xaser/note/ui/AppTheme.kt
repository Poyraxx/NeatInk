package com.xaser.note.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.xaser.note.Prefs

/**
 * Görünüm ayarları: uygulama teması (system / light / dark) ve sayfa renklerini ters çevirme.
 * Değerler Compose durumu: değişince ekranlar kendiliğinden yeniden çizilir.
 */
object AppTheme {
    private const val KEY_MODE = "theme"
    private const val KEY_INVERT = "invert_page"
    private val prefs by lazy { Prefs("app") }

    /** Kullanıcının seçimi: system / light / dark */
    var mode by mutableStateOf("system")
        private set

    /** Cihaz koyu temada mı (NoteTheme her çizimde günceller) */
    var systemDark by mutableStateOf(false)

    /** Not sayfası ters renkli: beyaz kâğıt siyah, siyah mürekkep beyaz olur (renk tonları korunur) */
    var invertPage by mutableStateOf(false)
        private set

    val isDark: Boolean get() = when (mode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    fun init() {
        mode = prefs.getString(KEY_MODE, "system")
        invertPage = prefs.getBoolean(KEY_INVERT, false)
    }

    fun choose(m: String) {
        prefs.putString(KEY_MODE, m)
        mode = m
    }

    fun setInvert(on: Boolean) {
        prefs.putBoolean(KEY_INVERT, on)
        invertPage = on
    }
}
