package com.xaser.note.ui

import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xaser.note.L
import com.xaser.note.model.ExamStats
import com.xaser.note.model.MockExam
import com.xaser.note.model.Yks
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil

private val Good = Color(0xFF43A047)
private val Bad = Color(0xFFE53935)
private val Empty = Color(0xFFBDBDBD)
private val Track = Color(0xFFEFEFEF)
/** Ders renkleri (daire grafiği ve çizgiler) */
private val SubjectColors = listOf(
    Color(0xFFFF9800), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFF8E24AA),
    Color(0xFFE53935), Color(0xFF00ACC1), Color(0xFF6D4C41), Color(0xFFFDD835),
)

private fun n2(d: Double) = if (abs(d - Math.rint(d)) < 0.001) Math.rint(d).toLong().toString() else "%.2f".format(Locale.forLanguageTag("tr"), d)
private fun signed(d: Double) = (if (d >= 0) "▲ " else "▼ ") + n2(abs(d))
private fun shortDate(t: Long) = SimpleDateFormat("dd.MM", Locale.getDefault()).format(Date(t))
private fun longDate(t: Long) = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag(if (com.xaser.note.Lang.isEnglish) "en" else "tr")).format(Date(t))

/**
 * Deneme takibi: deneme sonuçlarını (doğru / yanlış / boş) gir, eski denemelerle karşılaştır,
 * ortalamanın altında kalan dersleri gör; çizgi, daire ve çubuk grafikler.
 */
@Composable
fun ExamLogScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    BackHandler { onBack() }
    val store = AppState.examLog
    val prefs = remember { ctx.getSharedPreferences("yks", 0) }
    var kind by remember { mutableStateOf(prefs.getString("log_kind", "TYT") ?: "TYT") }
    var version by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<MockExam?>(null) }
    var deleting by remember { mutableStateOf<MockExam?>(null) }
    /** Grafikte seçili ders (null = toplam) */
    var subject by remember { mutableStateOf<String?>(null) }
    /** Ayrıntısı gösterilen deneme (null = son deneme) */
    var selectedId by remember { mutableStateOf<String?>(null) }

    @Suppress("UNUSED_EXPRESSION") version
    val stats = ExamStats(store.ofKind(kind))
    val shown = stats.list.firstOrNull { it.id == selectedId } ?: stats.last
    if (subject != null && stats.list.firstOrNull()?.tests?.none { it.key == subject } != false) subject = null

    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, L("Geri", "Back")) }
            Text(L("Deneme Takibi", "Mock Exams"), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
            Row(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Accent).clickable { editing = MockExam(kind = kind) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text(L("Deneme ekle", "Add exam"), color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MockExam.KINDS.forEach { k ->
                val n = store.ofKind(k).size
                Chip(MockExam.kindLabel(k) + if (n > 0) " ($n)" else "", kind == k) {
                    kind = k; subject = null; selectedId = null; prefs.edit().putString("log_kind", k).apply()
                }
            }
        }

        if (stats.count == 0) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Outlined.Insights, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(80.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(L("Henüz ${MockExam.kindLabel(kind)} denemesi yok", "No ${MockExam.kindLabel(kind)} exams yet"),
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(L("Deneme ekle'ye bas, her dersin doğru ve yanlışını gir. Netlerin, ortalaman ve grafiklerin burada çıkar.",
                        "Tap Add exam and enter correct and wrong answers per subject. Your nets, averages and charts appear here."),
                        color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 420.dp).padding(top = 6.dp))
                }
            }
        } else BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > 820.dp
            val left: @Composable () -> Unit = {
                SummaryCard(stats)
                Spacer(Modifier.height(12.dp))
                TrendCard(stats, subject, shown, { subject = it }) { selectedId = it.id }
                Spacer(Modifier.height(12.dp))
                SubjectCompareCard(stats, shown!!)
            }
            val right: @Composable () -> Unit = {
                ExamDetailCard(stats, shown!!, { editing = it.copyForEdit() }, { deleting = it })
                Spacer(Modifier.height(12.dp))
                ExamListCard(stats, shown.id) { selectedId = it.id }
            }
            if (wide) Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1.15f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 20.dp)) { left() }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 20.dp)) { right() }
            } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).navigationBarsPadding().padding(bottom = 20.dp)) {
                left(); Spacer(Modifier.height(12.dp)); right()
            }
        }
    }

    editing?.let { e ->
        ExamEditDialog(e, isNew = store.exams.none { it.id == e.id }, onDismiss = { editing = null }) { saved ->
            store.put(saved); editing = null; selectedId = saved.id
            if (saved.kind != kind) { kind = saved.kind; prefs.edit().putString("log_kind", kind).apply() }
            version++
        }
    }
    deleting?.let { e ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(L("Deneme silinsin mi?", "Delete this exam?")) },
            text = { Text((e.name.ifBlank { MockExam.kindLabel(e.kind) }) + " · " + longDate(e.time)) },
            confirmButton = { TextButton({ store.remove(e.id); deleting = null; selectedId = null; version++ }) { Text(L("Sil", "Delete"), color = Bad) } },
            dismissButton = { TextButton({ deleting = null }) { Text(L("İptal", "Cancel")) } },
        )
    }
}

