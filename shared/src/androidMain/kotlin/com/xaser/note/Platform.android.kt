package com.xaser.note

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast

actual fun showMessage(text: String, long: Boolean) {
    val show = { Toast.makeText(AndroidPlatform.context, text, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show() }
    if (Looper.myLooper() == Looper.getMainLooper()) show() else Handler(Looper.getMainLooper()).post(show)
}

actual fun alarmFeedback() {
    val ctx = AndroidPlatform.context
    runCatching { ctx.getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1)) }
    runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90).startTone(ToneGenerator.TONE_PROP_BEEP2, 700) }
}

actual val platformName: String = "android"

@androidx.compose.runtime.Composable
actual fun KeepScreenOn(on: Boolean) {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(on) { view.keepScreenOn = on; onDispose { view.keepScreenOn = false } }
}
