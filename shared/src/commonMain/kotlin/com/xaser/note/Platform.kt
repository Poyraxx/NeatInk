package com.xaser.note

/** Kısa bilgi mesajı (Android'de Toast, iOS'ta ekranın altında beliren balon) */
expect fun showMessage(text: String, long: Boolean = false)

/** Sayaç bitince sesli uyarı ve titreşim */
expect fun alarmFeedback()

/** Platform adı: "android" veya "ios" */
expect val platformName: String

/** Açıkken ekran kararmasın (sayaç çalışırken) */
@androidx.compose.runtime.Composable
expect fun KeepScreenOn(on: Boolean)
