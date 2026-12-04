package com.xaser.note.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.backhandler.BackHandler
import com.xaser.note.Dates
import com.xaser.note.Fmt
import com.xaser.note.L
import com.xaser.note.model.ProgramCell
import com.xaser.note.model.ProgramRow
import com.xaser.note.model.StudyProgram
import com.xaser.note.model.YksTopics
import com.xaser.note.nowMillis
import com.xaser.note.showMessage

/** Dışarıdan gelen .pdx dosyaları ve açılacak program */
object ProgramInbox {
    /** Açılması istenen program kimliği (içe aktarma sonrası) */
    var openId by mutableStateOf<String?>(null)
    /** Aynı kimlikli program cihazda zaten varken gelen dosya: ne yapılacağı sorulur */
    var conflict by mutableStateOf<StudyProgram?>(null)

    fun receive(p: StudyProgram) {
        val store = AppState.programs
        val old = store.get(p.id)
        when {
            old == null -> { store.put(p); openId = p.id; showMessage(L("Program içe aktarıldı", "Program imported")) }
            old.toJson().toString() == p.toJson().toString() -> openId = p.id
            else -> conflict = p
        }
    }
}

/** Hücre ve satır işaret renkleri (açık tonlar, üstündeki yazı okunur kalsın) */
val ProgramColors = listOf(
    0xFFFFF59D, 0xFFFFCC80, 0xFFEF9A9A, 0xFFF8BBD0, 0xFFCE93D8, 0xFF9FA8DA,
    0xFF90CAF9, 0xFF80DEEA, 0xFFA5D6A7, 0xFFDCE775, 0xFFBCAAA4, 0xFFE0E0E0,
).map { it.toInt() }

private val Line = Color(0xFFD6D6D6)
private val HeadBg = Color(0xFFEFEFEF)
private val Done = Color(0xFF2E7D32)

private fun dayHead(t: Long) = Fmt.date(t, "EEEE")
private fun dayDate(t: Long) = Fmt.date(t, "d MMM")
private fun range(p: StudyProgram) = Fmt.date(p.day(0), "d MMM") + " – " + Fmt.date(p.day(StudyProgram.DAYS - 1), "d MMM yyyy")
private fun defaultFileName(p: StudyProgram) =
    StudyProgram.safeName(listOf(p.title, p.student).filter { it.isNotBlank() }.joinToString(" - "))

// ================================================================ Program listesi

