# Changelog

All notable changes to NeatInk are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.7.0] — 2026-12-17

### Added
- **Dark mode**: Settings → Appearance lets you pick Device theme, Light or Dark. The theme changes instantly and is remembered.
- **Invert page colors** (Settings → Appearance, off by default): notes show a black page with white ink. Colored pens keep their hue, and exported files are not changed.
- Better support for non-Xiaomi pens, following Android's stylus guidelines: Samsung S Pen, Lenovo, USI and Wacom side buttons, Android 14 stylus button keys, and eraser ends (with an eraser cursor while hovering).

### Fixed
- Palm rejection: a stroke whose touch Android cancels as a palm (Android 13+) is now undone instead of kept, and a pen touch takes over from a stroke a finger or palm started.

## [1.6.0] — 2026-12-04

### Added
- **My Program** (Programım, next to Mistakes on the home screen): build a weekly study schedule like the ones prep schools hand out, with one row per subject and one column per day.
- Subject rows (TYT Matematik, AYT Matematik, Biyoloji, TYT Fizik, AYT Fizik, Kimya, Dil Bilgisi / Sosyal…) can be renamed, recoloured, reordered, added and removed.
- Fill a cell by picking a TYT/AYT topic from the built-in list (suggested by the row's subject, with search) or by typing it, and add a question count.
- Colour any cell like a spreadsheet; long-press a cell to mark it done (✓).
- Optional "Every day" row (e.g. Paragraf 20), student name, prepared-by and a note.
- **Share as .pdx**: a NeatInk-only program file with a file name you choose. Send it over WhatsApp and the student opens it straight in NeatInk; an updated copy of the same program asks whether to update or keep both.
- **Export as PDF** (A4 landscape, colours kept) and import .pdx files from the program list.
- Programs are included in backups.

## [1.5.1] — 2026-12-04

### Fixed
- Rotating the tablet or resizing the window (split screen, freeform) no longer closes the open note.
- Home screen shortcut chips wrap to a new line on narrow screens instead of being cut off.
- The editor toolbar splits into two rows on narrow tablets (under 880dp) so no tool is hidden.
- Chart labels and the page loading text follow the system font size.
- Content no longer slides under the navigation bar, taskbar or camera cutout on any device.

## [1.5.0] — 2026-12-04

### Added
- **Mock exam tracker** (Deneme Takibi, on the home screen): log TYT and AYT (SAY, EA, SÖZ) mock exams with correct, wrong and blank answers per subject; nets are calculated automatically.
- **Summary**: last, average and best net, the change since the previous exam, and a short trend note.
- **Net progress line chart** for the total or any single subject, with a dashed average line; exams below the average are marked in red. Tap a point to open that exam.
- **Donut charts** for the correct/wrong/blank split and for how the net is spread across subjects.
- **Subject comparison**: per-subject correct/wrong/blank bars, ▲/▼ change against previous exams, and a list of subjects below your average.
- Exams are included in backups.

### Fixed
- Rotating the screen no longer closes the Mistakes, YKS, Study and exam tracker screens.

## [1.4.3] — 2026-12-02

### Fixed
- **Blank pages while scrolling**: pages whose cached drawing was dropped by Android are redrawn automatically. Pages no longer stay white until you put down a dot, including newly added lined pages.
- **Flicker while scrolling**: removed the extra hardware layer behind the canvas.
- **Large PDFs**: page images use half the memory, so twice as many fit in the cache. A low-resolution copy shows while the sharp one loads, and neighbouring pages are prepared in advance.

### Added
- **Swipe left/right** with one finger to turn pages.
- **Page scrubber** on the right edge: drag it to move through hundreds of pages quickly, with a page-number bubble.
- **Go to page**: tap the page indicator to jump with a slider or by typing the number, or to the first or last page.
- **Reopen where you left off**: each note opens at the last page you were on.

## [1.4.2] — 2026-11-29

### Added
- **Free pen color selection**: choose any color with a hue and shade picker, alongside the existing palettes.

### Fixed
- Page ink is redrawn when the editor reopens or regains focus, so existing strokes appear without a pen touch.
- Adding a page refreshes the page drawing cache.

## [1.4.1] — 2026-11-28

### Improved
- **Math in digitized images**:
  - superscripts and subscripts are rebuilt from character positions (x², a₁);
  - small characters misread as commas are enlarged and read again;
  - exponents read as a separate line are merged back into their line;
  - fractions are centered on a straight bar, and a bar read as "———" becomes a line;
  - `<=`, `>=`, `!=`, `+-`, `V2` and `TT` become ≤, ≥, ≠, ±, √2 and π;
  - in mostly numeric words, letters that look like digits are fixed (2O19 → 2019);
  - stray marks next to text are dropped.

## [1.4.0] — 2026-11-28

### Added
- **Visual page template picker**: adding a page or changing its template now shows real previews of each template, like the stock notes app.
- New templates: **Small grid** (for math) and **Cornell notes** (cue column, notes area and summary box).

## [1.3.2] — 2026-11-27

### Fixed
- Recognized symbols (+ − = × ÷) now match the size and position of what you drew.

## [1.3.1] — 2026-11-27

### Fixed
- **Math-aware handwriting fixing**:
  - Fractions (a number above a line above another number) are now understood: the bar is straightened, and the numerator and denominator are recognized separately, preferring digits.
  - Long hand-drawn lines are straightened instead of being read as text.
  - **+ − = × ÷** are recognized from their shape, even when written alone.
  - Dots, breves and cedillas stay with their letter, so **ü ö ş ç ğ İ ?** are recognized. A dot added later fixes the letter that is already text (u → ü, s → ş, I → İ).
  - The text to the left on the same line is passed to the recognizer as context.
- The handwriting model follows the app language: Turkish or English.

## [1.3.0] — 2026-11-27

### Added
- **Study screen**:
  - exam countdown (default: YKS 2027, TYT on 19 June 2027; editable);
  - Pomodoro timer with subjects and short/long breaks;
  - a "how many questions?" log after each session;
  - today's and the last 7 days' statistics, and a daily streak;
  - a **net progress chart** built from exam-mode results.
- **Digitize images**: when adding an image, tick *Digitize* to turn its text and numbers into editable text boxes (on-device OCR) and its lines and shapes into pen strokes. Clean shapes snap to circles, rectangles, triangles and lines.
- **YKS calculator** (Turkish UI): nets, TYT / SAY / EA / SÖZ raw and placement scores with OBP, estimated ranking from 2025 placement data, and the score needed for a target ranking.
- Contributing guide, code of conduct, security policy, issue and pull-request templates, and a CI workflow.

## [1.2.0] — 2026-11-27

### Added
- **Mistake notebook**: save cut questions without your solution, tag them by subject and topic, review them, and jump back to the source page.
- **Exam mode**: stopwatch with time limit, answer sheet, answer key, correct/wrong/blank counts and net score (YKS / LGS), and sending wrong answers to the mistake notebook.
- **Hide solutions → solve again**, then keep or discard the new attempt.
- **Backup & restore** of all notes as a `.zip` file.

## [1.1.1] — 2026-11-27

### Changed
- The app is renamed from "Not" to **NeatInk**.

## [1.1.0] — 2026-11-27

### Added
- First public release: five pressure pens, eraser, lasso, shape snapping, PDF import and annotation, solution space, cut question, PDF export, handwriting auto-fix with selectable fonts, Xiaomi pen buttons, English/Turkish UI and an update check.

[1.4.3]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.4.3
[1.4.2]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.4.2
[1.4.1]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.4.1
[1.4.0]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.4.0
[1.3.2]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.3.2
[1.3.1]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.3.1
[1.3.0]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.3.0
[1.2.0]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.2.0
[1.1.1]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.1.1
[1.1.0]: https://github.com/Poyraxx/NeatInk/releases/tag/v1.1.0
