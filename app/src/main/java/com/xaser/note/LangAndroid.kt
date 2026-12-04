package com.xaser.note

import java.util.Locale

/** Tarih biçimleri için uygulama diline uygun Locale */
fun appLocale(): Locale = if (Lang.isEnglish) Locale.ENGLISH else Locale.forLanguageTag("tr")
