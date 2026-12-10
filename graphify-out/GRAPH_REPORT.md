# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 142 files · ~106,349 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2003 nodes · 4796 edges · 150 communities (66 shown, 84 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 540 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `60273bd6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SynthesizedAudio
- bookRows
- ReadingDocument
- PdfNarration.kt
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
- ReadingService.kt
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
- OfflineTranslationRoute
- Pass
- .open
- .markDirty
- OfflineVoiceRuntimeTest.kt
- WordSelection
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- DriveArchive
- Translation.kt
- TranslationReaderTest.kt
- .write
- ReaderVoiceParityTest.kt
- Tuturium.kt
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- ReaderContent
- isInLibraryFolder
- dispatchers
- Theme.kt
- MlKitTranslation
- Test
- NarrationOpus.kt
- PdfPageSession
- README.md
- MainActivity
- SynthesizedAudio
- ReaderContent
- Listener
- Updates.kt
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- LongPdfImportTest.kt
- CloudAccessException
- Book
- PdfWordHit
- ReadingModel.kt
- StorageScreenV2.kt
- GoogleAccountAccess.kt
- DocumentImportTest
- Supertonic adaptif · Tuturium 1.3.17
- PdfContentKind
- pdfHighlightWords
- nearestPdfWord
- .voice
- LibraryControlsTest
- formatPlaybackTime
- synthesisRanges
- TranslationModel.kt
- Rujukan audit transisi dan kelancaran Tuturium
- MediaReadingCaption
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- ReaderLayout
- GoogleAccessRegressionTest
- TranslationEngine
- AutomaticSpeed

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
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `ReadingService`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/ReadingService.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt

## Import Cycles
- None detected.

## Communities (150 total, 84 thin omitted)

### Community 0 - "SynthesizedAudio"
Cohesion: 0.17
Nodes (6): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, NarrationAudioTest

### Community 1 - "bookRows"
Cohesion: 0.21
Nodes (6): BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), SheetAction()

### Community 2 - "ReadingDocument"
Cohesion: 0.16
Nodes (4): ReaderFlowTest, ReadingDocument, Section, ReadingSettings

