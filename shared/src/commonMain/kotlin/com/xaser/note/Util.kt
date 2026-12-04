package com.xaser.note

/** Şu anki zaman (epoch milisaniye) */
fun nowMillis(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()

/** Yeni rastgele kimlik (UUID biçiminde) */
fun newId(): String = kotlin.uuid.Uuid.random().toString()

/** Android'de kotlin.jvm.Synchronized; iOS'ta etkisiz (kayıtlar tek iş parçacığından yapılır) */
@OptIn(kotlin.ExperimentalMultiplatform::class)
@OptionalExpectation
@Target(AnnotationTarget.FUNCTION)
expect annotation class Sync()
