package com.xaser.note

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSLocale
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

actual class Prefs actual constructor(private val name: String) {
    private val d = NSUserDefaults.standardUserDefaults
    private fun k(key: String) = "$name.$key"
    actual fun getString(key: String, def: String): String = d.stringForKey(k(key)) ?: def
    actual fun getInt(key: String, def: Int): Int = if (contains(key)) d.integerForKey(k(key)).toInt() else def
    actual fun getLong(key: String, def: Long): Long = if (contains(key)) d.stringForKey(k(key))?.toLongOrNull() ?: def else def
    actual fun getFloat(key: String, def: Float): Float = if (contains(key)) d.floatForKey(k(key)) else def
    actual fun getBoolean(key: String, def: Boolean): Boolean = if (contains(key)) d.boolForKey(k(key)) else def
    actual fun contains(key: String): Boolean = d.objectForKey(k(key)) != null
    actual fun putString(key: String, v: String) = d.setObject(v, k(key))
    actual fun putInt(key: String, v: Int) = d.setInteger(v.toLong(), k(key))
    actual fun putLong(key: String, v: Long) = d.setObject(v.toString(), k(key))
    actual fun putFloat(key: String, v: Float) = d.setFloat(v, k(key))
    actual fun putBoolean(key: String, v: Boolean) = d.setBool(v, k(key))
    actual fun remove(key: String) = d.removeObjectForKey(k(key))
}

actual fun systemLanguage(): String = NSLocale.currentLocale.languageCode

@OptIn(ExperimentalForeignApi::class)
private fun dir(kind: ULong): String =
    (NSSearchPathForDirectoriesInDomains(kind, NSUserDomainMask, true).first() as String)

actual fun filesDir(): com.xaser.note.io.File = com.xaser.note.io.File(dir(NSDocumentDirectory))
actual fun cacheDir(): com.xaser.note.io.File = com.xaser.note.io.File(dir(NSCachesDirectory))
