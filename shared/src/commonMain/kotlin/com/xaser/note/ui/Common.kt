package com.xaser.note.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import org.jetbrains.compose.resources.decodeToImageBitmap
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xaser.note.data.NoteStore
import com.xaser.note.model.PenType

/** Uygulama genelinde paylaşılan nesneler (her iki platformda aynı) */
object AppState {
    lateinit var store: NoteStore
    val mistakes by lazy { com.xaser.note.data.MistakeStore(store.root) }
    val study by lazy { com.xaser.note.data.StudyStore(store.root) }
    val examLog by lazy { com.xaser.note.data.ExamLogStore(store.root) }
    val programs by lazy { com.xaser.note.data.ProgramStore(store.root) }

    fun init() {
        if (!::store.isInitialized) store = NoteStore(com.xaser.note.filesDir())
    }
}

/** Platformun ortak ekranlara verdiği kancalar (Android: MainActivity, iOS: MainViewController) */
object Host {
    const val REPO_URL = "https://github.com/Poyraxx/NeatInk"
    var versionName: String = ""
    /** null ise ayarlarda yedekleme bölümü gizlenir */
    var onBackup: (() -> Unit)? = null
    var onRestore: (() -> Unit)? = null

    class Update(val versionName: String, val url: String)
    /** Yeni sürüm varsa ayarlarda ve ana ekranda bant gösterilir (yalnızca Android doldurur) */
    var update by androidx.compose.runtime.mutableStateOf<Update?>(null)
    var onDismissUpdate: () -> Unit = { update = null }
    /** Ayarlar penceresini dışarıdan aç (iOS ekran görüntüsü testi) */
    var openSettings by androidx.compose.runtime.mutableStateOf(false)

    /**
     * Çalışma programını dışa aktar: [pdf] true ise PDF, değilse .pdx; [share] true ise paylaşım menüsü
     * (WhatsApp vb.), değilse dosyaya kaydet. [name] uzantısız dosya adı. null ise düğme gizlenir.
     */
    var onExportProgram: ((program: com.xaser.note.model.StudyProgram, name: String, pdf: Boolean, share: Boolean) -> Unit)? = null
    /** .pdx dosyası seçip içe aktar; null ise düğme gizlenir */
    var onImportProgram: (() -> Unit)? = null
}

val Accent = Color(0xFFFF9800)
val AccentDark = Color(0xFFF57C00)
// Temaya bağlı renkler: AppTheme.isDark okunduğu için koyu/açık geçişte ekranlar yeniden çizilir.
private inline fun themed(light: Long, dark: Long) = Color(if (AppTheme.isDark) dark else light)

/** Ekran arka planı */
val Bg get() = themed(0xFFF7F7F7, 0xFF121212)
/** Kart, panel, araç çubuğu */
val CardBg get() = themed(0xFFFFFFFF, 0xFF1E1E1E)
val TextPrimary get() = themed(0xFF1C1C1C, 0xFFECECEC)
val TextSecondary get() = themed(0xFF8A8A8A, 0xFF9E9E9E)
/** Not önizlemesi gibi gövde metni */
val TextBody get() = themed(0xFF555555, 0xFFBDBDBD)
/** Seçili olmayan çip, sekme, ilerleme izi */
val ChipBg get() = themed(0xFFEEEEEE, 0xFF2E2E2E)
/** İnce çizgi, kenarlık, ızgara */
val LineColor get() = themed(0xFFE0E0E0, 0xFF3A3A3A)
/** Boş alan ipucu metni, soluk simge */
val HintColor get() = themed(0xFFBDBDBD, 0xFF6E6E6E)
/** Turuncu tonlu vurgu zemini (seçili satır, bant) */
val WarmBg get() = themed(0xFFFFF3E0, 0xFF3A2A14)
val WarmBgStrong get() = themed(0xFFFFE0B2, 0xFF4A3216)

