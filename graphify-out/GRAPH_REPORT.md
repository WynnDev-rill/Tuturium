# Graph Report - tuturium-done-update  (2026-12-04)

## Corpus Check
- 119 files · ~88,080 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 17 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1585 nodes · 3860 edges · 82 communities (49 shown, 33 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 430 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `746a1c6d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OfflineAudio.kt
- Tuturium.kt
- PdfNarration.kt
- DocxPagePreview.kt
- Library
- Design System: Tuturium
- MainActivity
- steps
- Tuturium
- with
- .play
- SupertonicBuffer
- ModernScreens.kt
- Riset Tuturium
- PdfWordHit
- DocumentImporter.kt
- Reader.kt
- with
- benchmark-adaptive-supertonic.py
- SynthesizedAudio
- Pass
- Benchmark Supertonic 3 · Tuturium 1.3.12
- Akselerasi Supertonic 3 di Tuturium
- PdfWordSelection.kt
- CloudAccessException
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- TuturiumCloud
- isInLibraryFolder
- OfflineVoices.kt
- ReaderContent
- Audit data, stabilitas, dan transisi Tuturium
- ReaderPlaybackBar
- ReadingDocument
- LibraryV2
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- BookActions
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- LibraryScreenV2.kt
- ReaderLayout
- ReaderSheetsV2.kt
- TuturiumMenus.kt
- NarrationOpus.kt
- pdfHighlightWords
- OriginalPdfPages
- file
- ReadingService
- ReaderVoiceParityTest.kt
- Supertonic adaptif · Tuturium 1.3.17
- bookRows
- LongPdfImportTest.kt
- formatPlaybackTime
- countDocumentWords
- .findsNearestWordOnSameLineButNotAcrossPage
- GoogleAccessRegressionTest
- IndonesianNumbers.kt
- README.md
- Alur kode
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- GoogleAccountAccess.kt
- ListeningOptions
- PlaybackTest.kt
- .write
- PlaybackNoCrashTest.kt
- PdfContentKind
- Updates.kt
- isCompatibleCloudAccount
- UtteranceProgressListener
- instrumentationregistry

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 61 edges
2. `ReadingService` - 57 edges
3. `Section` - 39 edges
4. `Library` - 37 edges
5. `ListeningOptions` - 35 edges
6. `ReaderContent()` - 34 edges
7. `LibraryV2()` - 32 edges
8. `Book` - 30 edges
9. `PreparedSpeech` - 25 edges
10. `Tuturium()` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `NarrationPipeline`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt

## Import Cycles
- None detected.

## Communities (82 total, 33 thin omitted)

### Community 1 - "Tuturium.kt"
Cohesion: 0.13
Nodes (5): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 2 - "PdfNarration.kt"
Cohesion: 0.17
Nodes (7): cells(), layoutLines(), PdfContentSpan, PdfLine, PdfNarrationPlan, PdfNarrationStore, Key

### Community 4 - "Library"
Cohesion: 0.12
Nodes (6): Book, Bookmark, Library, estimatedReadingSpeed(), hasPosition(), readingSpeed()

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

### Community 10 - ".play"
Cohesion: 0.31
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 12 - "SupertonicBuffer"
Cohesion: 0.20
Nodes (5): SupertonicBuffer, synthesisThreadCount(), findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (7): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Suara lokal 1.3.8

### Community 15 - "PdfWordHit"
Cohesion: 0.19
Nodes (10): excluding(), NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, alignPdfHits() (+2 more)

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "SynthesizedAudio"
Cohesion: 0.40
Nodes (4): NarrationAudioCache, AudioCue, synthesisRanges(), SynthesizedAudio

### Community 22 - "Pass"
Cohesion: 0.26
Nodes (6): matchPdfWords(), Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.12
Nodes (7): PDFTextStripper, ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 26 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 28 - "OriginalPdfPages.kt"
Cohesion: 0.05
Nodes (3): NestedScrollConnection, PdfPageIndicator(), PdfZoomAnchor

### Community 29 - "TuturiumCloud"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 30 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.28
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 33 - "ReaderContent"
Cohesion: 0.13
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "ReaderPlaybackBar"
Cohesion: 0.07
Nodes (19): documentWordEnds(), newReaderPace(), readingTimeline(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+11 more)

### Community 36 - "ReadingDocument"
Cohesion: 0.05
Nodes (12): DriveArchiveTest, LibraryControlsTest, LibraryV2FlowTest, ReaderFlowTest, DriveArchive, RestoreBook, ReadingDocument, Section (+4 more)

### Community 40 - "release-notes.md"
Cohesion: 0.17
Nodes (11): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+3 more)

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 50 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 51 - "ReaderSheetsV2.kt"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 52 - "TuturiumMenus.kt"
Cohesion: 0.17
Nodes (3): MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 55 - "OriginalPdfPages"
Cohesion: 0.29
Nodes (3): OriginalPdfPages(), PdfPageImage(), PdfPageSession

### Community 56 - "file"
Cohesion: 0.19
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (12): narrationBoostMb(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService, OfflineSession (+4 more)

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 61 - "bookRows"
Cohesion: 0.24
Nodes (5): BookProgressLabel(), bookRows(), FolderEditorV2(), PinnedBookTitle(), SheetAction()

### Community 63 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 64 - "countDocumentWords"
Cohesion: 0.36
Nodes (3): countDocumentWords(), sortBooks(), LibraryPresentationTest

### Community 67 - "IndonesianNumbers.kt"
Cohesion: 0.11
Nodes (14): clockWords(), dateWords(), indonesianNumberReplacements(), romanWords(), spellDigits(), spellInteger(), spellNumber(), underThousand() (+6 more)

### Community 71 - "Alur kode"
Cohesion: 0.25
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.12
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.25
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 80 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 82 - "ListeningOptions"
Cohesion: 0.07
Nodes (13): MediaReadingCaption, Cue, forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech() (+5 more)

### Community 99 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 102 - "Updates.kt"
Cohesion: 0.12
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

## Knowledge Gaps
- **6 isolated node(s):** `MARGIN`, `HEADER`, `FOOTER`, `FOOTNOTE`, `TABLE` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 397 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Alur kode` connect `Alur kode` to `PdfNarration.kt`, `Library`, `Updates.kt`, `PdfWordHit`, `DocumentImporter.kt`, `ReadingService`?**
  _High betweenness centrality (0.127) - this node is a cross-community bridge._
- **Are the 36 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 36 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MARGIN`, `HEADER`, `FOOTER` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `OfflineAudio.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09782608695652174 - nodes in this community are weakly interconnected._
- **Why does `Tuturium` connect `Alur kode` to `README.md`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Tuturium.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1341991341991342 - nodes in this community are weakly interconnected._