/** Programım: hazırlanan / gelen haftalık çalışma programları */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProgramScreen(onBack: () -> Unit) {
    val store = AppState.programs
    var version by remember { mutableIntStateOf(0) }
    var deleting by remember { mutableStateOf<StudyProgram?>(null) }
    val openId = ProgramInbox.openId
    val open = openId?.let { store.get(it) }

    if (open != null) {
        key(open.id) { ProgramEditor(open, onBack = { ProgramInbox.openId = null; version++ }) }
    } else {
        BackHandler { onBack() }
        @Suppress("UNUSED_EXPRESSION") version
        Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, L("Geri", "Back")) }
                Text(L("Programım", "My Schedule"), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                Host.onImportProgram?.let { imp ->
                    TextButton(onClick = imp) {
                        Icon(Icons.Outlined.FileUpload, null, tint = AccentDark, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("İçe aktar", "Import"), color = AccentDark, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Row(
                    Modifier.clip(RoundedCornerShape(20.dp)).background(Accent)
                        .clickable { val p = StudyProgram(); store.put(p); ProgramInbox.openId = p.id }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(L("Yeni program", "New schedule"), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
            if (store.programs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(80.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(L("Henüz program yok", "No schedules yet"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(
                            L("Yeni program'a bas, derslere günlere göre konu ve soru sayısı yaz. Hazırladığın programı .pdx ya da PDF olarak gönderebilirsin; " +
                                "sana gönderilen .pdx dosyası NeatInk ile açılır.",
                                "Tap New schedule and fill in topics and question counts per day. Send it as a .pdx file or PDF; " +
                                    ".pdx files you receive open in NeatInk."),
                            color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 460.dp).padding(top = 6.dp),
                        )
                    }
                }
            } else Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                store.programs.forEach { p ->
                    val filled = p.rows.sumOf { r -> r.cells.count { !it.isEmpty } }
                    val done = p.rows.sumOf { r -> r.cells.count { it.done } }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White)
                            .clickable { ProgramInbox.openId = p.id }.padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF3E0)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CalendarMonth, null, tint = AccentDark)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.title.ifBlank { StudyProgram.DEFAULT_TITLE }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOf(p.student, p.author.takeIf { it.isNotBlank() }?.let { L("Hazırlayan: ", "By: ") + it }, range(p))
                                    .filter { !it.isNullOrBlank() }.joinToString(" · "),
                                fontSize = 13.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            if (filled > 0) Text(L("$done / $filled görev yapıldı", "$done / $filled tasks done"), fontSize = 13.sp,
                                color = if (done == filled) Done else TextSecondary)
                        }
                        IconButton(onClick = {
                            val c = p.copy(newId = true).apply { title = this.title + L(" (kopya)", " (copy)"); updated = nowMillis() }
                            store.put(c); version++
                        }) { Icon(Icons.Outlined.ContentCopy, L("Kopyala", "Duplicate"), tint = TextSecondary) }
                        IconButton(onClick = { deleting = p }) { Icon(Icons.Outlined.Delete, L("Sil", "Delete"), tint = TextSecondary) }
                    }
                }
            }
        }
    }

    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(L("Program silinsin mi?", "Delete this schedule?")) },
            text = { Text(p.title + " · " + range(p)) },
            confirmButton = { TextButton({ store.remove(p.id); deleting = null; version++ }) { Text(L("Sil", "Delete"), color = Color(0xFFD32F2F)) } },
            dismissButton = { TextButton({ deleting = null }) { Text(L("İptal", "Cancel")) } },
        )
    }
    ProgramInbox.conflict?.let { p ->
        AlertDialog(
            onDismissRequest = { ProgramInbox.conflict = null },
            title = { Text(L("Bu program zaten var", "This schedule already exists")) },
            text = { Text(L("\"${p.title}\" cihazda var. Gelen dosyayla güncellensin mi, yoksa ayrı bir kopya olarak mı eklensin?",
                "\"${p.title}\" is already on this device. Replace it with the received file, or add it as a separate copy?")) },
            confirmButton = { TextButton({ store.put(p); ProgramInbox.conflict = null; ProgramInbox.openId = p.id; version++ }) { Text(L("Güncelle", "Replace"), color = Accent) } },
            dismissButton = {
                TextButton({
                    val c = p.copy(newId = true); store.put(c); ProgramInbox.conflict = null; ProgramInbox.openId = c.id; version++
                }) { Text(L("Kopya ekle", "Add copy")) }
            },
        )
    }
}

@Composable
private fun key(k: Any, content: @Composable () -> Unit) = androidx.compose.runtime.key(k) { content() }