/** Açık temadaki pastel zemini koyu temada aynı tonda koyu bir zemine çevirir */
fun pastel(light: Color): Color {
    if (!AppTheme.isDark) return light
    // Beyazdan en az sapan kanal pastelin rengidir: koyu zemine o yönde 0.12'ye kadar ekle
    val dr = 1f - light.red; val dg = 1f - light.green; val db = 1f - light.blue
    val m = maxOf(dr, dg, db).coerceAtLeast(0.01f)
    fun ch(d: Float) = 0.12f + (m - d) / m * 0.12f
    return Color(ch(dr), ch(dg), ch(db), light.alpha)
}

private val lightScheme: ColorScheme = lightColorScheme(
    primary = Accent, onPrimary = Color.White, secondary = AccentDark,
    background = Color(0xFFF7F7F7), surface = Color.White, onSurface = Color(0xFF1C1C1C),
    onBackground = Color(0xFF1C1C1C),
    surfaceVariant = Color(0xFFEDEDED), primaryContainer = Color(0xFFFFE0B2),
)

private val darkScheme: ColorScheme = darkColorScheme(
    primary = Accent, onPrimary = Color.White, secondary = AccentDark,
    background = Color(0xFF121212), surface = Color(0xFF1E1E1E), onSurface = Color(0xFFECECEC),
    onBackground = Color(0xFFECECEC), onSurfaceVariant = Color(0xFFBDBDBD),
    surfaceVariant = Color(0xFF2E2E2E), primaryContainer = Color(0xFF4A3216),
    surfaceContainerHigh = Color(0xFF262626), surfaceContainerHighest = Color(0xFF2E2E2E),
    surfaceContainer = Color(0xFF1E1E1E),
)

@Composable
fun NoteTheme(content: @Composable () -> Unit) {
    AppTheme.systemDark = isSystemInDarkTheme()
    val scheme = if (AppTheme.isDark) darkScheme else lightScheme
    MaterialTheme(colorScheme = scheme) {
        // Renk verilmemiş Text ve simgeler koyu temada da okunsun (varsayılan siyah)
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides scheme.onBackground, content = content,
        )
    }
}

val Palette = listOf(
    0xFF222222, 0xFF757575, 0xFFD32F2F, 0xFFF57C00, 0xFFFBC02D, 0xFF388E3C,
    0xFF00897B, 0xFF1976D2, 0xFF1A237E, 0xFF7B1FA2, 0xFFE91E63, 0xFF795548,
).map { it.toInt() }

val HighlighterPalette = listOf(
    0xFFFFEB3B, 0xFF8BC34A, 0xFF4DD0E1, 0xFFFF80AB, 0xFFFFB74D, 0xFFB39DDB,
).map { it.toInt() }

/** Dosyadan resim (küçük resim, hata sorusu fotoğrafı); okunamazsa null */
fun loadImage(f: com.xaser.note.io.File): androidx.compose.ui.graphics.ImageBitmap? =
    if (!f.exists()) null
    else runCatching { f.readBytes().decodeToImageBitmap() }.getOrNull()

fun formatDate(t: Long): String {
    val now = com.xaser.note.Dates.local(com.xaser.note.nowMillis())
    val c = com.xaser.note.Dates.local(t)
    return when {
        now.date == c.date -> com.xaser.note.Fmt.date(t, "HH:mm")
        now.year == c.year -> com.xaser.note.Fmt.date(t, "d MMMM")
        else -> com.xaser.note.Fmt.date(t, "d MMM yyyy")
    }
}

/**
 * Kalem simgesi: dik duran kalem gövdesi, ucu seçili renkte.
 * Seçili kalem yukarı kalkık görünür (not uygulamalarındaki kalem kutusu gibi).
 */
