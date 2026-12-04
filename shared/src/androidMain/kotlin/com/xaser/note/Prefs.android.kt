package com.xaser.note

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

/** Android uygulama bağlamı; MainActivity açılışta bir kez verir */
object AndroidPlatform {
    lateinit var context: Context
    fun init(ctx: Context) { if (!::context.isInitialized) context = ctx.applicationContext }
}

actual class Prefs actual constructor(name: String) {
    private val sp: SharedPreferences = AndroidPlatform.context.getSharedPreferences(name, 0)
    actual fun getString(key: String, def: String): String = sp.getString(key, def) ?: def
    actual fun getInt(key: String, def: Int): Int = sp.getInt(key, def)
    actual fun getLong(key: String, def: Long): Long = sp.getLong(key, def)
    actual fun getFloat(key: String, def: Float): Float = sp.getFloat(key, def)
    actual fun getBoolean(key: String, def: Boolean): Boolean = sp.getBoolean(key, def)
    actual fun contains(key: String): Boolean = sp.contains(key)
    actual fun putString(key: String, v: String) = sp.edit().putString(key, v).apply()
    actual fun putInt(key: String, v: Int) = sp.edit().putInt(key, v).apply()
    actual fun putLong(key: String, v: Long) = sp.edit().putLong(key, v).apply()
    actual fun putFloat(key: String, v: Float) = sp.edit().putFloat(key, v).apply()
    actual fun putBoolean(key: String, v: Boolean) = sp.edit().putBoolean(key, v).apply()
    actual fun remove(key: String) = sp.edit().remove(key).apply()
}

actual fun systemLanguage(): String = Locale.getDefault().language
actual fun filesDir(): com.xaser.note.io.File = com.xaser.note.io.File(AndroidPlatform.context.filesDir.absolutePath)
actual fun cacheDir(): com.xaser.note.io.File = com.xaser.note.io.File(AndroidPlatform.context.cacheDir.absolutePath)
