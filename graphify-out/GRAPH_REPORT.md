# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 142 files · ~106,400 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2003 nodes · 4784 edges · 145 communities (61 shown, 84 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 542 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b7b64b92`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .play
- Book
- ReadingDocument
- NarrationPipeline
- Library
- Design System: Tuturium
- NarrationAudioCache.kt
- steps
- Tuturium
- with
- DocumentImporter.kt
- IndonesianNumbers.kt
- ModernScreens.kt
- Riset Tuturium
- LibraryV2
- Reader.kt
- BookActions
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- ListeningOptions
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- ReaderMenuSheet
- PdfWordHit
- TranslationPages
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingPosition
- PdfNarration.kt
- Pass
- .open
- ReadingService.kt
- Tuturium
- Translation.kt
- WordSelection
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- OfflineTranslationRoute
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- DriveArchive
- MlKitTranslation.kt
- TranslationReaderTest.kt
- SynthesizedAudio
- ReaderVoiceParityTest.kt
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- ReaderContent
- isInLibraryFolder
- dispatchers
- Theme.kt
- formatPlaybackTime
- Test
- NarrationOpus.kt
- PdfPageSession
- README.md
- TranslationEngineTest.kt
- SynthesizedAudio
- ReaderContent
- Listener
- DocxPagePreview.kt
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- LongPdfImportTest.kt
- TuturiumCloud
- instrumentationregistry
- Test
- Tuturium
- StorageScreenV2.kt
- PDFTextStripper
- Writer
- assertequals
- Supertonic adaptif · Tuturium 1.3.17
- PdfContentKind
- pdfHighlightWords
- nearestPdfWord
- .mapsRepeatedPdfWordsInReadingOrder
- LibraryControlsTest
- TuturiumAccountScreen
- DocumentImportTest
- PdfMarginSheet
- .write
- TranslationEngine
- pdfTranslatedWordIndex

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 74 edges
2. `ReadingService` - 65 edges
3. `Section` - 51 edges
4. `ListeningOptions` - 46 edges
5. `ReaderContent()` - 45 edges
6. `Library` - 37 edges
7. `WordSelection` - 33 edges
8. `Book` - 32 edges
9. `LibraryV2()` - 32 edges
10. `PreparedSpeech` - 28 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `NarrationPipeline`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `ReadingService`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/ReadingService.kt

## Import Cycles
- None detected.

## Communities (145 total, 84 thin omitted)

### Community 0 - ".play"
Cohesion: 0.21
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 1 - "Book"
Cohesion: 0.14
Nodes (10): Book, sortBooks(), BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), SheetAction() (+2 more)

### Community 2 - "ReadingDocument"
Cohesion: 0.38
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "NarrationPipeline"
Cohesion: 0.18
Nodes (8): excluding(), NarrationPipeline, buildPdfNarrationPlan(), cells(), PdfMargins, PdfMarginSettings, alignPdfHits(), PdfNarrationTest

### Community 4 - "Library"
Cohesion: 0.13
Nodes (3): Bookmark, Library, countDocumentWords()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "NarrationAudioCache.kt"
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

### Community 10 - "DocumentImporter.kt"
Cohesion: 0.07
Nodes (6): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 16 - "Reader.kt"
Cohesion: 0.05
Nodes (3): toggleSelected(), TranslationPageContent(), TranslationProgressBadge()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "ListeningOptions"
Cohesion: 0.20
Nodes (7): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "ReaderMenuSheet"
Cohesion: 0.36
Nodes (6): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderTimerSheet(), ReaderVoiceSheet()

