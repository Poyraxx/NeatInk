package com.xaser.note

import com.xaser.note.data.jfile
import com.xaser.note.data.saveBitmap
import com.xaser.note.data.saveThumb
import com.xaser.note.data.add
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import com.xaser.note.model.NoteMeta
import com.xaser.note.model.NoteType
import com.xaser.note.pdf.PdfImporter
import com.xaser.note.ui.AppState
import com.xaser.note.ui.EditorScreen
import com.xaser.note.ui.HomeScreen
import com.xaser.note.ui.NoteTheme
import com.xaser.note.ui.TextNoteScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var incomingPdf by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AndroidPlatform.init(this)
        Lang.init()
        com.xaser.note.ui.AppTheme.init()
        AppState.init()
        com.xaser.note.ui.EditorDeps.init(this)
        com.xaser.note.ui.Host.versionName = UpdateChecker.currentVersionName(this)
        // Önceki oturumdan açık kalmış olabilir
        com.xaser.note.ink.XiaomiPenKeys.disable(this)
        handleIntent(intent)
        setContent {
            NoteTheme {
                // Durum/gezinme çubuğu simgeleri temaya uysun; pencere zemini de (geçişlerde beyaz parlama olmasın)
                val dark = com.xaser.note.ui.AppTheme.isDark
                LaunchedEffect(dark) {
                    androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                    window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(com.xaser.note.ui.Bg.toArgb()))
                }
                // Alt/yan sistem çubukları (3 tuşlu gezinme, tablet görev çubuğu) ve kamera
                // çentiği hiçbir cihazda içeriğin üstüne binmesin. Üst boşluğu ekranlar kendisi bırakır.
                Box(
                    Modifier.fillMaxSize().background(com.xaser.note.ui.Bg).windowInsetsPadding(
                        WindowInsets.systemBars.union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    )
                ) { App(incomingPdf) { incomingPdf = null } }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (com.xaser.note.ink.InkView.current != null) com.xaser.note.ink.XiaomiPenKeys.enable(this)
    }

    override fun onPause() {
        // Uygulamadan çıkınca Xiaomi kalem kısayolları normale dönsün
        com.xaser.note.ink.XiaomiPenKeys.disable(this)
        super.onPause()
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (com.xaser.note.ink.InkView.current?.handleKey(event) == true) return true
        return super.dispatchKeyEvent(event)
    }

    private fun handleIntent(i: Intent?) {
        if (i?.action == Intent.ACTION_VIEW && i.data != null) incomingPdf = i.data
    }
}

