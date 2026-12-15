# Graph Report - Tuturium  (2026-12-15)

## Corpus Check
- 152 files · ~115,158 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2189 nodes · 5339 edges · 127 communities (65 shown, 62 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 578 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a51f5d8c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- LibraryV2FlowTest
- ReaderFlowTest.kt
- BookCovers.kt
- Library
- Design System: Tuturium
- translation.cpp
- steps
- Tuturium
- with
- DocumentImporter
- IndonesianNumbers.kt
- ModernScreens.kt
- Reader.kt
- ReaderContent
- with
- benchmark-supertonic-estimator.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- ReadingTimeline
- PdfWordSelection.kt
- DocxPagePreview.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- StorageScreenV2.kt
- PdfMarginSettings
- WordSelection
- BackupPolicy
- TuturiumCloud
- LibraryV2
- Book
- TranslationBlock
- Tuturium
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- TranslationPages
- withcontext
- Translation.kt
- Theme.kt
- TranslationDownloadService.kt
- .write
- PdfContentKind
- UtteranceProgressListener
- ReadingService
- SupertonicBuffer
- TranslationModel
- NativeTranslation
- dispatchers
- ListeningOptions
- MlKitTranslation
- DriveArchive
- OfflineTranslationRouteTest
- SynthesizedAudio
- PlaybackNoCrashTest.kt
- README.md
- MainActivity
- OfflineAudio.kt
- BookActions
- Test
- TranslationModel.kt
- .progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress
- nearestPdfWord
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- NarrationOpus.kt
- PdfPageImage
- DriveAppDataClient
- bookRows
- TranslationEngineTest.kt
- ImportTextSections
- Alur kode
- FilterInputStream
- Riset Tuturium
- GoogleAccountAccess.kt
- PdfSourceStorageTest.kt
- LongPdfImportTest.kt
- PDFTextStripper
- Writer
- .prefs
- buildReaderLayout
- ReaderPlaybackBar
- .synthesize
- Akselerasi Supertonic 3 di Tuturium
- NeuralVoiceService.kt
- DocumentImportTest
- clampPdfOffset
- Supertonic adaptif · Tuturium 1.3.17
- PdfNarration.kt
- LibraryControlsTest
- TranslatedAudioReserve
- Audit data, stabilitas, dan transisi Tuturium
- pdfHighlightBands
- assertnull
- isCompatibleCloudAccount
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 79 edges
2. `ReadingService` - 65 edges
3. `Section` - 57 edges
4. `ListeningOptions` - 48 edges
5. `ReaderContent()` - 45 edges
6. `Library` - 39 edges
7. `LibraryV2()` - 34 edges
8. `WordSelection` - 33 edges
9. `Book` - 32 edges
10. `TuturiumCloud` - 28 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `NarrationPipeline`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (127 total, 62 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.10
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 4 - "Library"
Cohesion: 0.10
Nodes (3): Library, countDocumentWords(), seekBySeconds()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "translation.cpp"
Cohesion: 0.07
Nodes (24): accelerator(), append_tokens(), bytes(), cancelled(), Clock, decode(), elapsed_ms(), fail() (+16 more)

### Community 7 - "steps"
Cohesion: 0.05
Nodes (36): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, REQUESTED_TAG, TAG, TUTURIUM_STORE_PASSWORD (+28 more)

### Community 8 - "Tuturium"
Cohesion: 0.12
Nodes (17): Aktivasi rilis otomatis (sekali saja), Akun Google dan pembaruan 1.3.6, Build dan pengujian, Desain, Katalog Buku, Menandatangani dan menerbitkan, Pasang dan gunakan, Pembaruan 1.1.1 (+9 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (31): concurrency, cancel-in-progress, group, jobs, verify, name, on, pull_request (+23 more)

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.14
Nodes (16): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation() (+8 more)

### Community 14 - "Reader.kt"
Cohesion: 0.06
Nodes (3): toggleSelected(), PdfPageIndicator(), readerTypeface()

### Community 15 - "ReaderContent"
Cohesion: 0.15
Nodes (19): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+11 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-supertonic-estimator.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 22 - "ReadingDocument"
Cohesion: 0.19
Nodes (4): ReaderFlowTest, DocumentTextIndex, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "ReadingTimeline"
Cohesion: 0.26
Nodes (4): readingTimeline(), ReadingTimeline, LargeBookTest, ReadingTimelineTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.19
Nodes (3): PdfTextSession, PdfWordStripper, readPdfWords()

### Community 26 - "DocxPagePreview.kt"
Cohesion: 0.16
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "StorageScreenV2.kt"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 30 - "PdfMarginSettings"
Cohesion: 0.27
Nodes (4): PdfContentSpan, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "WordSelection"
Cohesion: 0.21
Nodes (8): closePdfToken(), matchPdfWords(), pdfKey(), Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 34 - "TuturiumCloud"
Cohesion: 0.23
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 35 - "LibraryV2"
Cohesion: 0.41
Nodes (3): FolderStore, LibraryV2(), ModernLibrary()

### Community 36 - "Book"
Cohesion: 0.18
Nodes (9): Book, documentWordEnds(), isInLibraryFolder(), matchesLibraryFilter(), sortBooks(), estimatedReadingSpeed(), hasPosition(), readingSpeed() (+1 more)

### Community 37 - "TranslationBlock"
Cohesion: 0.25
Nodes (7): splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationProgressPercent(), TranslationSource

### Community 38 - "Tuturium"
Cohesion: 0.12
Nodes (8): ModernTrash(), BookRow(), LibraryScreen(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 40 - "release-notes.md"
Cohesion: 0.05
Nodes (38): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+30 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 51 - "Translation.kt"
Cohesion: 0.13
Nodes (14): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+6 more)

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (14): narrationBoostMb(), OfflineVoice, UtteranceAudioLength, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback (+6 more)

### Community 58 - "SupertonicBuffer"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 62 - "dispatchers"
Cohesion: 0.28
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.07
Nodes (15): MediaReadingCaption, Cue, excluding(), NarrationPipeline, forPass(), ListeningOptions, PreparedSpeech, prepareSpeech() (+7 more)

### Community 65 - "DriveArchive"
Cohesion: 0.27
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "SynthesizedAudio"
Cohesion: 0.11
Nodes (8): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, synthesisRanges(), SynthesizedAudio, offlineWordCues(), NarrationAudioTest

### Community 70 - "MainActivity"
Cohesion: 0.19
Nodes (3): googleAccessMessage(), isAccountReauthFailure(), MainActivity

### Community 71 - "OfflineAudio.kt"
Cohesion: 0.10
Nodes (6): OfflineVoiceRuntimeTest, OfflineAudio, Clip, Listener, OfflinePass, PlaybackMetrics

### Community 73 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 75 - "TranslationModel.kt"
Cohesion: 0.09
Nodes (3): hex(), ModelDownloadError, writeBytesSafely()

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.09
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.29
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 81 - "PdfPageImage"
Cohesion: 0.20
Nodes (6): clampPdfOffset(), OriginalPdfPages(), PdfPageImage(), PdfPageSession, pdfPanForZoom(), PdfZoomAnchor

### Community 83 - "DriveAppDataClient"
Cohesion: 0.11
Nodes (10): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset, Index (+2 more)

### Community 84 - "bookRows"
Cohesion: 0.21
Nodes (7): BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), rememberBookCover(), SheetAction()

### Community 86 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 87 - "Alur kode"
Cohesion: 0.28
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 89 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 95 - ".prefs"
Cohesion: 0.11
Nodes (13): AdaptiveVoice, SupertonicSettings(), synthesisCost(), updatedCost(), VoicePerformance, VoiceQuality, AUTO, HIGH (+5 more)

### Community 96 - "buildReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 97 - "ReaderPlaybackBar"
Cohesion: 0.08
Nodes (17): newReaderPace(), readerCenterDelta(), formatPlaybackSpeed(), formatPlaybackTime(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+9 more)

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 100 - "NeuralVoiceService.kt"
Cohesion: 0.06
Nodes (4): Result, NeuralVoiceClient, NeuralVoiceService, SupertonicOrt

### Community 106 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 112 - "PdfNarration.kt"
Cohesion: 0.17
Nodes (10): MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings (+2 more)

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 143 - "assertnull"
Cohesion: 0.27
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **34 isolated node(s):** `CPU`, `GPU`, `NPU`, `DAILY`, `MANUAL` (+29 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 558 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **62 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `LibraryV2FlowTest`, `Library`, `DocumentImporter`, `ReaderContent`, `ReadingTimeline`, `DocxPagePreview.kt`, `PdfMarginSettings`, `LibraryV2`, `ListeningScreens.kt`, `TranslationPages`, `.write`, `ReadingService`, `SupertonicBuffer`, `NativeTranslation`, `ListeningOptions`, `DriveArchive`, `.progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress`, `PdfSourceStorageTest.kt`, `buildReaderLayout`, `ReaderPlaybackBar`, `PdfNarration.kt`, `LibraryControlsTest`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CPU`, `GPU`, `NPU` to the rest of the system?**
  _34 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Updates.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0990990990990991 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `ReaderPlaybackBar`, `Book`, `TranslationBlock`, `OfflineAudio.kt`, `ListeningScreens.kt`, `TranslationPages`, `ReadingDocument`, `Alur kode`, `ListeningOptions`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `LibraryV2FlowTest` be split into smaller, more focused modules?**
  _Cohesion score 0.14333333333333334 - nodes in this community are weakly interconnected._