### Community 25 - "PdfWordHit"
Cohesion: 0.15
Nodes (12): layoutLines(), PdfLine, nearestPdfWord(), ocrPdfWordHits(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits() (+4 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingPosition"
Cohesion: 0.08
Nodes (18): documentWordEnds(), newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample (+10 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.19
Nodes (6): Alur kode, PdfContentSpan, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "Pass"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 33 - ".open"
Cohesion: 0.20
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 34 - "ReadingService.kt"
Cohesion: 0.12
Nodes (4): availableVoices(), choice(), indonesianCandidates(), offlineVoices()

### Community 35 - "Tuturium"
Cohesion: 0.36
Nodes (7): Playback, isReadComplete(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 36 - "Translation.kt"
Cohesion: 0.06
Nodes (3): BlockPriority, generatedTokens(), Work

### Community 37 - "WordSelection"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.07
Nodes (26): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+18 more)

### Community 45 - "OfflineTranslationRoute"
Cohesion: 0.22
Nodes (8): isSimpleTranslationBlock(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL, OfflineTranslationRouteTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "DriveArchive"
Cohesion: 0.07
Nodes (17): DriveArchiveTest, DriveArchive, RestoreBook, isInLibraryFolder(), Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur (+9 more)

### Community 51 - "MlKitTranslation.kt"
Cohesion: 0.13
Nodes (4): awaitResult(), MlKitTranslation, Progress, TranslationUnavailable

### Community 54 - "SynthesizedAudio"
Cohesion: 0.25
Nodes (6): NarrationAudioCache, AudioCue, synthesisRanges(), synthesisThreadCount(), SynthesizedAudio, offlineWordCues()

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (12): MediaReadingCaption, Cue, narrationBoostMb(), OfflineVoice, ReadingService, OfflineSession, Callback, ReadingSettings (+4 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel.kt"
Cohesion: 0.11
Nodes (9): modelDownloadPercent(), hex(), modelContentRangeMatches(), ModelDownloadError, strongModelEtag(), TranslationDownload, TranslationModel, Transfer (+1 more)

### Community 60 - "ReaderContent"
Cohesion: 0.18
Nodes (13): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+5 more)

### Community 61 - "isInLibraryFolder"
Cohesion: 0.33
Nodes (4): clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 62 - "dispatchers"
Cohesion: 0.34
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 64 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 66 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.13
Nodes (5): amplifyNarration(), narrationGain(), encodeNarrationOpus(), NarrationResampler, NarrationAudioTest

### Community 68 - "PdfPageSession"
Cohesion: 0.22
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay()

### Community 72 - "ReaderContent"
Cohesion: 0.15
Nodes (5): ReaderTranslationSheet(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 75 - "DocxPagePreview.kt"
Cohesion: 0.14
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (3): estimatedReadingSpeed(), hasPosition(), readingSpeed()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 80 - "NativeTranslation"
Cohesion: 0.15
Nodes (5): read(), TranslationRequest, NativeTranslation, writeBytesSafely(), TranslationSettings

### Community 83 - "TuturiumCloud"
Cohesion: 0.05
Nodes (17): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), MainActivity, write() (+9 more)

### Community 87 - "Tuturium"
Cohesion: 0.40
Nodes (4): Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.25
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 94 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 96 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 104 - ".mapsRepeatedPdfWordsInReadingOrder"
Cohesion: 0.33
Nodes (4): closePdfToken(), matchPdfWords(), pdfKey(), ReaderUpdateTest

### Community 112 - "TuturiumAccountScreen"
Cohesion: 0.60
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 140 - "TranslationEngine"
Cohesion: 0.25
Nodes (7): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus

### Community 145 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

## Knowledge Gaps
- **22 isolated node(s):** `AUTO`, `CPU`, `GPU`, `NPU`, `GEMMA` (+17 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 529 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **84 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `.play`, `Book`, `ReadingService.kt`, `NarrationPipeline`, `ReadingDocument`, `Tuturium`, `WordSelection`, `Translation.kt`, `ListeningScreens.kt`, `ListeningOptions`, `ReaderVoiceParityTest.kt`, `TranslationPages`, `ReadingPosition`, `PdfNarration.kt`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AUTO`, `CPU`, `GPU` to the rest of the system?**
  _22 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Book` be split into smaller, more focused modules?**
  _Cohesion score 0.1380952380952381 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `Book`, `NarrationPipeline`, `Library`, `DocumentImporter.kt`, `LibraryV2`, `ListeningOptions`, `LibraryV2FlowTest`, `TranslationPages`, `ReadingPosition`, `PdfNarration.kt`, `Pass`, `.open`, `ListeningScreens.kt`, `DriveArchive`, `TranslationReaderTest.kt`, `ReadingService`, `ReadingTimeline`, `ReaderContent`, `SynthesizedAudio`, `offlineWordCues`, `NativeTranslation`, `instrumentationregistry`, `StorageScreenV2.kt`, `assertequals`, `LibraryControlsTest`, `.write`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.12941176470588237 - nodes in this community are weakly interconnected._