// ================================================================ Program tablosu

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProgramEditor(p: StudyProgram, onBack: () -> Unit) {
    BackHandler { onBack() }
    val store = AppState.programs
    var version by remember { mutableIntStateOf(0) }
    var cellEdit by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var rowEdit by remember { mutableStateOf<Int?>(null) }
    var addRow by remember { mutableStateOf(false) }
    var infoEdit by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }

    fun changed() { p.updated = nowMillis(); store.put(p); version++ }

    @Suppress("UNUSED_EXPRESSION") version
    val today = Dates.dayStart(nowMillis())

    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, L("Geri", "Back")) }
            Column(Modifier.weight(1f).clickable { infoEdit = true }) {
                Text(p.title.ifBlank { StudyProgram.DEFAULT_TITLE }, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(p.student.takeIf { it.isNotBlank() }?.let { L("Öğrenci: ", "Student: ") + it },
                        p.author.takeIf { it.isNotBlank() }?.let { L("Hazırlayan: ", "By: ") + it }, range(p))
                        .filterNotNull().joinToString(" · "),
                    fontSize = 13.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { infoEdit = true }) { Icon(Icons.Outlined.Edit, L("Bilgiler", "Details"), tint = TextPrimary) }
            if (Host.onExportProgram != null) Row(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Accent).clickable { exporting = true }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Share, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(L("Dışa aktar", "Export"), color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(
            L("Hücreye dokun: konu, soru sayısı, renk. Basılı tut: yapıldı işareti. Ders adına dokun: adını ya da rengini değiştir.",
                "Tap a cell for topic, question count and color. Long-press to mark it done. Tap a subject to rename or recolor it."),
            fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 2.dp, bottom = 8.dp),
        )

        BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            val nameW = 132.dp
            val dayW: Dp = maxOf(112.dp, (maxWidth - nameW - 2.dp) / StudyProgram.DAYS)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())
                    .navigationBarsPadding().padding(bottom = 24.dp)
            ) {
                Column(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Line, RoundedCornerShape(12.dp))) {
                    // Günler
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        HeadCell(nameW, HeadBg) { Text(L("Ders", "Subject"), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextSecondary) }
                        for (i in 0 until StudyProgram.DAYS) {
                            val d = p.day(i)
                            val isToday = d == today
                            HeadCell(dayW, if (isToday) Color(0xFFFFE0B2) else HeadBg) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(dayHead(d).uppercase(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isToday) AccentDark else TextPrimary, maxLines = 1)
                                    Text(dayDate(d), fontSize = 12.sp, color = TextSecondary)
                                }
                            }
                        }
                    }
                    // Her gün yapılacak iş
                    if (p.daily.isNotBlank()) Row(Modifier.height(IntrinsicSize.Min)) {
                        HeadCell(nameW, HeadBg, Modifier.clickable { infoEdit = true }) {
                            Text(L("Her gün", "Every day"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                        }
                        for (i in 0 until StudyProgram.DAYS) HeadCell(dayW, Color.White, Modifier.clickable { infoEdit = true }) {
                            Text(p.daily, fontSize = 13.sp, color = TextPrimary, textAlign = TextAlign.Center)
                        }
                    }
                    p.rows.forEachIndexed { r, row ->
                        Row(Modifier.height(IntrinsicSize.Min)) {
                            HeadCell(nameW, if (row.color != 0) Color(row.color) else HeadBg, Modifier.clickable { rowEdit = r }, minH = 74.dp) {
                                Text(row.name.ifBlank { "—" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary, textAlign = TextAlign.Center)
                            }
                            row.cells.forEachIndexed { c, cell ->
                                Box(
                                    Modifier.width(dayW).fillMaxHeight().heightIn(min = 74.dp)
                                        .background(if (cell.color != 0) Color(cell.color) else Color.White)
                                        .border(0.5.dp, Line)
                                        .combinedClickable(
                                            onClick = { cellEdit = r to c },
                                            onLongClick = {
                                                if (cell.isEmpty) cellEdit = r to c else { cell.done = !cell.done; changed() }
                                            },
                                        )
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (cell.text.isNotBlank()) Text(cell.text, fontSize = 13.sp, color = TextPrimary, textAlign = TextAlign.Center)
                                        if (cell.count.isNotBlank()) Text(
                                            countLabel(cell.count), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                            color = if (cell.done) Done else AccentDark, textAlign = TextAlign.Center,
                                        )
                                    }
                                    if (cell.done) Box(
                                        Modifier.align(Alignment.TopEnd).size(20.dp).clip(CircleShape).background(Done),
                                        contentAlignment = Alignment.Center,
                                    ) { Icon(Icons.Outlined.Check, L("Yapıldı", "Done"), tint = Color.White, modifier = Modifier.size(14.dp)) }
                                }
                            }
                        }
                    }
                }
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallAction(Icons.Outlined.Add, L("Ders ekle", "Add subject")) { addRow = true }
                    SmallAction(Icons.Outlined.Edit, if (p.daily.isBlank()) L("Her gün satırı ekle", "Add daily row") else L("Bilgileri düzenle", "Edit details")) { infoEdit = true }
                }
                if (p.note.isNotBlank()) Text(
                    p.note, fontSize = 14.sp, color = TextPrimary,
                    modifier = Modifier.padding(top = 12.dp).widthIn(max = 900.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                        .clickable { infoEdit = true }.padding(14.dp),
                )
            }
        }
    }

    cellEdit?.let { (r, c) ->
        val row = p.rows.getOrNull(r)
        if (row == null) cellEdit = null else CellDialog(row.name, dayHead(p.day(c)) + " · " + dayDate(p.day(c)), row.cells[c], { cellEdit = null }) {
            row.cells[c] = it; cellEdit = null; changed()
        }
    }
    rowEdit?.let { r ->
        val row = p.rows.getOrNull(r)
        if (row == null) rowEdit = null else RowDialog(
            row, canUp = r > 0, canDown = r < p.rows.size - 1,
            onDismiss = { rowEdit = null },
            onSave = { name, color -> row.name = name; row.color = color; rowEdit = null; changed() },
            onMove = { d -> val t = r + d; p.rows.add(t, p.rows.removeAt(r)); rowEdit = t; changed() },
            onDelete = { p.rows.removeAt(r); rowEdit = null; changed() },
        )
    }
    if (addRow) RowDialog(ProgramRow(""), canUp = false, canDown = false, isNew = true,
        onDismiss = { addRow = false },
        onSave = { name, color -> p.rows.add(ProgramRow(name, color)); addRow = false; changed() },
        onMove = {}, onDelete = {},
    )
    if (infoEdit) InfoDialog(p, { infoEdit = false }) { infoEdit = false; changed() }
    if (exporting) ExportDialog(p) { exporting = false }
}