@Composable
private fun App(incomingPdf: Uri?, consumeIncoming: () -> Unit) {
    val context = LocalContext.current
    val store = AppState.store
    val scope = rememberCoroutineScope()
    // İnternet varsa bir kez güncelleme kontrolü (yoksa hiç denemez)
    LaunchedEffect(Unit) { UpdateChecker.checkOnce(context) }
    // Dil değişince tüm ekran yeniden çizilsin
    @Suppress("UNUSED_EXPRESSION") Lang.current
    // Açık not, etkinlik yeniden oluşturulsa da (çoklu pencere, sistem kapatıp açması) kaybolmasın
    var openId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var open by remember { mutableStateOf(openId?.let { store.get(it) }) }
    androidx.compose.runtime.SideEffect { openId = open?.id }
    var version by remember { mutableIntStateOf(0) }
    var pendingFolder by remember { mutableStateOf("") }
    var mistakesOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var yksOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var studyOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var examLogOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var programsOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    /** Not açılınca kaydırılacak sayfa (hata defterinden "kaynağa git") */
    var openPage by remember { mutableIntStateOf(-1) }
    /** Not kapanınca hata defterine geri dön */
    var returnToMistakes by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }

    fun importPdf(uri: Uri, folder: String) {
        if (importing) return
        importing = true
        Toast.makeText(context, L("PDF içe aktarılıyor…", "Importing PDF…"), Toast.LENGTH_SHORT).show()
        scope.launch {
            val meta = NoteMeta(title = PdfImporter.displayName(context, uri), type = NoteType.PDF, folder = folder)
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val doc = PdfImporter.import(context, uri, store.pdfFile(meta.id).jfile)
                    store.saveDoc(meta.id, doc)
                }.isSuccess
            }
            importing = false
            if (ok) { store.add(meta); version++; open = meta }
            else { store.dir(meta.id).deleteRecursively(); Toast.makeText(context, L("PDF açılamadı (şifreli veya bozuk olabilir)", "Could not open PDF (it may be encrypted or damaged)"), Toast.LENGTH_LONG).show() }
        }
    }

    fun toast(s: String) = Toast.makeText(context, s, Toast.LENGTH_LONG).show()
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openOutputStream(uri)!!.use { com.xaser.note.data.Backup.export(store, it) } }.isSuccess
            }
            toast(if (ok) L("Yedek kaydedildi", "Backup saved") else L("Yedek alınamadı", "Backup failed"))
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val r = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri)!!.use { com.xaser.note.data.Backup.import(store, AppState.mistakes, it, context.cacheDir, AppState.study, AppState.examLog, AppState.programs) } }
            }
            r.onSuccess { toast(L("${it.notes} not ve ${it.mistakes} hata sorusu geri yüklendi", "Restored ${it.notes} notes and ${it.mistakes} mistakes")); version++ }
             .onFailure { toast(L("Geri yüklenemedi: ", "Restore failed: ") + (it.message ?: "")) }
        }
    }
    // Ortak ayarlar penceresindeki yedekleme düğmeleri
    com.xaser.note.ui.Host.onBackup = {
        backupLauncher.launch("NeatInk-" + Fmt.date(nowMillis(), "yyyy-MM-dd") + ".zip")
    }
    com.xaser.note.ui.Host.onRestore = {
        restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream", "application/x-zip-compressed"))
    }

    // Çalışma programı: dosyaya kaydet (.pdx / PDF), paylaş, içe aktar
    var pendingExport by remember { mutableStateOf<com.xaser.note.model.StudyProgram?>(null) }
    var pendingPdf by remember { mutableStateOf(false) }
    fun saveProgramTo(uri: Uri?) {
        val p = pendingExport ?: return
        pendingExport = null
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openOutputStream(uri)!!.use { ProgramFiles.write(context, p, pendingPdf, it) } }.isSuccess
            }
            toast(if (ok) L("Program kaydedildi", "Schedule saved") else L("Kaydedilemedi", "Could not save"))
        }
    }
    val savePdx = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { saveProgramTo(it) }
    val saveProgramPdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { saveProgramTo(it) }
    fun openProgramFile(uri: Uri) {
        scope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { ProgramFiles.readIncoming(context, uri) }.getOrDefault(ProgramFiles.Incoming.Unknown) }
            when (r) {
                is ProgramFiles.Incoming.Program -> { open = null; programsOpen = true; com.xaser.note.ui.ProgramInbox.receive(r.program) }
                ProgramFiles.Incoming.Pdf -> { open = null; importPdf(uri, "") }
                ProgramFiles.Incoming.Unknown -> toast(L("Bu dosya açılamadı (NeatInk programı ya da PDF değil)", "Could not open this file (not a NeatInk schedule or PDF)"))
            }
        }
    }
    val importProgram = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) openProgramFile(uri) }
    com.xaser.note.ui.Host.onExportProgram = { p, name, pdf, share ->
        if (share) runCatching { ProgramFiles.share(context, p, name, pdf) }.onFailure { toast(L("Paylaşılamadı", "Could not share")) }
        else {
            pendingExport = p; pendingPdf = pdf
            if (pdf) saveProgramPdf.launch("$name.pdf") else savePdx.launch(name + "." + com.xaser.note.model.StudyProgram.EXT)
        }
    }
    com.xaser.note.ui.Host.onImportProgram = { importProgram.launch(arrayOf("*/*")) }

    val pickPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importPdf(uri, pendingFolder)
    }

    LaunchedEffect(incomingPdf) {
        // PDF ya da .pdx çalışma programı (içeriğe bakarak ayırt edilir)
        incomingPdf?.let { consumeIncoming(); openProgramFile(it) }
    }

    val current = open
    if (current == null && programsOpen) {
        com.xaser.note.ui.ProgramScreen(onBack = { programsOpen = false; version++ })
    } else if (current == null && examLogOpen) {
        com.xaser.note.ui.ExamLogScreen(onBack = { examLogOpen = false })
    } else if (current == null && studyOpen) {
        com.xaser.note.ui.StudyScreen(onBack = { studyOpen = false; version++ })
    } else if (current == null && yksOpen) {
        com.xaser.note.ui.YksScreen(onBack = { yksOpen = false })
    } else if (current == null && mistakesOpen) {
        com.xaser.note.ui.MistakeScreen(
            onBack = { mistakesOpen = false; version++ },
            onOpenSource = { id, page ->
                val m = store.get(id)
                if (m == null) Toast.makeText(context, L("Kaynak not silinmiş", "The source note was deleted"), Toast.LENGTH_SHORT).show()
                else { openPage = page; returnToMistakes = true; mistakesOpen = false; open = m }
            },
            onSolve = { mk ->
                // Soruyu yeni bir el yazısı notuna koy
                val m = NoteMeta(title = listOf(mk.subject, mk.topic).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { L("Soru", "Question") },
                    type = NoteType.INK)
                store.add(m)
                val name = store.newImageName()
                AppState.mistakes.imageFile(mk).copyTo(store.imageFile(m.id, name), overwrite = true)
                val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeFile(store.imageFile(m.id, name).absolutePath, o)
                val w = 900f; val h = w * o.outHeight / maxOf(1, o.outWidth)
                val page = com.xaser.note.model.Page(baseHeight = maxOf(com.xaser.note.model.A4_HEIGHT, h + 600f))
                page.images.add(com.xaser.note.model.ImageItem(name, 50f, 50f, w, h))
                store.saveDoc(m.id, com.xaser.note.model.InkDocument(mutableListOf(page)))
                openPage = -1; returnToMistakes = true; mistakesOpen = false; open = m
            },
        )
    } else if (current == null) {
        HomeScreen(
            version = version,
            onOpen = { open = it },
            onNewInk = { f -> val m = NoteMeta(type = NoteType.INK, folder = f); store.add(m); open = m },
            onNewText = { f -> val m = NoteMeta(type = NoteType.TEXT, folder = f); store.add(m); open = m },
            onImportPdf = { f -> pendingFolder = f; pickPdf.launch(arrayOf("application/pdf")) },
            onChanged = { version++ },
            onOpenMistakes = { mistakesOpen = true },
            onOpenYks = { yksOpen = true },
            onOpenStudy = { studyOpen = true },
            onOpenExamLog = { examLogOpen = true },
            onOpenPrograms = { programsOpen = true },
        )
    } else key(current.id) {
        val back: () -> Unit = {
            // Boş metin notlarını tutma
            if (current.type == NoteType.TEXT && current.title.isBlank() && current.body.isBlank()) store.delete(current.id)
            open = null; openPage = -1; version++
            if (returnToMistakes) { returnToMistakes = false; mistakesOpen = true }
        }
        when (current.type) {
            NoteType.TEXT -> TextNoteScreen(current, back)
            else -> EditorScreen(current, openPage, back) { open = it; openPage = -1; version++ }
        }
    }
}
