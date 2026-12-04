# NeatInk — handwriting notes & PDF study app for Android tablets (and iPad, in progress)

[![Android CI](https://github.com/Poyraxx/NeatInk/actions/workflows/android.yml/badge.svg)](https://github.com/Poyraxx/NeatInk/actions/workflows/android.yml)
[![iOS](https://github.com/Poyraxx/NeatInk/actions/workflows/ios.yml/badge.svg)](https://github.com/Poyraxx/NeatInk/actions/workflows/ios.yml)
[![Latest release](https://img.shields.io/github/v/release/Poyraxx/NeatInk)](https://github.com/Poyraxx/NeatInk/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![iPadOS 16+ (preview)](https://img.shields.io/badge/iPadOS-16%2B%20preview-lightgrey?logo=apple)
![Offline first](https://img.shields.io/badge/works-offline-orange)

**NeatInk** is an offline-first note-taking app for Android tablets, built for solving test questions with a stylus. It feels like the stock Xiaomi Notes app, plus the things it is missing: **PDF import and annotation** and **automatic cleanup of messy handwriting**.

<p align="center">
  <img src="docs/toolbar.png" alt="Editor toolbar" width="100%"><br>
  <img src="docs/font-picker.png" alt="Font picker for fixed handwriting" width="320">
</p>

## Download

Get the latest APK from the **[Releases page](https://github.com/Poyraxx/NeatInk/releases/latest)** and open it on your tablet. You may need to allow "Install unknown apps" for your file manager or browser.

Requirements: Android 10 (API 29) or newer. Designed for tablets; it also runs on phones.

### iPad (preview)

Each release also has an **unsigned iPad build** (`NeatInk-X.Y.Z-iPad-unsigned.ipa`), built automatically by the iOS workflow. It is an early preview: the home screen, study screen, YKS calculator, mock exam tracker, mistake notebook, study program and text notes work, but the **handwriting editor and PDF features are not on iPad yet**.

There is no App Store version. To install the `.ipa` you have to sign it yourself, for example with [Sideloadly](https://sideloadly.io) on Windows or macOS and a free Apple ID. Apps signed with a free Apple ID must be re-signed every 7 days. Requires iPadOS 16 or newer.

## Features

### Handwriting
- Five pens with pressure support: **ballpoint, fountain pen, pencil, marker, highlighter**. Tap a selected pen again to change its width and color: pick from the palettes or choose **any color** with the hue and shade picker.
- **Stroke eraser** and **area eraser**.
- **Lasso**: move, resize, recolor, copy, cut or delete strokes, images and text.
- **Shapes**: draw a shape and hold the pen still for a moment. It snaps to a clean line, arrow, circle, ellipse, triangle, rectangle or polygon.
- Text boxes, images and unlimited undo/redo.
- Page templates with visual previews: blank, lined, grid, small grid (for math), dotted and Cornell notes.
- **Digitize images**: when adding an image, tick *Digitize*. Text and numbers in the image become editable text boxes (on-device OCR), and its lines and shapes become pen strokes. Clean shapes snap to circles, rectangles, triangles and lines. You can keep the original image behind the result. Math is handled too: superscripts and subscripts (x², a₁), fractions, √, π, ≠ and ± are rebuilt. Symbols such as ≤, ∫ and Σ may still be misread.
- **Palm rejection**: only the pen draws and fingers scroll and zoom. Finger drawing can be turned on.

### Moving through pages
- **Swipe left/right** with one finger to turn pages.
- **Page scrubber** on the right edge: drag it to move through hundreds of pages quickly, with a page-number bubble.
- **Go to page**: tap the page indicator to jump with a slider or by typing the number, or to the first or last page.
- **Reopen where you left off**: each note opens at the last page you were on.
- Rotating the tablet or using split screen / floating windows keeps the open note and screen.

### Handwriting correction
- **Auto-fix (✨)**: when it is on, words and numbers are cleaned up a moment after you stop writing.
- **Long-press ✨** to pick the font used for the fixed text. There are 7 handwriting fonts and 3 plain fonts, all with full Turkish support (ç ğ ı İ ö ş ü).
- Lasso a part of your writing and tap **Fix** to keep it handwritten but neat, or **To text** to turn it into plain typed text. When the recognizer is unsure, you can pick from its top suggestions.
- **Math-aware**: fractions are recognized (the bar is straightened, numerator and denominator read separately), **+ − = × ÷** are recognized from their shape, long lines are straightened instead of read as text, and fixed symbols keep the size and position of what you drew.
- Turkish letters keep their dots and cedillas (**ü ö ş ç ğ İ**); a dot added later fixes the letter that is already text (u → ü, s → ş).
- Uses Google ML Kit Digital Ink Recognition with a Turkish model (English when the app is in English). The model (about 20 MB) is downloaded once and then works **fully offline**.

### PDF study mode
- **Import any PDF.** Each PDF page becomes a page you can write on, and the original file is never changed. Large PDFs with hundreds of pages scroll smoothly: a low-resolution copy shows while the sharp page loads, and neighbouring pages are prepared in advance.
- **Solution space**: extend a page to the right or below to get room for working.
- **Cut question**: select a question on a PDF page. You can copy it to the clipboard, send it to a new note, or append it to the current note.
- **Export as PDF** (share or save) with all your ink, including the extended margins.

### Study tools
- **Mistake notebook**: cut a question you got wrong with ✂ Cut question, then choose **Add to mistakes**. The question is saved *without* your solution, tagged with a subject and topic, and linked to its source page. **Review** shows open questions one by one: mark one as learned, or keep it for next time. You can also jump to the source page or solve it again in a new note.
- **Exam mode** (⏱): a stopwatch with an optional time limit, an answer sheet (A–E or A–D), and an answer key that you can tap in or paste (`ABCDA…`). It counts correct, wrong and blank answers and calculates the **net score** (4 wrong cancel 1 right for YKS, 3 for LGS, or no penalty). There are TYT, AYT and LGS presets. One tap sends all wrong answers to the mistake notebook.
- **Hide solutions → solve again** (👁): hide everything you wrote and solve the page again on a clean copy. When you finish, keep or discard the new attempt; your old solution comes back either way.
- **Study screen**: an exam countdown (default: YKS 2027, TYT on 19 June 2027), a **Pomodoro** timer with subjects and breaks, a quick "how many questions?" log after each session, today's and the last 7 days' statistics, a daily streak, and a **net progress chart** built from your exam-mode results.
- **Mock exam tracker** (Deneme Takibi): log TYT and AYT (SAY, EA, SÖZ) mock exams with correct, wrong and blank answers per subject. Nets are calculated automatically, with a net progress line chart, donut charts for the answer split and per-subject comparison against your average.
- **My Program** (Programım): build a weekly study schedule like the ones prep schools hand out. Each row is a subject (renamable, recolourable, reorderable) and each column a day. Fill a cell by picking a TYT/AYT topic from the built-in list or typing it, add a question count, colour cells like a spreadsheet and long-press to mark them done. An optional "Every day" row covers daily tasks such as Paragraf 20.
  - **Share as `.pdx`**: a NeatInk-only program file with a name you choose. A teacher can prepare a program and send it over WhatsApp; the student taps the file and it opens in NeatInk. If an updated copy of the same program arrives, you can update it or keep both.
  - **Export as PDF** (A4 landscape, colours kept) or import `.pdx` files from the program list.
- **YKS calculator** (Turkish UI only): enter correct and wrong answers per test to get nets, TYT / SAY / EA / SÖZ raw and placement scores (with diploma / OBP), an estimated ranking, and the score needed for a target ranking. It uses 2025 YKS coefficients and 2025 placement data, so results are approximate. The official result is always ÖSYM's.
- **Backup & restore** (Settings ⚙): save all notes, PDFs, the mistake notebook, mock exams and study programs to one `.zip` file. Restoring adds the missing notes and never overwrites existing ones.

### Stylus buttons (Xiaomi / Redmi pens)
- **Tap** the lower button for the next pen and the upper button for the previous pen.
- **Hold** either button to erase while held, just like Xiaomi Notes.

HyperOS normally takes over long-presses of the pen buttons (Quick Note / screenshot) in every app except Xiaomi's own. NeatInk avoids this only while a note is open: it turns on HyperOS's "game mode" flag, which stops the system from using the pen buttons, and turns it off again when you leave the note. This needs one permission that can only be granted over USB, once:

```bash
adb shell pm grant com.xaser.note android.permission.WRITE_SECURE_SETTINGS
```

Without it, taps still work, but long-presses open Xiaomi's Quick Note.

### Other pens (Samsung S Pen, Lenovo, Huawei, USI, Wacom)
Pen input follows Android's stylus guidelines, so any active pen works:
- **Side buttons**: buttons reported as stylus buttons in touch events (Samsung S Pen, Lenovo Precision Pen, USI and Wacom pens) erase while held. Tap once for the next pen, or double-tap to toggle the eraser.
- **Button keys**: pens that send their buttons as keys (Android 14 `STYLUS_BUTTON_PRIMARY / SECONDARY / TERTIARY / TAIL`, or Bluetooth pens whose device name contains "pen" / "stylus") work like the Xiaomi buttons above.
- **Eraser end**: flip a pen with an eraser end (Wacom, USI, Surface-style) to erase; the eraser cursor shows while hovering.
- **Palm rejection**: touches that Android cancels as a palm (Android 13+) are undone instead of left on the page, and a pen touch always takes over from a stroke a finger or palm started.

Air actions (Samsung's remote S Pen gestures) and Huawei's double-tap need the makers' own SDKs and are not supported; Huawei pens still draw and erase normally.

### Other
- Text notes with bullet and to-do lists, folders, pinning, search.
- **English / Turkish** interface (Settings ⚙ on the home screen).
- **Works offline.** The app only goes online in two cases: the one-time handwriting model download, and a single update check at startup. The update check runs only if the tablet is online. If a newer release exists, an "Update available" button links to this page. If you are offline, it does not check at all.

## Building from source

1. Install the Android SDK (platform 37), and use JDK 17 or 21.
2. Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`.
3. Build the APK:

```bash
./gradlew assembleRelease      # APK: app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest    # unit tests
```

The iPad app can only be built on macOS with Xcode. The [iOS workflow](.github/workflows/ios.yml) does this on GitHub's macOS runners: it generates the Xcode project with XcodeGen, builds for the iPad simulator, takes screenshots and produces the unsigned `.ipa`.

Project layout:

| Path | What it does |
|---|---|
| `shared/src/commonMain/` | Code shared by Android and iPad (Kotlin Multiplatform + Compose Multiplatform): models, stores, YKS and exam calculations, and the home, study, YKS, mock exam, mistake, study program, settings and text note screens |
| `shared/src/androidMain/`, `shared/src/iosMain/` | Platform parts of the shared code: file paths, settings, messages; `MainViewController` is the iPad entry point |
| `app/src/main/java/com/xaser/note/ink/` | Android canvas (`InkView`), pens, erasers, lasso, shape snapping, stylus buttons |
| `app/src/main/java/com/xaser/note/pdf/` | PDF import, page rendering cache, PDF export |
| `app/src/main/java/com/xaser/note/recognition/` | ML Kit handwriting recognition and text placement |
| `app/src/main/java/com/xaser/note/ui/` | Android-only screens: the note editor and exam panel |
| `app/src/main/java/com/xaser/note/ProgramFiles.kt` | `.pdx` files, study program PDF export and sharing |
| `iosApp/` | iPad app shell (SwiftUI + XcodeGen `project.yml`) |
| `version.json` | Latest version info, read by the in-app update check |

### Publishing a new version
1. Increase `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Build the release APK and attach it to a new GitHub release. When the release is published, the iOS workflow builds the unsigned iPad `.ipa` and attaches it to the same release.
3. Update `version.json` with the same `versionCode` and `versionName`. Installed apps will show the update button the next time they start online.

Keep the application ID (`com.xaser.note`) and the signing key the same. Then new versions install over old ones, and each device keeps its own notes.

## Credits

- Handwriting recognition: [Google ML Kit Digital Ink Recognition](https://developers.google.com/ml-kit/vision/digital-ink-recognition); image text recognition: [ML Kit Text Recognition v2](https://developers.google.com/ml-kit/vision/text-recognition/v2)
- Fonts (SIL Open Font License 1.1): Kalam, Caveat, Patrick Hand, Architects Daughter, Shadows Into Light Two, Sriracha and Dancing Script, from [Google Fonts](https://fonts.google.com). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## License

The app's source code is released under the [MIT License](LICENSE). Bundled fonts keep their own SIL Open Font License, and ML Kit is subject to Google's terms. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Contributing

Contributions are welcome! Please read the [contributing guide](CONTRIBUTING.md) and the [code of conduct](CODE_OF_CONDUCT.md). To report a security issue, see [SECURITY.md](SECURITY.md). Release notes are in [CHANGELOG.md](CHANGELOG.md).
