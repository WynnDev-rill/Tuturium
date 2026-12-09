# Graph Report - tuturium-long  (2026-12-08)

## Corpus Check
- 124 files · ~91,815 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 17 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1658 nodes · 4031 edges · 81 communities (51 shown, 30 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 460 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `361a8c98`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .play
- DriveArchive
- ReaderActions.kt
- ReadingPosition
- Library
- Design System: Tuturium
- LibraryV2FlowTest
- steps
- Tuturium
- with
- DocumentImporter.kt
- PlaybackTest.kt
- ModernScreens.kt
- Riset Tuturium
- Alur kode
- LibraryV2
- Tuturium.kt
- with
- benchmark-adaptive-supertonic.py
- .write
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- PdfNarration.kt
- PdfWordSelection.kt
- CloudAccessException
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- DocxPagePreview.kt
- isInLibraryFolder
- OfflineVoices.kt
- ReaderContent
- DocumentImportTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- file
- Theme.kt
- OfflineAudio.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- Pass
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Akselerasi Supertonic 3 di Tuturium
- PdfWordHit
- Tuturium
- Reader.kt
- file
- Audit data, stabilitas, dan transisi Tuturium
- OriginalPdfPages
- ReadingService
- Supertonic adaptif · Tuturium 1.3.17
- instrumentationregistry
- StorageV2
- SynthesizedAudio
- ListeningStats.kt
- README.md
- NarrationPipeline
- .markDirty
- MainActivity
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- ListeningOptions
- GoogleAccountAccess.kt
- isCompatibleCloudAccount
- Updates.kt

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 62 edges
2. `ReadingService` - 57 edges
3. `Section` - 43 edges
4. `Library` - 37 edges
5. `ReaderContent()` - 36 edges
6. `ListeningOptions` - 35 edges
7. `LibraryV2()` - 32 edges
8. `Book` - 30 edges
9. `PreparedSpeech` - 25 edges
10. `Pass` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt

## Import Cycles
- None detected.

## Communities (81 total, 30 thin omitted)

### Community 0 - ".play"
Cohesion: 0.22
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, synthesisRanges()

### Community 1 - "DriveArchive"
Cohesion: 0.13
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 2 - "ReaderActions.kt"
Cohesion: 0.12
Nodes (11): AppearanceChoice(), AppearanceSwitch(), findReaderMatches(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderMatch (+3 more)

### Community 3 - "ReadingPosition"
Cohesion: 0.09
Nodes (16): documentWordEnds(), newReaderPace(), readingTimeline(), playbackTimeCaption(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace (+8 more)

### Community 4 - "Library"
Cohesion: 0.05
Nodes (17): Book, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks(), BookProgressLabel(), bookRows() (+9 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 7 - "steps"
Cohesion: 0.06
Nodes (35): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, TAG, TUTURIUM_STORE_PASSWORD, tag (+27 more)

### Community 8 - "Tuturium"
Cohesion: 0.13
Nodes (15): Aktivasi rilis otomatis (sekali saja), Akun Google dan pembaruan 1.3.6, Build dan pengujian, Desain, Menandatangani dan menerbitkan, Pasang dan gunakan, Pembaruan 1.1.1, Pembaruan 1.3.2 (+7 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (31): concurrency, cancel-in-progress, group, jobs, verify, name, on, pull_request (+23 more)

### Community 10 - "DocumentImporter.kt"
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "PlaybackTest.kt"
Cohesion: 0.06
Nodes (6): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest, UtteranceProgressListener, SupertonicBuffer, ContinuousReadingTest

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "Alur kode"
Cohesion: 0.33
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 16 - "LibraryV2"
Cohesion: 0.39
Nodes (3): FolderStore, FolderEditorV2(), LibraryV2()

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 22 - "ReadingDocument"
Cohesion: 0.18
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "PdfNarration.kt"
Cohesion: 0.11
Nodes (13): cells(), PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE (+5 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.14
Nodes (8): alignPdfHits(), closePdfToken(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 26 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "DocxPagePreview.kt"
Cohesion: 0.11
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 30 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.22
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 32 - "ReaderContent"
Cohesion: 0.28
Nodes (10): Reader(), ReaderContent(), ReaderOptions(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet() (+2 more)

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.18
Nodes (8): Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium, Audit Google dan pembaruan Tuturium 1.3.6, Identitas dan Google Cloud, Temuan, Uji langsung

### Community 35 - "file"
Cohesion: 0.21
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 40 - "release-notes.md"
Cohesion: 0.14
Nodes (13): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+5 more)

### Community 45 - "Pass"
Cohesion: 0.25
Nodes (6): matchPdfWords(), Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (27): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+19 more)

### Community 49 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "PdfWordHit"
Cohesion: 0.11
Nodes (12): offlineWordCues(), layoutLines(), PdfLine, nearestPdfWord(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits() (+4 more)

### Community 51 - "Tuturium"
Cohesion: 0.13
Nodes (9): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu() (+1 more)

### Community 52 - "Reader.kt"
Cohesion: 0.14
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 53 - "file"
Cohesion: 0.17
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 54 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.40
Nodes (5): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan

### Community 55 - "OriginalPdfPages"
Cohesion: 0.22
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), activateIndonesianVoice(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 62 - "StorageV2"
Cohesion: 0.20
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 64 - "SynthesizedAudio"
Cohesion: 0.50
Nodes (3): NarrationAudioCache, AudioCue, SynthesizedAudio

### Community 67 - "ListeningStats.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 71 - "NarrationPipeline"
Cohesion: 0.22
Nodes (7): excluding(), NarrationPipeline, PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, PdfNarrationTest

### Community 74 - ".markDirty"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.08
Nodes (6): formatPlaybackSpeed(), ReaderPlaybackBar(), isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 82 - "ListeningOptions"
Cohesion: 0.07
Nodes (14): MediaReadingCaption, Cue, forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech() (+6 more)

### Community 83 - "GoogleAccountAccess.kt"
Cohesion: 0.15
Nodes (4): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), GoogleAccessRegressionTest

### Community 102 - "Updates.kt"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

## Knowledge Gaps
- **6 isolated node(s):** `DECORATION`, `FOOTER`, `FOOTNOTE`, `HEADER`, `MARGIN` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 420 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `DriveArchive`, `ReadingPosition`, `Library`, `LibraryV2FlowTest`, `DocumentImporter.kt`, `PlaybackTest.kt`, `LibraryV2`, `.write`, `PdfNarration.kt`, `DocxPagePreview.kt`, `ReaderContent`, `Pass`, `ListeningScreens.kt`, `Reader.kt`, `ReadingService`, `instrumentationregistry`, `NarrationPipeline`, `TuturiumAccountScreen.kt`, `ListeningOptions`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Are the 37 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 37 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DECORATION`, `FOOTER`, `FOOTNOTE` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DriveArchive` be split into smaller, more focused modules?**
  _Cohesion score 0.1339031339031339 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `.play`, `ReadingPosition`, `NarrationPipeline`, `PlaybackTest.kt`, `ListeningScreens.kt`, `Alur kode`, `ListeningOptions`, `ReadingDocument`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `ReaderActions.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11965811965811966 - nodes in this community are weakly interconnected._