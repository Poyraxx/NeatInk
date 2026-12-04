package com.xaser.note

import platform.AudioToolbox.AudioServicesPlaySystemSound
import platform.AudioToolbox.kSystemSoundID_Vibrate

actual fun showMessage(text: String, long: Boolean) = Messages.show(text, long)

actual fun alarmFeedback() {
    AudioServicesPlaySystemSound(1005u)
    AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
}

actual val platformName: String = "ios"

@androidx.compose.runtime.Composable
actual fun KeepScreenOn(on: Boolean) {
    androidx.compose.runtime.DisposableEffect(on) {
        platform.UIKit.UIApplication.sharedApplication.idleTimerDisabled = on
        onDispose { platform.UIKit.UIApplication.sharedApplication.idleTimerDisabled = false }
    }
}