private fun MockExam.copyForEdit() = MockExam(id, time, name, kind, LinkedHashMap(answers))

@Composable
private fun Chip(text: String, on: Boolean, onClick: () -> Unit) {
    Text(text, color = if (on) Color.White else TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (on) Accent else Color(0xFFEBEBEB))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp))
}

@Composable
private fun SmallChip(text: String, on: Boolean, color: Color, onClick: () -> Unit) {
    Text(text, color = if (on) Color.White else TextPrimary, fontSize = 13.sp, maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (on) color else Color(0xFFF1F1F1))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp))
}

@Composable
private fun CardBox(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) { content() }
}

@Composable
private fun CardTitle(t: String, sub: String? = null) {
    Text(t, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
    if (sub != null) Text(sub, fontSize = 12.sp, color = TextSecondary)
}

// ---------------------------------------------------------------- Özet

@Composable
private fun SummaryCard(s: ExamStats) {
    val last = s.last!!
    CardBox {
        CardTitle(L("Özet", "Summary"), L("${s.count} deneme · toplam net", "${s.count} exams · total net"))
        Spacer(Modifier.height(10.dp))
        Row {
            Stat(L("Son", "Last"), n2(last.totalNet), AccentDark, Modifier.weight(1f))
            Stat(L("Ortalama", "Average"), n2(s.average(null)), TextPrimary, Modifier.weight(1f))
            Stat(L("En iyi", "Best"), n2(s.best(null)), Good, Modifier.weight(1f))
            val ch = s.change(null)
            Stat(L("Değişim", "Change"), ch?.let { signed(it) } ?: "—", when { ch == null -> TextSecondary; ch >= 0 -> Good; else -> Bad }, Modifier.weight(1f))
        }
        val vs = s.vsOthers(last, null)
        val tr = s.trend(null)
        val msg = buildList {
            if (vs != null) add(
                if (vs >= 0) L("Son deneme diğerlerinin ortalamasından ${n2(vs)} net yukarıda.", "Last exam is ${n2(vs)} nets above your other exams' average.")
                else L("Son deneme diğerlerinin ortalamasından ${n2(-vs)} net aşağıda.", "Last exam is ${n2(-vs)} nets below your other exams' average."),
            )
            if (tr != null) add(
                when {
                    tr > 0.25 -> L("Son denemelerde yükselişte: deneme başına ≈ +${n2(tr)} net.", "Rising lately: about +${n2(tr)} nets per exam.")
                    tr < -0.25 -> L("Son denemelerde düşüşte: deneme başına ≈ −${n2(-tr)} net.", "Falling lately: about −${n2(-tr)} nets per exam.")
                    else -> L("Son denemelerde netlerin sabit.", "Your nets have been steady lately.")
                },
            )
        }
        if (msg.isNotEmpty()) Text(msg.joinToString(" "), fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun Stat(label: String, value: String, color: Color, modifier: Modifier) {
    Column(modifier) {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

// ---------------------------------------------------------------- Çizgi grafiği

@Composable
private fun TrendCard(s: ExamStats, subject: String?, shown: MockExam?, onSubject: (String?) -> Unit, onPick: (MockExam) -> Unit) {
    val tests = s.list.first().tests
    val values = s.series(subject)
    val maxQ = if (subject == null) tests.sumOf { it.questions } else tests.first { it.key == subject }.questions
    val avg = s.average(subject)
    CardBox {
        CardTitle(L("Net gelişimi", "Net progress"), L("Kesikli çizgi: ortalama · noktaya dokun: o denemeyi aç", "Dashed line: average · tap a point to open that exam"))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallChip(L("Toplam", "Total"), subject == null, Accent) { onSubject(null) }
            tests.forEachIndexed { i, t -> SmallChip(t.name, subject == t.key, SubjectColors[i % SubjectColors.size]) { onSubject(t.key) } }
        }
        val lineColor = if (subject == null) Accent else SubjectColors[tests.indexOfFirst { it.key == subject } % SubjectColors.size]
        LineChart(values, s.list.map { shortDate(it.time) }, avg, maxQ.toDouble(), lineColor, s.list.indexOfFirst { it.id == shown?.id }) { onPick(s.list[it]) }
        Row(Modifier.padding(top = 8.dp)) {
            Text(L("Ortalama ", "Average ") + n2(avg), fontSize = 13.sp, color = TextSecondary, modifier = Modifier.weight(1f))
            Text(L("En iyi ", "Best ") + n2(s.best(subject)), fontSize = 13.sp, color = Good, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text(L("En düşük ", "Lowest ") + n2(s.worst(subject)), fontSize = 13.sp, color = Bad, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun LineChart(values: List<Double>, labels: List<String>, avg: Double, maxQ: Double, color: Color, selected: Int, onPick: (Int) -> Unit) {
    // Eksen: 0'dan (ya da en düşük negatif netten) en yüksek nete biraz pay bırakarak
    val hi = (values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
    val top0 = minOf(maxQ, niceCeil(hi * 1.15)).coerceAtLeast(hi)
    val bottom0 = minOf(0.0, values.minOrNull() ?: 0.0)
    // Tam sayı adımlar (5, 10, 20, 25...) — 22,50 gibi garip eksen değerleri olmasın
    val tick = niceStep((top0 - bottom0) / 4)
    val top = ceil(top0 / tick) * tick
    val bottom = kotlin.math.floor(bottom0 / tick) * tick
    val label = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 30f; this.color = android.graphics.Color.GRAY } }
    val valuePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 30f; isFakeBoldText = true; textAlign = Paint.Align.CENTER } }
    Canvas(
        Modifier.fillMaxWidth().height(230.dp).pointerInput(values.size) {
            detectTapGestures { o ->
                if (values.isEmpty()) return@detectTapGestures
                val left = 66.dp.toPx(); val right = size.width - 30.dp.toPx()
                val i =if (values.size == 1) 0 else ((o.x - left) / (right - left) * (values.size - 1)).let { Math.round(it) }.coerceIn(0, values.size - 1)
                onPick(i)
            }
        },
    ) {
        // Izgara çizgileri eksenden (gridL) başlar, noktalar biraz içeriden (left..right)
        // Yazı boyutu ekran yoğunluğuna göre: her tablette aynı görünsün
        label.textSize = 12.sp.toPx(); valuePaint.textSize = 13.sp.toPx()
        val gridL = 44.dp.toPx(); val gridR = size.width - 8.dp.toPx()
        val left = 66.dp.toPx(); val right = size.width - 30.dp.toPx()
        val topY = 22.dp.toPx(); val botY = size.height - 26.dp.toPx()
        fun px(i: Int) = if (values.size == 1) (left + right) / 2 else left + (right - left) * i / (values.size - 1)
        fun py(v: Double) = (botY - (v - bottom) / (top - bottom) * (botY - topY)).toFloat()
        val nc = drawContext.canvas.nativeCanvas
        // Izgara
        val steps = Math.round((top - bottom) / tick).toInt()
        for (k in 0..steps) {
            val v = bottom + tick * k
            val y = py(v)
            drawLine(Track, Offset(gridL, y), Offset(gridR, y), 1.dp.toPx())
            nc.drawText(n2(v), 4.dp.toPx(), y + label.textSize / 3f, label)
        }
        // Ortalama
        drawLine(Color(0xFF9E9E9E), Offset(gridL, py(avg)), Offset(gridR, py(avg)), 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
        // Alan + çizgi
        if (values.size > 1) {
            val area = Path().apply {
                moveTo(px(0), botY); values.forEachIndexed { i, v -> lineTo(px(i), py(v)) }; lineTo(px(values.size - 1), botY); close()
            }
            drawPath(area, color.copy(alpha = 0.12f))
            val line = Path().apply { values.forEachIndexed { i, v -> if (i == 0) moveTo(px(i), py(v)) else lineTo(px(i), py(v)) } }
            drawPath(line, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        }
        // Noktalar: ortalamanın üstü yeşil, altı kırmızı; seçili deneme büyük
        val step = if (values.size <= 1) Float.MAX_VALUE else (right - left) / (values.size - 1)
        val every = maxOf(1, ceil(70.dp.toPx() / step).toInt())
        values.forEachIndexed { i, v ->
            val c = if (v >= avg) Good else Bad
            val r = if (i == selected) 7.dp.toPx() else 5.dp.toPx()
            drawCircle(Color.White, r + 2.dp.toPx(), Offset(px(i), py(v)))
            drawCircle(c, r, Offset(px(i), py(v)))
            if (i == selected || values.size <= 8) {
                valuePaint.color = c.toArgb()
                nc.drawText(n2(v), px(i), py(v) - 10.dp.toPx(), valuePaint)
            }
            if (i % every == 0 || i == values.size - 1) {
                label.textAlign = Paint.Align.CENTER
                nc.drawText(labels[i], px(i), size.height - 4.dp.toPx(), label)
                label.textAlign = Paint.Align.LEFT
            }
        }
    }
}

private fun niceStep(raw: Double): Double {
    if (raw <= 0) return 1.0
    val mag = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(raw)))
    val n = raw / mag
    val m = when { n <= 1 -> 1.0; n <= 2 -> 2.0; n <= 2.5 && mag >= 10 -> 2.5; n <= 5 -> 5.0; else -> 10.0 }
    return (m * mag).coerceAtLeast(1.0)
}

private fun niceCeil(v: Double): Double = when {
    v <= 10 -> ceil(v)
    v <= 50 -> ceil(v / 5) * 5
    else -> ceil(v / 10) * 10
}

// ---------------------------------------------------------------- Ders karşılaştırma (çubuk)

@Composable
private fun SubjectCompareCard(s: ExamStats, exam: MockExam) {
    CardBox {
        CardTitle(L("Dersler: bu deneme ve ortalaman", "Subjects: this exam vs your average"),
            L("Renkli çubuk bu deneme, gri çizgi diğer denemelerinin ortalaması", "Colored bar is this exam, grey mark is your other exams' average"))
        Spacer(Modifier.height(8.dp))
        val others = s.list.filter { it.id != exam.id }
        exam.tests.forEach { t ->
            val net = exam.net(t.key)
            val avg = if (others.isEmpty()) null else others.map { it.net(t.key) }.average()
            val diff = avg?.let { net - it }
            Column(Modifier.padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t.name, fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(n2(net) + " / ${t.questions}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    if (diff != null) Text("  " + signed(diff), fontSize = 13.sp, color = if (diff >= -0.001) Good else Bad,
                        modifier = Modifier.width(78.dp), textAlign = TextAlign.End)
                }
                Canvas(Modifier.fillMaxWidth().height(14.dp).padding(top = 4.dp)) {
                    val w = size.width; val h = size.height
                    drawRoundRect(Track, size = Size(w, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2))
                    val f = (net / t.questions).coerceIn(0.0, 1.0).toFloat()
                    val c = if (diff == null || diff >= -0.001) Good else Bad
                    if (f > 0) drawRoundRect(c, size = Size(w * f, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2))
                    if (avg != null) {
                        val x = (w * (avg / t.questions).coerceIn(0.0, 1.0)).toFloat()
                        drawLine(Color(0xFF424242), Offset(x, -3f), Offset(x, h + 3f), 3.dp.toPx())
                    }
                }
            }
        }
        val below = s.belowAverage(exam)
        if (below.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFEBEE)).padding(12.dp)) {
                Text(L("Ortalamanın altında kalan dersler", "Below your average"), fontWeight = FontWeight.SemiBold, color = Bad)
                below.forEach { (t, d) -> Text("• ${t.name}: ${n2(-d)} " + L("net düşük", "nets lower"), fontSize = 14.sp, color = TextPrimary) }
            }
        } else if (others.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(L("Bu denemede hiçbir ders ortalamanın altında değil 👏", "No subject is below your average in this exam 👏"),
                color = Good, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ---------------------------------------------------------------- Deneme ayrıntısı (daire grafikleri)

@Composable
private fun ExamDetailCard(s: ExamStats, e: MockExam, onEdit: (MockExam) -> Unit, onDelete: (MockExam) -> Unit) {
    CardBox {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.name.ifBlank { MockExam.kindLabel(e.kind) }, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(longDate(e.time) + " · " + MockExam.kindLabel(e.kind), fontSize = 12.sp, color = TextSecondary)
            }
            IconButton({ onEdit(e) }) { Icon(Icons.Outlined.Edit, L("Düzenle", "Edit"), tint = TextSecondary) }
            IconButton({ onDelete(e) }) { Icon(Icons.Outlined.DeleteOutline, L("Sil", "Delete"), tint = TextSecondary) }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Doğru / yanlış / boş dağılımı
            Donut(
                listOf(e.totalCorrect.toDouble() to Good, e.totalWrong.toDouble() to Bad, e.totalBlank.toDouble() to Empty),
                n2(e.totalNet), L("net", "net"), Modifier.size(150.dp),
            )
            Column(Modifier.weight(1f)) {
                Legend(Good, L("Doğru", "Correct"), e.totalCorrect, e.totalQuestions)
                Legend(Bad, L("Yanlış", "Wrong"), e.totalWrong, e.totalQuestions)
                Legend(Empty, L("Boş", "Blank"), e.totalBlank, e.totalQuestions)
                val vs = s.vsOthers(e, null)
                if (vs != null) Text(L("Ortalamaya göre ", "Vs average ") + signed(vs), color = if (vs >= 0) Good else Bad,
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
                val acc = if (e.totalCorrect + e.totalWrong == 0) null else e.totalCorrect * 100.0 / (e.totalCorrect + e.totalWrong)
                if (acc != null) Text(L("İsabet %", "Accuracy ") + "%.0f".format(acc) + L("", "%"), fontSize = 13.sp, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(L("Netlerin derslere dağılımı", "How your nets split by subject"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Donut(e.tests.mapIndexed { i, t -> e.net(t.key).coerceAtLeast(0.0) to SubjectColors[i % SubjectColors.size] },
                "${e.tests.size}", L("ders", "subjects"), Modifier.size(120.dp), thickness = 20.dp)
            Column(Modifier.weight(1f)) {
                e.tests.forEachIndexed { i, t ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(SubjectColors[i % SubjectColors.size]))
                        Text("  " + t.name, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(n2(e.net(t.key)), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        // Ders ders doğru / yanlış / boş yığılmış çubuklar
        Text(L("Ders ders doğru · yanlış · boş", "Correct · wrong · blank per subject"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        e.tests.forEach { t ->
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(t.name, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(110.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Canvas(Modifier.weight(1f).height(16.dp)) {
                    val q = t.questions.toFloat()
                    var x = 0f
                    listOf(e.correct(t.key) to Good, e.wrong(t.key) to Bad, e.blank(t) to Empty).forEach { (n, c) ->
                        val w = size.width * (n.coerceAtLeast(0) / q).coerceAtMost(1f)
                        if (w > 0) drawRect(c, Offset(x, 0f), Size(minOf(w, size.width - x), size.height))
                        x += w
                    }
                }
                Text("${e.correct(t.key)}/${e.wrong(t.key)}/${e.blank(t)}", fontSize = 12.sp, color = TextSecondary,
                    modifier = Modifier.width(66.dp), textAlign = TextAlign.End)
            }
        }
    }
}

@Composable
private fun Legend(c: Color, name: String, n: Int, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(c))
        Text("  $name", fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text("$n", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(if (total > 0) "  %" + (n * 100 / total) else "", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
    }
}

/** Halka (daire) grafiği; ortada büyük değer ve küçük açıklama */
@Composable
private fun Donut(parts: List<Pair<Double, Color>>, center: String, caption: String, modifier: Modifier, thickness: Dp = 24.dp) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) { drawDonut(parts, thickness.toPx()) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(center, fontSize = if (thickness > 22.dp) 24.sp else 18.sp, fontWeight = FontWeight.Bold)
            Text(caption, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

private fun DrawScope.drawDonut(parts: List<Pair<Double, Color>>, th: Float) {
    val total = parts.sumOf { it.first }
    val d = minOf(size.width, size.height) - th
    val tl = Offset((size.width - d) / 2, (size.height - d) / 2)
    if (total <= 0) { drawArc(Track, 0f, 360f, false, tl, Size(d, d), style = Stroke(th)); return }
    var start = -90f
    val gap = if (parts.count { it.first > 0 } > 1) 1.5f else 0f
    parts.forEach { (v, c) ->
        if (v <= 0) return@forEach
        val sweep = (v / total * 360).toFloat()
        drawArc(c, start + gap / 2, (sweep - gap).coerceAtLeast(0.5f), false, tl, Size(d, d), style = Stroke(th))
        start += sweep
    }
}

// ---------------------------------------------------------------- Deneme listesi

@Composable
private fun ExamListCard(s: ExamStats, selectedId: String, onPick: (MockExam) -> Unit) {
    CardBox {
        CardTitle(L("Tüm denemeler", "All exams"), L("Dokun: ayrıntı ve grafiklerde göster", "Tap to show its details and charts"))
        Spacer(Modifier.height(6.dp))
        val avg = s.average(null)
        s.list.asReversed().forEach { e ->
            val sel = e.id == selectedId
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (sel) Color(0xFFFFF3E0) else Color.Transparent)
                    .clickable { onPick(e) }.padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(e.name.ifBlank { MockExam.kindLabel(e.kind) }, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal)
                    Text(longDate(e.time) + " · ${e.totalCorrect}D ${e.totalWrong}Y ${e.totalBlank}B", fontSize = 12.sp, color = TextSecondary)
                }
                Text(n2(e.totalNet), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (e.totalNet >= avg) Good else Bad)
            }
        }
    }
}

// ---------------------------------------------------------------- Ekle / düzenle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamEditDialog(initial: MockExam, isNew: Boolean, onDismiss: () -> Unit, onSave: (MockExam) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var kind by remember { mutableStateOf(initial.kind) }
    var time by remember { mutableStateOf(initial.time) }
    var pickDate by remember { mutableStateOf(false) }
    val inp = remember {
        mutableStateMapOf<String, String>().apply {
            initial.answers.forEach { (k, v) -> put(k + "_d", if (v.first == 0 && v.second == 0) "" else v.first.toString()); put(k + "_y", if (v.first == 0 && v.second == 0) "" else v.second.toString()) }
        }
    }
    fun build() = MockExam(initial.id, time, name.trim(), kind, linkedMapOf<String, Pair<Int, Int>>().apply {
        MockExam.testsFor(kind).forEach { t -> put(t.key, (inp[t.key + "_d"]?.toIntOrNull() ?: 0) to (inp[t.key + "_y"]?.toIntOrNull() ?: 0)) }
    })
    val draft = build()
    val bad = draft.invalidTests()
    val anyInput = MockExam.testsFor(kind).any { !inp[it.key + "_d"].isNullOrEmpty() || !inp[it.key + "_y"].isNullOrEmpty() }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth(0.94f).clip(RoundedCornerShape(22.dp)).background(Bg).imePadding().padding(18.dp),
        ) {
            Text(if (isNew) L("Deneme ekle", "Add exam") else L("Denemeyi düzenle", "Edit exam"), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Field(name, L("Deneme adı (örn. 3D TYT-5)", "Exam name (e.g. Mock TYT 5)"), Modifier.weight(1f)) { name = it.take(60) }
                    Spacer(Modifier.width(8.dp))
                    Text(longDate(time), fontSize = 15.sp, color = AccentDark, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White).clickable { pickDate = true }.padding(horizontal = 12.dp, vertical = 11.dp))
                }
                if (isNew) Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MockExam.KINDS.forEach { k -> Chip(MockExam.kindLabel(k), kind == k) { kind = k } }
                }
                Row(Modifier.padding(top = 12.dp, bottom = 2.dp)) {
                    Text(L("Ders", "Subject"), fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                    listOf(L("Doğru", "Correct"), L("Yanlış", "Wrong"), L("Boş", "Blank"), "Net").forEach {
                        Text(it, fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(if (it == "Net") 58.dp else 62.dp))
                    }
                }
                MockExam.testsFor(kind).forEach { t ->
                    val wrongTotal = t in bad
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (wrongTotal) L("${t.questions} sorudan fazla!", "More than ${t.questions}!") else L("${t.questions} soru", "${t.questions} questions"),
                                fontSize = 11.sp, color = if (wrongTotal) Bad else TextSecondary)
                        }
                        Num(inp[t.key + "_d"].orEmpty(), "0") { inp[t.key + "_d"] = it }
                        Spacer(Modifier.width(4.dp))
                        Num(inp[t.key + "_y"].orEmpty(), "0") { inp[t.key + "_y"] = it }
                        Text("${draft.blank(t)}", fontSize = 15.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
                        Text(n2(draft.net(t.key)), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End,
                            color = if (wrongTotal) Bad else TextPrimary, modifier = Modifier.width(58.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(L("Toplam net ", "Total net ") + n2(draft.totalNet) + "  ·  ${draft.totalCorrect}D ${draft.totalWrong}Y ${draft.totalBlank}B",
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onDismiss) { Text(L("İptal", "Cancel")) }
                TextButton({ onSave(build()) }, enabled = bad.isEmpty() && anyInput) {
                    Text(L("Kaydet", "Save"), color = if (bad.isEmpty() && anyInput) Accent else TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (pickDate) {
        // DatePicker UTC gece yarısı verir; yerel saatte aynı günün öğlesine çevir
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val local = Calendar.getInstance().apply { timeInMillis = time }
        utc.clear(); utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        val st = rememberDatePickerState(initialSelectedDateMillis = utc.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton({
                    st.selectedDateMillis?.let { ms ->
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = ms }
                        time = Calendar.getInstance().apply {
                            clear(); set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH), 12, 0)
                        }.timeInMillis
                    }
                    pickDate = false
                }) { Text(L("Tamam", "OK"), color = Accent) }
            },
            dismissButton = { TextButton({ pickDate = false }) { Text(L("İptal", "Cancel")) } },
        ) { DatePicker(st) }
    }
}

@Composable
private fun Field(v: String, hint: String, modifier: Modifier, onChange: (String) -> Unit) {
    Box(modifier.height(44.dp).clip(RoundedCornerShape(10.dp)).background(Color.White).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
        if (v.isEmpty()) Text(hint, color = Color(0xFFBDBDBD), fontSize = 15.sp, maxLines = 1)
        BasicTextField(v, onChange, singleLine = true, textStyle = TextStyle(fontSize = 15.sp, color = TextPrimary), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Num(v: String, hint: String, onChange: (String) -> Unit) {
    Box(Modifier.width(58.dp).height(40.dp).clip(RoundedCornerShape(10.dp)).background(Color.White), contentAlignment = Alignment.Center) {
        if (v.isEmpty()) Text(hint, color = Color(0xFFCCCCCC), fontSize = 16.sp)
        BasicTextField(
            v, { s -> onChange(s.filter(Char::isDigit).take(2)) }, singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = TextPrimary, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
        )
    }
}
