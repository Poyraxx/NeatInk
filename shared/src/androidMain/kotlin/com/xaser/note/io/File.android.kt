package com.xaser.note.io

import okio.FileSystem

internal actual val systemFileSystem: FileSystem get() = FileSystem.SYSTEM
