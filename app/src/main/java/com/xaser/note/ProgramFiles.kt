package com.xaser.note

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.content.FileProvider
import com.xaser.note.model.StudyProgram
import java.io.File
import java.io.OutputStream

/** Çalışma programı dosyaları: .pdx okuma / yazma, PDF çizimi, paylaşma */
object ProgramFiles {
    const val PDX_MIME = "application/x-neatink-program"

    /** Gelen dosya: PDF mi, NeatInk programı mı? Programsa çözülmüş hâlini döndürür, PDF'se null */
    fun readIncoming(context: Context, uri: Uri): Incoming {
        val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        if (bytes.size >= 4 && String(bytes, 0, 4, Charsets.ISO_8859_1) == "%PDF") return Incoming.Pdf
        return runCatching { Incoming.Program(StudyProgram.fromPdx(String(bytes, Charsets.UTF_8))) }.getOrElse { Incoming.Unknown }
    }

    sealed class Incoming {
        object Pdf : Incoming()
        object Unknown : Incoming()
        class Program(val program: StudyProgram) : Incoming()
    }

    fun write(context: Context, p: StudyProgram, pdf: Boolean, out: OutputStream) {
        if (pdf) writePdf(context, p, out) else out.write(p.toPdx().toByteArray(Charsets.UTF_8))
    }

