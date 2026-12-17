package com.xaser.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeUIViewController
import com.xaser.note.model.NoteMeta
import com.xaser.note.model.NoteType
import com.xaser.note.ui.AppState
import com.xaser.note.ui.Bg
import com.xaser.note.ui.ExamLogScreen
import com.xaser.note.ui.HomeScreen
import com.xaser.note.ui.Host
import com.xaser.note.ui.MistakeScreen
import com.xaser.note.ui.NoteTheme
import com.xaser.note.ui.StudyScreen
import com.xaser.note.ui.TextNoteScreen
import com.xaser.note.ui.TextPrimary
import com.xaser.note.ui.TextSecondary
import com.xaser.note.ui.YksScreen
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

/** iOS giriş noktası: Swift tarafı bunu bir UIViewController olarak gösterir */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    Lang.init()
    com.xaser.note.ui.AppTheme.init()
    AppState.init()
    Host.versionName = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
    return ComposeUIViewController {
        NoteTheme {
            Box(
                Modifier.fillMaxSize().background(Bg).windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
            ) {
                IosApp()
                MessageHost()
            }
        }
    }
}

@Composable
private fun IosApp() {
    val store = AppState.store
    @Suppress("UNUSED_EXPRESSION") Lang.current
    var open by remember { mutableStateOf<NoteMeta?>(null) }
    var version by remember { mutableIntStateOf(0) }
    // CI ekran görüntüleri için: "-screen study" gibi bir açılış argümanı doğrudan o ekranı açar
    val start = remember { launchArg("-screen") }
    var mistakesOpen by remember { mutableStateOf(start == "mistakes") }
    var yksOpen by remember { mutableStateOf(start == "yks") }
    var studyOpen by remember { mutableStateOf(start == "study") }
    var examLogOpen by remember { mutableStateOf(start == "exams") }
    var programsOpen by remember { mutableStateOf(start == "programs") }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (start == "settings") Host.openSettings = true
        if (start == "text") { val m = NoteMeta(type = NoteType.TEXT, title = "iPad"); store.add(m); open = m }
    }
    var returnToMistakes by remember { mutableStateOf(false) }

    val current = open
    when {
        current == null && programsOpen -> com.xaser.note.ui.ProgramScreen(onBack = { programsOpen = false; version++ })
        current == null && examLogOpen -> ExamLogScreen(onBack = { examLogOpen = false })
        current == null && studyOpen -> StudyScreen(onBack = { studyOpen = false; version++ })
        current == null && yksOpen -> YksScreen(onBack = { yksOpen = false })
        current == null && mistakesOpen -> MistakeScreen(
            onBack = { mistakesOpen = false; version++ },
            onOpenSource = { id, _ ->
                val m = store.get(id)
                if (m == null) showMessage(L("Kaynak not silinmiş", "The source note was deleted"))
                else { returnToMistakes = true; mistakesOpen = false; open = m }
            },
            onSolve = { showMessage(L("El yazısı notları iPad'de yakında", "Handwritten notes are coming to iPad soon")) },
        )
        current == null -> HomeScreen(
            version = version,
            onOpen = { open = it },
            onNewInk = { showMessage(L("El yazısı notları iPad'de yakında", "Handwritten notes are coming to iPad soon")) },
            onNewText = { f -> val m = NoteMeta(type = NoteType.TEXT, folder = f); store.add(m); open = m },
            onImportPdf = { showMessage(L("PDF içe aktarma iPad'de yakında", "PDF import is coming to iPad soon")) },
            onChanged = { version++ },
            onOpenMistakes = { mistakesOpen = true },
            onOpenYks = { yksOpen = true },
            onOpenStudy = { studyOpen = true },
            onOpenExamLog = { examLogOpen = true },
            onOpenPrograms = { programsOpen = true },
        )
        else -> key(current.id) {
            val back: () -> Unit = {
                if (current.type == NoteType.TEXT && current.title.isBlank() && current.body.isBlank()) store.delete(current.id)
                open = null; version++
                if (returnToMistakes) { returnToMistakes = false; mistakesOpen = true }
            }
            when (current.type) {
                NoteType.TEXT -> TextNoteScreen(current, back)
                else -> ComingSoon(current.title, back)
            }
        }
    }
}

private fun launchArg(name: String): String? {
    val args = platform.Foundation.NSProcessInfo.processInfo.arguments.map { it.toString() }
    val i = args.indexOf(name)
    return if (i >= 0) args.getOrNull(i + 1) else null
}

/** Kalem motoru iOS'a taşınana kadar el yazısı / PDF notları için geçici ekran */
@Composable
private fun ComingSoon(title: String, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title.ifBlank { L("Not", "Note") }, fontSize = 24.sp, color = TextPrimary)
        Text(
            L("Bu not türü iPad'de henüz açılamıyor. El yazısı ve PDF desteği sıradaki sürümde gelecek.",
                "This kind of note can't be opened on iPad yet. Handwriting and PDF support is coming next."),
            color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
        )
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 20.dp)) { Text(L("Geri", "Back")) }
    }
}