### Community 3 - "PdfNarration.kt"
Cohesion: 0.18
Nodes (10): excluding(), NarrationPipeline, buildPdfNarrationPlan(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings, alignPdfHits() (+2 more)

### Community 4 - "Library"
Cohesion: 0.10
Nodes (3): Bookmark, Library, countDocumentWords()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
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
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 16 - "ReadingService.kt"
Cohesion: 0.10
Nodes (4): isIndonesian(), activateIndonesianVoice(), availableVoices(), offlineVoices()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "ListeningOptions"
Cohesion: 0.15
Nodes (9): forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed() (+1 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "ReaderMenuSheet"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 25 - "PdfWordHit"
Cohesion: 0.14
Nodes (8): closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 28 - "OriginalPdfPages.kt"
Cohesion: 0.04
Nodes (3): NestedScrollConnection, MarginOverlay(), PdfMarginSheet()

### Community 29 - "ReadingPosition"
Cohesion: 0.09
Nodes (17): documentWordEnds(), newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample (+9 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.16
Nodes (7): Alur kode, cells(), PdfContentSpan, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 31 - "OfflineTranslationRoute"
Cohesion: 0.22
Nodes (8): isSimpleTranslationBlock(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL, OfflineTranslationRouteTest

### Community 32 - "Pass"
Cohesion: 0.27
Nodes (5): Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 33 - ".open"
Cohesion: 0.13
Nodes (4): docxPageForPosition(), DocxPageIndex, DocxPagePreviews, DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 37 - "WordSelection"
Cohesion: 0.21
Nodes (8): splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationPaging(), translationProgressPercent(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.07
Nodes (27): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+19 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.17
Nodes (20): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+12 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "DriveArchive"
Cohesion: 0.13
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 51 - "Translation.kt"
Cohesion: 0.15
Nodes (9): BlockPriority, generatedTokens(), Progress, read(), TranslationRequest, TranslationUnavailable, Work, write() (+1 more)

### Community 55 - "ReaderVoiceParityTest.kt"
Cohesion: 0.09
Nodes (3): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest

### Community 57 - "ReadingService"
Cohesion: 0.18
Nodes (4): Playback, ReadingService, OfflineSession, isReadComplete()

### Community 59 - "TranslationModel.kt"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "ReaderContent"
Cohesion: 0.08
Nodes (15): rate(), Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), findReaderMatches(), NarrationPauseControl() (+7 more)

### Community 61 - "isInLibraryFolder"
Cohesion: 0.38
Nodes (3): isInLibraryFolder(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 62 - "dispatchers"
Cohesion: 0.27
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 66 - "Test"
Cohesion: 0.19
Nodes (5): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationEngineTest, TranslationRunwayTest

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.17
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 68 - "PdfPageSession"
Cohesion: 0.16
Nodes (9): DocxPagePreview, clampPdfOffset(), OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, pdfPanForZoom(), PdfTranslationOverlay() (+1 more)

### Community 69 - "README.md"
Cohesion: 0.20
Nodes (6): Graphify, Mengerjakan perubahan, Rilis, Tuturium, Alur narasi Tuturium 1.3.19, Benchmark

### Community 72 - "ReaderContent"
Cohesion: 0.14
Nodes (8): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 74 - "Listener"
Cohesion: 0.10
Nodes (5): narrationBoostMb(), OfflineAudio, Clip, Listener, PlaybackMetrics

### Community 75 - "Updates.kt"
Cohesion: 0.12
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.10
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (6): SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "Book"
Cohesion: 0.21
Nodes (7): Book, sortBooks(), readingTimeline(), estimatedReadingSpeed(), hasPosition(), readingSpeed(), LibraryPresentationTest

### Community 85 - "PdfWordHit"
Cohesion: 0.23
Nodes (5): offlineWordCues(), PdfHighlightBand, pdfHighlightBands(), pdfSentenceHighlightHits(), WordHighlightTest

### Community 87 - "ReadingModel.kt"
Cohesion: 0.20
Nodes (8): chooseVoice(), firstPassByPdfPage(), isNewer(), pdfPageForPass(), pdfPageForSection(), splitSpeech(), versionParts(), ReadingModelTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.24
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 94 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 96 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 112 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 115 - "TranslationModel.kt"
Cohesion: 0.14
Nodes (5): hex(), modelContentRangeMatches(), ModelDownloadError, strongModelEtag(), TranslationDownloadProtocolTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 140 - "MediaReadingCaption"
Cohesion: 0.18
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **21 isolated node(s):** `NPU`, `GPU`, `CPU`, `GEMMA`, `MISSING` (+16 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 529 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **84 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `ReadingDocument`, `PdfNarration.kt`, `WordSelection`, `.voice`, `Listener`, `MediaReadingCaption`, `ListeningScreens.kt`, `ReadingService.kt`, `Book`, `AutomaticSpeed`, `ListeningOptions`, `TranslationPages`, `ReadingPosition`, `PdfNarration.kt`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NPU`, `GPU`, `CPU` to the rest of the system?**
  _21 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.09745293466223699 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `PdfNarration.kt`, `Library`, `DocumentImporter.kt`, `LibraryV2`, `ReadingService.kt`, `ReaderLayout`, `ListeningOptions`, `LibraryV2FlowTest`, `TranslationPages`, `ReadingPosition`, `PdfNarration.kt`, `Pass`, `.open`, `WordSelection`, `DriveArchive`, `Translation.kt`, `TranslationReaderTest.kt`, `.write`, `ReadingService`, `ReadingTimeline`, `ReaderContent`, `PdfPageSession`, `SynthesizedAudio`, `offlineWordCues`, `Book`, `ReadingModel.kt`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `NarrationAudioCache.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06748911465892599 - nodes in this community are weakly interconnected._