@Composable
fun PenIcon(type: PenType, color: Color, selected: Boolean, size: Dp = 40.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val lift = if (selected) 0f else h * 0.16f
        val bodyW = w * 0.34f
        val left = (w - bodyW) / 2
        val bodyColor = Color(0xFFF2F2F2)
        val outline = Color(0xFFBDBDBD)
        val tipTop = h * 0.30f + lift
        val bottom = h * 1.05f
        when (type) {
            PenType.BALLPOINT, PenType.PENCIL, PenType.FOUNTAIN -> {
                val body = Path().apply {
                    moveTo(left, bottom); lineTo(left, tipTop + h * 0.12f)
                    lineTo(w / 2, tipTop - h * 0.14f); lineTo(left + bodyW, tipTop + h * 0.12f)
                    lineTo(left + bodyW, bottom); close()
                }
                drawPath(body, bodyColor); drawPath(body, outline, style = Stroke(1.2f))
                // uç
                val tip = Path().apply {
                    val ty = tipTop - h * 0.14f
                    moveTo(w / 2, ty)
                    lineTo(w / 2 - bodyW * (if (type == PenType.FOUNTAIN) 0.30f else 0.22f), ty + h * 0.11f)
                    lineTo(w / 2 + bodyW * (if (type == PenType.FOUNTAIN) 0.30f else 0.22f), ty + h * 0.11f); close()
                }
                drawPath(tip, if (type == PenType.PENCIL) Color(0xFF5D5D5D) else color)
                drawRect(color, Offset(left, tipTop + h * 0.22f), Size(bodyW, h * 0.07f))
                if (type == PenType.FOUNTAIN) drawLine(Color.White, Offset(w / 2, tipTop - h * 0.1f), Offset(w / 2, tipTop - h * 0.04f), 1.5f)
                if (type == PenType.PENCIL) drawRect(Color(0xFFFFE0B2), Offset(left, tipTop + h * 0.12f), Size(bodyW, h * 0.05f))
            }
            PenType.MARKER, PenType.HIGHLIGHTER -> {
                val bw = bodyW * 1.25f
                val l = (w - bw) / 2
                drawRoundRect(bodyColor, Offset(l, tipTop + h * 0.08f), Size(bw, bottom - tipTop), CornerRadius(4f))
                drawRoundRect(outline, Offset(l, tipTop + h * 0.08f), Size(bw, bottom - tipTop), CornerRadius(4f), style = Stroke(1.2f))
                val tip = Path().apply {
                    if (type == PenType.HIGHLIGHTER) {
                        moveTo(l + bw * 0.2f, tipTop + h * 0.08f); lineTo(l + bw * 0.2f, tipTop - h * 0.06f)
                        lineTo(l + bw * 0.8f, tipTop - h * 0.12f); lineTo(l + bw * 0.8f, tipTop + h * 0.08f)
                    } else {
                        moveTo(l + bw * 0.25f, tipTop + h * 0.08f); lineTo(l + bw * 0.38f, tipTop - h * 0.1f)
                        lineTo(l + bw * 0.62f, tipTop - h * 0.1f); lineTo(l + bw * 0.75f, tipTop + h * 0.08f)
                    }
                    close()
                }
                drawPath(tip, color)
                drawRect(color, Offset(l, tipTop + h * 0.2f), Size(bw, h * 0.07f))
            }
        }
    }
}

@Composable
fun EraserIcon(selected: Boolean, size: Dp = 40.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val lift = if (selected) 0f else h * 0.16f
        val bw = w * 0.42f; val l = (w - bw) / 2
        val top = h * 0.2f + lift
        drawRoundRect(Color(0xFFFFCDD2), Offset(l, top), Size(bw, h * 0.28f), CornerRadius(6f))
        drawRoundRect(Color(0xFFF2F2F2), Offset(l, top + h * 0.24f), Size(bw, h), CornerRadius(4f))
        drawRoundRect(Color(0xFFBDBDBD), Offset(l, top), Size(bw, h), CornerRadius(6f), style = Stroke(1.2f))
    }
}
