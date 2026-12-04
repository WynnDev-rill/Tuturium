# Graph Report - tuturium-docx-update  (2026-12-04)

## Corpus Check
- 119 files · ~87,743 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 17 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1581 nodes · 3845 edges · 79 communities (46 shown, 33 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 427 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `583c4095`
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
- ReadingDocument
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
- instrumentationregistry
- Audit data, stabilitas, dan transisi Tuturium
- ReaderPlaybackBar
- LibraryV2FlowTest
- Alur kode
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- color
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- .mapsRepeatedPdfWordsInReadingOrder
- ReaderLayout
- ReaderContent
- file
- PdfWordHit
- OriginalPdfPages
- ReadingService
- Supertonic adaptif · Tuturium 1.3.17
- StorageScreenV2.kt
- IndonesianNumbers.kt
- README.md
- PdfMarginSettings
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- GoogleAccountAccess.kt
- ListeningOptions
- PlaybackTest.kt
- .write
- PlaybackNoCrashTest.kt
- ReaderFlowTest
- PdfContentKind
- Updates.kt
- Writer
- .expandedNumberRetainsWholeSourceSpanAndOriginalPass
- isCompatibleCloudAccount
- UtteranceProgressListener
- PdfSourceStorageTest.kt
- .get

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 60 edges
2. `ReadingService` - 57 edges
3. `Section` - 38 edges
4. `Library` - 37 edges
5. `ListeningOptions` - 35 edges
6. `ReaderContent()` - 34 edges
7. `LibraryV2()` - 32 edges
8. `Book` - 29 edges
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
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt

## Import Cycles
- None detected.

## Communities (79 total, 33 thin omitted)

### Community 2 - "PdfNarration.kt"
Cohesion: 0.16
Nodes (7): cells(), layoutLines(), PdfContentSpan, PdfLine, PdfNarrationPlan, PdfNarrationStore, Key

### Community 4 - "Library"
Cohesion: 0.06
Nodes (15): Book, Bookmark, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta() (+7 more)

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
Cohesion: 0.19
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, OfflinePass, synthesisRanges()

### Community 12 - "SupertonicBuffer"
Cohesion: 0.20
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 13 - "ModernScreens.kt"
Cohesion: 0.15
Nodes (19): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+11 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (7): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Suara lokal 1.3.8

### Community 15 - "ReadingDocument"
Cohesion: 0.30
Nodes (5): excluding(), NarrationPipeline, ReadingDocument, Section, PdfNarrationTest

### Community 16 - "DocumentImporter.kt"
Cohesion: 0.06
Nodes (3): DocumentImportTest, LongPdfImportTest, DocumentImporter

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "SynthesizedAudio"
Cohesion: 0.50
Nodes (3): NarrationAudioCache, AudioCue, SynthesizedAudio

### Community 22 - "Pass"
Cohesion: 0.44
Nodes (4): Pass, selectSpokenWord(), WordSelection, ReaderWordSelectionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.21
Nodes (8): PDFTextStripper, alignPdfHits(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords()

### Community 26 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "TuturiumCloud"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 30 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.28
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "ReaderPlaybackBar"
Cohesion: 0.08
Nodes (19): documentWordEnds(), newReaderPace(), readingTimeline(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+11 more)

### Community 37 - "Alur kode"
Cohesion: 0.33
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 40 - "release-notes.md"
Cohesion: 0.17
Nodes (11): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+3 more)

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 50 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 52 - "ReaderContent"
Cohesion: 0.06
Nodes (32): FolderStore, bookRows(), FileArtwork(), FolderEditorV2(), LibraryV2(), PinnedBookTitle(), SheetAction(), ModernLibrary() (+24 more)

### Community 53 - "file"
Cohesion: 0.10
Nodes (6): amplifyNarration(), narrationGain(), encodeNarrationOpus(), NarrationResampler, synthesisThreadCount(), NarrationAudioTest

### Community 54 - "PdfWordHit"
Cohesion: 0.19
Nodes (5): nearestPdfWord(), pdfHighlightWords(), PdfWordHit, ReaderAudioSelectionTest, ReaderLibraryUpdateTest

### Community 55 - "OriginalPdfPages"
Cohesion: 0.20
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (11): narrationBoostMb(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService, OfflineSession, Callback (+3 more)

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 61 - "StorageScreenV2.kt"
Cohesion: 0.21
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 67 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (15): clockWords(), dateWords(), indonesianNumberReplacements(), romanWords(), spellDigits(), spellInteger(), spellNumber(), underThousand() (+7 more)

### Community 71 - "PdfMarginSettings"
Cohesion: 0.24
Nodes (6): MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, PdfMarginStore

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.12
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.40
Nodes (6): SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 80 - "GoogleAccountAccess.kt"
Cohesion: 0.15
Nodes (4): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), GoogleAccessRegressionTest

### Community 82 - "ListeningOptions"
Cohesion: 0.09
Nodes (12): MediaReadingCaption, Cue, forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech() (+4 more)

### Community 99 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 102 - "Updates.kt"
Cohesion: 0.10
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 126 - ".get"
Cohesion: 0.28
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

## Knowledge Gaps
- **6 isolated node(s):** `MARGIN`, `HEADER`, `FOOTER`, `FOOTNOTE`, `TABLE` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 397 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `ReaderPlaybackBar`, `Alur kode`, `.play`, `ListeningScreens.kt`, `ReadingDocument`, `ListeningOptions`, `ReaderContent`, `PlaybackTest.kt`?**
  _High betweenness centrality (0.124) - this node is a cross-community bridge._
- **Are the 35 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 35 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MARGIN`, `HEADER`, `FOOTER` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `OfflineAudio.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11428571428571428 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `PdfNarration.kt`, `Library`, `Updates.kt`, `PdfMarginSettings`, `ReadingDocument`, `DocumentImporter.kt`, `ReadingService`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Tuturium.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08064516129032258 - nodes in this community are weakly interconnected._