private fun countLabel(n: String) = if (n.all { it.isDigit() }) n + L(" soru", " Qs") else n

@Composable
private fun HeadCell(w: Dp, bg: Color, modifier: Modifier = Modifier, minH: Dp = 52.dp, content: @Composable () -> Unit) {
    Box(
        modifier.width(w).fillMaxHeight().heightIn(min = minH).background(bg).border(0.5.dp, Line).padding(6.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun SmallAction(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).border(1.dp, Line, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = AccentDark, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = TextPrimary, fontSize = 14.sp)
    }
}

// ================================================================ Pencereler

@Composable
private fun ChipText(text: String, on: Boolean = false, onClick: () -> Unit) {
    Text(text, color = if (on) Color.White else TextPrimary, fontSize = 13.sp, maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (on) Accent else Color(0xFFF1F1F1))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorRow(selected: Int, onPick: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color.White).border(if (selected == 0) 3.dp else 1.dp, if (selected == 0) Accent else Line, CircleShape)
                .clickable { onPick(0) },
            contentAlignment = Alignment.Center,
        ) { Text("—", color = TextSecondary, fontSize = 13.sp) }
        ProgramColors.forEach { c ->
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Color(c))
                    .border(if (selected == c) 3.dp else 0.dp, if (selected == c) TextPrimary else Color.Transparent, CircleShape)
                    .clickable { onPick(c) }
            )
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, focusedLabelColor = Accent, cursorColor = Accent)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CellDialog(rowName: String, dayLabel: String, initial: ProgramCell, onDismiss: () -> Unit, onSave: (ProgramCell) -> Unit) {
    var text by remember { mutableStateOf(initial.text) }
    var count by remember { mutableStateOf(initial.count) }
    var color by remember { mutableIntStateOf(initial.color) }
    var done by remember { mutableStateOf(initial.done) }
    var picking by remember { mutableStateOf(false) }

    fun append(s: String) { text = if (text.isBlank()) s else text.trimEnd() + " + " + s }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(rowName.ifBlank { L("Hücre", "Cell") }, fontWeight = FontWeight.Bold)
                Text(dayLabel, fontSize = 14.sp, color = TextSecondary)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(text, { text = it }, label = { Text(L("Konu / görev", "Topic / task")) }, colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFE0B2)).clickable { picking = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Add, null, tint = AccentDark, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("TYT / AYT konusu seç", "Pick a TYT / AYT topic"), fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    listOf(L("Konu çalış", "Study topic"), L("Tekrar", "Review"), L("Deneme", "Mock exam"), L("Soru çöz", "Solve questions"))
                        .forEach { ChipText(it) { append(it) } }
                }
                OutlinedTextField(count, { count = it.take(20) }, label = { Text(L("Soru sayısı", "Questions")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("10", "20", "30", "36", "40", "50", "60", "80", "100").forEach { n -> ChipText(n, count == n) { count = if (count == n) "" else n } }
                }
                Text(L("Renk", "Color"), fontWeight = FontWeight.SemiBold, color = TextPrimary)
                ColorRow(color) { color = it }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { done = !done }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(done, { done = it }, colors = CheckboxDefaults.colors(checkedColor = Done))
                    Text(L("Yapıldı", "Done"), color = TextPrimary)
                }
            }
        },
        confirmButton = {
            TextButton({ onSave(ProgramCell(text.trim(), count.trim(), color, done)) }) { Text(L("Kaydet", "Save"), color = Accent, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            Row {
                if (!initial.isEmpty) TextButton({ onSave(ProgramCell()) }) { Text(L("Temizle", "Clear"), color = Color(0xFFD32F2F)) }
                TextButton(onDismiss) { Text(L("İptal", "Cancel")) }
            }
        },
    )
    if (picking) TopicPicker(rowName, { picking = false }) { append(it); picking = false }
}

