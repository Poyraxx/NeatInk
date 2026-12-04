package com.xaser.note

/** Küçük ayar deposu: Android'de SharedPreferences, iOS'ta NSUserDefaults (aynı ad/anahtarlar) */
expect class Prefs(name: String) {
    fun getString(key: String, def: String): String
    fun getInt(key: String, def: Int): Int
    fun getLong(key: String, def: Long): Long
    fun getFloat(key: String, def: Float): Float
    fun getBoolean(key: String, def: Boolean): Boolean
    fun contains(key: String): Boolean
    fun putString(key: String, v: String)
    fun putInt(key: String, v: Int)
    fun putLong(key: String, v: Long)
    fun putFloat(key: String, v: Float)
    fun putBoolean(key: String, v: Boolean)
    fun remove(key: String)
}

/** Cihaz dili ("tr", "en", ...) */
expect fun systemLanguage(): String

/** Uygulamanın kalıcı dosya klasörü (notlar bunun altında "notes" klasöründe) */
expect fun filesDir(): com.xaser.note.io.File

/** Geçici dosyalar için klasör */
expect fun cacheDir(): com.xaser.note.io.File
