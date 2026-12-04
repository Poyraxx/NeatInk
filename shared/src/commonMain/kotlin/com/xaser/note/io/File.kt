package com.xaser.note.io

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.BufferedSink
import okio.Source

/**
 * java.io.File'ın uygulamada kullanılan kısmının platformdan bağımsız karşılığı (okio üzerine).
 * Android'de de iOS'ta da aynı kod notları okuyup yazar.
 */
class File(val path: Path) {
    constructor(path: String) : this(path.toPath())
    constructor(parent: File, child: String) : this(parent.path / child)

    private val fs get() = systemFileSystem

    val name: String get() = path.name
    val absolutePath: String get() = path.toString()
    val parentFile: File? get() = path.parent?.let { File(it) }

    fun exists() = fs.exists(path)
    val isFile: Boolean get() = fs.metadataOrNull(path)?.isRegularFile == true
    val isDirectory: Boolean get() = fs.metadataOrNull(path)?.isDirectory == true
    fun length(): Long = fs.metadataOrNull(path)?.size ?: 0L
    fun lastModified(): Long = fs.metadataOrNull(path)?.lastModifiedAtMillis ?: 0L

    fun mkdirs(): Boolean = runCatching { fs.createDirectories(path); true }.getOrDefault(false)
    fun delete(): Boolean = runCatching { fs.delete(path, mustExist = false); true }.getOrDefault(false)
    fun deleteRecursively(): Boolean = runCatching { fs.deleteRecursively(path, mustExist = false); true }.getOrDefault(false)

    fun renameTo(dest: File): Boolean = runCatching { fs.atomicMove(path, dest.path); true }.getOrDefault(false)

    fun readText(): String = fs.read(path) { readUtf8() }
    fun readBytes(): ByteArray = fs.read(path) { readByteArray() }
    fun writeText(s: String) = writeBytes(s.encodeToByteArray())
    fun writeBytes(b: ByteArray) {
        parentFile?.mkdirs()
        val sink: BufferedSink = fs.sink(path).buffer()
        try { sink.write(b) } finally { sink.close() }
    }

    fun listFiles(): List<File> = runCatching { fs.list(path).map { File(it) } }.getOrDefault(emptyList())

    /** Bu klasörün altındaki tüm dosya ve klasörler (kendisi dahil) */
    fun walkTopDown(): Sequence<File> = sequenceOf(this) + runCatching { fs.listRecursively(path).map { File(it) } }.getOrDefault(emptySequence())

    /** Köke göre "/" ayraçlı göreli yol */
    fun relativeTo(base: File): String = path.relativeTo(base.path).segments.joinToString("/")

    fun copyTo(dest: File, overwrite: Boolean = false): File {
        if (dest.exists()) { if (!overwrite) error("Dosya zaten var: $dest"); dest.delete() }
        dest.parentFile?.mkdirs()
        val src: Source = fs.source(path)
        val sink: BufferedSink = fs.sink(dest.path).buffer()
        try { sink.writeAll(src) } finally { sink.close(); src.close() }
        return dest
    }

    fun copyRecursively(dest: File, overwrite: Boolean = false): Boolean {
        if (isFile) { copyTo(dest, overwrite); return true }
        dest.mkdirs()
        listFiles().forEach { it.copyRecursively(File(dest, it.name), overwrite) }
        return true
    }

    override fun equals(other: Any?) = other is File && other.path == path
    override fun hashCode() = path.hashCode()
    override fun toString() = path.toString()
}

/** Cihazın dosya sistemi (okio FileSystem.SYSTEM) */
internal expect val systemFileSystem: FileSystem