    /** cache/export altına yazıp paylaşım menüsünü açar (WhatsApp vb.) */
    fun share(context: Context, p: StudyProgram, name: String, pdf: Boolean) {
        val dir = File(context.cacheDir, "export").apply { mkdirs() }
        dir.listFiles()?.forEach { if (it.name.endsWith(".pdx") || it.name.startsWith("program_")) it.delete() }
        val f = File(dir, name + if (pdf) ".pdf" else "." + StudyProgram.EXT)
        f.outputStream().use { write(context, p, pdf, it) }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            // .pdx için genel tür: WhatsApp belge olarak gönderir, dosya adı ve uzantı korunur
            type = if (pdf) "application/pdf" else "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, p.title)
            // Paylaşım menüsü önizlemesi de dosyayı okuyabilsin
            clipData = android.content.ClipData.newRawUri(f.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, L("Programı gönder", "Send schedule")).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    // ------------------------------------------------------------ PDF

    private const val W = 842f   // A4 yatay (pt)
    private const val H = 595f
    private const val M = 24f

    fun writePdf(context: Context, p: StudyProgram, out: OutputStream) {
        val doc = PdfDocument()
        val nameW = 92f
        val dayW = (W - 2 * M - nameW) / StudyProgram.DAYS
        val line = Paint().apply { color = 0xFFB0B0B0.toInt(); style = Paint.Style.STROKE; strokeWidth = 0.6f }
        val fill = Paint().apply { style = Paint.Style.FILL }
        val titleP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 17f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF1C1C1C.toInt() }
        val subP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9f; color = 0xFF666666.toInt() }
        val headP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8.5f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF1C1C1C.toInt() }
        val cellP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8f; color = 0xFF1C1C1C.toInt() }
        val doneP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF2E7D32.toInt() }

        fun layout(text: CharSequence, paint: TextPaint, w: Float) =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, (w - 6).toInt().coerceAtLeast(10))
                .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).build()

        fun cellText(text: String, count: String): CharSequence = SpannableStringBuilder().apply {
            append(text)
            if (count.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                val s = length
                append(if (count.all { it.isDigit() }) count + L(" soru", " Qs") else count)
                setSpan(StyleSpan(Typeface.BOLD), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(ForegroundColorSpan(0xFFE65100.toInt()), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        // Satırlar: (ad, ad rengi, hücreler: (yazı, renk, yapıldı))
        class PRow(val name: String, val color: Int, val cells: List<Triple<CharSequence, Int, Boolean>>)
        val rows = buildList {
            if (p.daily.isNotBlank()) add(PRow(L("Her gün", "Every day"), 0, List(StudyProgram.DAYS) { Triple(p.daily as CharSequence, 0, false) }))
            p.rows.forEach { r -> add(PRow(r.name, r.color, r.cells.map { Triple(cellText(it.text, it.count), it.color, it.done) })) }
        }

        var pageNo = 0
        var page: PdfDocument.Page? = null
        var y = 0f

        fun drawBox(c: android.graphics.Canvas, x: Float, top: Float, w: Float, h: Float, bg: Int) {
            val r = RectF(x, top, x + w, top + h)
            if (bg != 0) { fill.color = bg; c.drawRect(r, fill) }
            c.drawRect(r, line)
        }
        fun drawCentered(c: android.graphics.Canvas, l: StaticLayout, x: Float, top: Float, w: Float, h: Float) {
            c.save(); c.translate(x + 3, top + (h - l.height) / 2); l.draw(c); c.restore()
        }

        fun newPage() {
            page?.let { doc.finishPage(it) }
            pageNo++
            val pg = doc.startPage(PdfDocument.PageInfo.Builder(W.toInt(), H.toInt(), pageNo).create())
            page = pg
            val c = pg.canvas
            y = M
            val t = layout(p.title.ifBlank { StudyProgram.DEFAULT_TITLE }, titleP, W - 2 * M)
            c.save(); c.translate(M, y); t.draw(c); c.restore(); y += t.height + 2
            val range = Fmt.date(p.day(0), "d MMM") + " – " + Fmt.date(p.day(StudyProgram.DAYS - 1), "d MMM yyyy")
            val sub = listOfNotNull(
                p.student.takeIf { it.isNotBlank() }?.let { L("Öğrenci: ", "Student: ") + it },
                p.author.takeIf { it.isNotBlank() }?.let { L("Hazırlayan: ", "Prepared by: ") + it },
                range,
            ).joinToString("   ·   ")
            val s = layout(sub, subP, W - 2 * M)
            c.save(); c.translate(M, y); s.draw(c); c.restore(); y += s.height + 8
            // Gün başlıkları
            val hh = 30f
            drawBox(c, M, y, nameW, hh, 0xFFEFEFEF.toInt())
            drawCentered(c, layout(L("DERS", "SUBJECT"), headP, nameW), M, y, nameW, hh)
            for (i in 0 until StudyProgram.DAYS) {
                val x = M + nameW + i * dayW
                drawBox(c, x, y, dayW, hh, 0xFFEFEFEF.toInt())
                val d = p.day(i)
                drawCentered(c, layout(Fmt.date(d, "EEEE").uppercase() + "\n" + Fmt.date(d, "d MMM"), headP, dayW), x, y, dayW, hh)
            }
            y += hh
        }

        newPage()
        for (r in rows) {
            val nameL = layout(r.name, headP, nameW)
            val cellLs = r.cells.map { layout(it.first, cellP, dayW - 8) }
            val h = maxOf(34f, nameL.height + 10f, (cellLs.maxOfOrNull { it.height } ?: 0) + 12f)
            if (y + h > H - M) newPage()
            val c = page!!.canvas
            drawBox(c, M, y, nameW, h, if (r.color != 0) r.color else 0xFFF5F5F5.toInt())
            drawCentered(c, nameL, M, y, nameW, h)
            r.cells.forEachIndexed { i, cell ->
                val x = M + nameW + i * dayW
                drawBox(c, x, y, dayW, h, cell.second)
                drawCentered(c, cellLs[i], x + 1, y, dayW - 8, h)
                if (cell.third) c.drawText("✓", x + dayW - 10, y + 10, doneP)
            }
            y += h
        }
        if (p.note.isNotBlank()) {
            val n = layout(p.note, cellP.apply { textSize = 9f }, W - 2 * M)
            if (y + 10 + n.height > H - M) newPage()
            val c = page!!.canvas
            c.save(); c.translate(M, y + 10); n.draw(c); c.restore()
        }
        // Altbilgi
        page?.canvas?.drawText("NeatInk", W - M - 34, H - 10, subP)
        page?.let { doc.finishPage(it) }
        doc.writeTo(out)
        doc.close()
    }
}