/** TYT / AYT konu listesinden seçim; satır adına uyan dersler önce gelir */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicPicker(rowName: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val suggested = remember(rowName) { YksTopics.forRow(rowName) }
    val subjects = remember(rowName) { suggested + YksTopics.ALL.filter { it !in suggested } }
    var subject by remember { mutableStateOf(subjects.first()) }
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L("Konu seç", "Pick a topic")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    subjects.forEach { s -> ChipText(s.name, s == subject && query.isBlank()) { subject = s; query = "" } }
                }
                OutlinedTextField(query, { query = it }, label = { Text(L("Tüm konularda ara", "Search all topics")) }, singleLine = true,
                    colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                val items: List<Pair<String, String>> = if (query.isBlank()) subject.topics.map { subject.name to it }
                else YksTopics.ALL.flatMap { s -> s.topics.filter { it.contains(query.trim(), ignoreCase = true) }.map { s.name to it } }
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.forEach { (s, t) -> ChipText(if (query.isBlank()) t else "$t · $s") { onPick(t) } }
                    }
                    if (items.isEmpty()) Text(L("Bulunamadı. Konuyu kendin de yazabilirsin.", "Nothing found. You can also type the topic yourself."), color = TextSecondary)
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onDismiss) { Text(L("Kapat", "Close")) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RowDialog(
    row: ProgramRow, canUp: Boolean, canDown: Boolean, isNew: Boolean = false,
    onDismiss: () -> Unit, onSave: (String, Int) -> Unit, onMove: (Int) -> Unit, onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(row.name) }
    var color by remember { mutableIntStateOf(row.color) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) L("Ders ekle", "Add subject") else L("Dersi düzenle", "Edit subject")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it.take(40) }, label = { Text(L("Ders adı", "Subject name")) }, singleLine = true,
                    colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    YksTopics.ROW_PRESETS.forEach { ChipText(it, name == it) { name = it } }
                }
                Text(L("Renk", "Color"), fontWeight = FontWeight.SemiBold, color = TextPrimary)
                ColorRow(color) { color = it }
                if (!isNew) Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onMove(-1) }, enabled = canUp) { Icon(Icons.Outlined.KeyboardArrowUp, L("Yukarı", "Up")) }
                    IconButton(onClick = { onMove(1) }, enabled = canDown) { Icon(Icons.Outlined.KeyboardArrowDown, L("Aşağı", "Down")) }
                    Spacer(Modifier.weight(1f))
                    TextButton({ confirmDelete = true }) {
                        Icon(Icons.Outlined.Delete, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("Satırı sil", "Delete row"), color = Color(0xFFD32F2F))
                    }
                }
            }
        },
        confirmButton = { TextButton({ onSave(name.trim(), color) }, enabled = name.isNotBlank()) { Text(L("Kaydet", "Save"), color = Accent, fontWeight = FontWeight.SemiBold) } },
        dismissButton = { TextButton(onDismiss) { Text(L("İptal", "Cancel")) } },
    )
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(L("\"${row.name}\" satırı silinsin mi?", "Delete the \"${row.name}\" row?")) },
        text = { Text(L("Bu satırdaki tüm hücreler silinir.", "All cells in this row are deleted.")) },
        confirmButton = { TextButton({ confirmDelete = false; onDelete() }) { Text(L("Sil", "Delete"), color = Color(0xFFD32F2F)) } },
        dismissButton = { TextButton({ confirmDelete = false }) { Text(L("İptal", "Cancel")) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfoDialog(p: StudyProgram, onDismiss: () -> Unit, onSaved: () -> Unit) {
    var title by remember { mutableStateOf(p.title) }
    var student by remember { mutableStateOf(p.student) }
    var author by remember { mutableStateOf(p.author) }
    var daily by remember { mutableStateOf(p.daily) }
    var note by remember { mutableStateOf(p.note) }
    var start by remember { mutableStateOf(p.start) }
    var pickDate by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L("Program bilgileri", "Schedule details")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it.take(80) }, label = { Text(L("Başlık", "Title")) }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(student, { student = it.take(60) }, label = { Text(L("Öğrenci adı", "Student")) }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(author, { author = it.take(60) }, label = { Text(L("Hazırlayan (öğretmen / kurum)", "Prepared by")) }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).border(1.dp, Line, RoundedCornerShape(10.dp)).clickable { pickDate = true }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CalendarMonth, null, tint = AccentDark)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(L("İlk gün", "First day"), fontSize = 12.sp, color = TextSecondary)
                        Text(Fmt.date(start, "d MMMM yyyy, EEEE"), color = TextPrimary)
                    }
                }
                OutlinedTextField(daily, { daily = it.take(60) }, label = { Text(L("Her gün yapılacak (ör. Paragraf 20)", "Every day (e.g. 20 reading questions)")) },
                    singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Paragraf 20", "Paragraf 20 + Problem 20", "Paragraf 30", "Deneme").forEach { s -> ChipText(s, daily == s) { daily = if (daily == s) "" else s } }
                }
                OutlinedTextField(note, { note = it.take(500) }, label = { Text(L("Not (isteğe bağlı)", "Note (optional)")) }, colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = {
            TextButton({
                p.title = title.trim(); p.student = student.trim(); p.author = author.trim(); p.daily = daily.trim()
                p.note = note.trim(); p.start = Dates.dayStart(start); onSaved()
            }) { Text(L("Kaydet", "Save"), color = Accent, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onDismiss) { Text(L("İptal", "Cancel")) } },
    )
    if (pickDate) {
        val st = rememberDatePickerState(initialSelectedDateMillis = Dates.toPicker(start))
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = { TextButton({ st.selectedDateMillis?.let { start = Dates.fromPicker(it, 0) }; pickDate = false }) { Text(L("Tamam", "OK"), color = Accent) } },
            dismissButton = { TextButton({ pickDate = false }) { Text(L("İptal", "Cancel")) } },
        ) { DatePicker(st) }
    }
}

/** Dosya adı + biçim (.pdx / PDF) + paylaş ya da kaydet */
@Composable
private fun ExportDialog(p: StudyProgram, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(defaultFileName(p)) }
    var pdf by remember { mutableStateOf(false) }
    val export = Host.onExportProgram ?: return
    fun go(share: Boolean) { export(p, StudyProgram.safeName(name), pdf, share); onDismiss() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L("Dışa aktar", "Export")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it.take(80) }, label = { Text(L("Dosya adı", "File name")) }, singleLine = true,
                    suffix = { Text(if (pdf) ".pdf" else "." + StudyProgram.EXT, color = TextSecondary) },
                    colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                FormatOption(!pdf, L("NeatInk programı (.pdx)", "NeatInk schedule (.pdx)"),
                    L("Karşı taraf NeatInk ile açar, düzenleyebilir ve renklerle işaretleyebilir.", "Opens in NeatInk, where it can be edited and color-marked.")) { pdf = false }
                FormatOption(pdf, "PDF", L("Her cihazda açılır, yazdırılabilir; düzenlenemez.", "Opens anywhere and prints; not editable.")) { pdf = true }
            }
        },
        confirmButton = {
            Row {
                TextButton({ go(false) }) {
                    Icon(Icons.Outlined.FileDownload, null, modifier = Modifier.size(18.dp), tint = TextPrimary)
                    Spacer(Modifier.width(4.dp)); Text(L("Dosyaya kaydet", "Save to file"), color = TextPrimary)
                }
                TextButton({ go(true) }) {
                    Icon(Icons.Outlined.Share, null, modifier = Modifier.size(18.dp), tint = Accent)
                    Spacer(Modifier.width(4.dp)); Text(L("Paylaş", "Share"), color = Accent, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(L("İptal", "Cancel")) } },
    )
}

@Composable
private fun FormatOption(on: Boolean, title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .border(if (on) 2.dp else 1.dp, if (on) Accent else Line, RoundedCornerShape(12.dp))
            .background(if (on) Color(0xFFFFF3E0) else Color.White).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, if (on) Accent else Line, CircleShape), contentAlignment = Alignment.Center) {
            if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(Accent))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(sub, fontSize = 12.sp, color = TextSecondary)
        }
    }
}
