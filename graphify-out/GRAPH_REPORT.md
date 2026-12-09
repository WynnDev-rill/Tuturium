# Graph Report - Tuturium  (2026-12-09)

## Corpus Check
- 144 files · ~113,000 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2082 nodes · 5131 edges · 143 communities (66 shown, 77 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 565 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `02ff37a6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- BookCatalogScreen.kt
- TranslationPages
- .get
- PdfWordHit
- Library
- Design System: Tuturium
- NarrationAudioCache.kt
- steps
- Tuturium
- with
- .optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed
- IndonesianNumbers.kt
- ModernScreens.kt
- Riset Tuturium
- Alur kode
- ReaderContent
- Theme.kt
- with
- benchmark-adaptive-supertonic.py
- translation.cpp
- PreparedSpeech
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- PdfNarration.kt
- PdfWordSelection.kt
- Reader.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ListeningOptions
- BookSource
- OfflineVoices.kt
- DriveArchive
- PlaybackTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- OriginalPdfPages
- ReadingDocument
- WordSelection
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- WordSelection
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- .findsNearestWordOnSameLineButNotAcrossPage
- PreparedSpeech
- DocumentImportTest.kt
- ReadingService.kt
- BookActions
- Tuturium
- .read
- ReadingService
- ReadingTimeline
- TranslationDownloadService.kt
- Supertonic adaptif · Tuturium 1.3.17
- PdfSourceStorageTest.kt
- LongPdfImportTest.kt
- BookFileFormat
- .play
- BookProvider
- Test
- IndonesianNumbers.kt
- PdfPageSession
- README.md
- Book
- synthesisRanges
- LibraryV2
- BookSourcesSettingsTest.kt
- TuturiumCloud
- Updates
- UtteranceProgressListener
- TranslationReaderTest.kt
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- Supertonic adaptif · Tuturium 1.3.17
- ListeningStats.kt
- PlaybackNoCrashTest.kt
- CloudAccessException
- TranslationModel
- offlineWordCues
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- BookCatalog.kt
- Section
- MainActivity
- Writer
- TranslationModel.kt
- .open
- DocumentImportTest
- locale
- TranslationEngine
- GoogleAccountAccess.kt
- .startOffline
- ActiveBookCatalog
- TuturiumCloud.kt
- NarrationAudioCache.kt
- GoogleAccessRegressionTest
- parseBookCatalog
- catalogUrl
- formatPlaybackTime
- .onCreate
- ListeningStats
- sortBooks
- Test
- instrumentationregistry
- AutomaticSpeed

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 75 edges
2. `ReadingService` - 65 edges
3. `Section` - 51 edges
4. `ListeningOptions` - 46 edges
5. `ReaderContent()` - 45 edges
6. `Library` - 37 edges
7. `WordSelection` - 33 edges
8. `Book` - 32 edges
9. `LibraryV2()` - 32 edges
10. `PreparedSpeech` - 27 edges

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

## Communities (143 total, 77 thin omitted)

### Community 1 - "TranslationPages"
Cohesion: 0.27
Nodes (4): ReadingDocument, TranslationPages, translationPaging(), TranslationPagesTest

### Community 3 - "PdfWordHit"
Cohesion: 0.16
Nodes (12): excluding(), NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), layoutLines(), PdfLine, PdfMargins (+4 more)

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

### Community 10 - ".optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed"
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.21
Nodes (13): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+5 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.19
Nodes (15): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+7 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "Alur kode"
Cohesion: 0.14
Nodes (9): AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderSearchBar(), readerTypeface() (+1 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "translation.cpp"
Cohesion: 0.23
Nodes (6): NarrationAudioCache, AudioCue, OfflineSynth, synthesisThreadCount(), SynthesizedAudio, OfflineVoice

### Community 21 - "PreparedSpeech"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "PdfNarration.kt"
Cohesion: 0.10
Nodes (18): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, cells(), PdfContentKind, DECORATION (+10 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.14
Nodes (7): closePdfToken(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 26 - "Reader.kt"
Cohesion: 0.09
Nodes (5): buildReaderLayout(), ReaderLayout, ReaderRow, forPass(), rampedSpeed()

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ListeningOptions"
Cohesion: 0.05
Nodes (24): documentWordEnds(), newReaderPace(), readingTimeline(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+16 more)

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.22
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 32 - "DriveArchive"
Cohesion: 0.13
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "OriginalPdfPages"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 36 - "ReadingDocument"
Cohesion: 0.14
Nodes (10): generatedTokens(), identify(), Progress, read(), source(), TranslationRequest, TranslationUnavailable, Work (+2 more)

### Community 37 - "WordSelection"
Cohesion: 0.25
Nodes (7): splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationProgressPercent(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.10
Nodes (20): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+12 more)

### Community 45 - "WordSelection"
Cohesion: 0.25
Nodes (6): matchPdfWords(), Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.08
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "PreparedSpeech"
Cohesion: 0.20
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PreparedSpeech

### Community 55 - "Tuturium"
Cohesion: 0.36
Nodes (8): ManageBookSourcesScreen(), ModernTrash(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), TuturiumDialog()

### Community 57 - "ReadingService"
Cohesion: 0.22
Nodes (4): narrationBoostMb(), ReadingService, OfflineSession, shouldRetrySpeechAtNormalSpeed()

### Community 58 - "ReadingTimeline"
Cohesion: 0.20
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.16
Nodes (14): Reader(), ReaderContent(), ReaderOptions(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet() (+6 more)

### Community 62 - "LongPdfImportTest.kt"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 63 - "BookFileFormat"
Cohesion: 0.25
Nodes (8): BookFileFormat, AZW3, DOCX, EPUB, FB2, MOBI, PDF, TEXT

### Community 65 - "BookProvider"
Cohesion: 0.22
Nodes (9): BookProvider, ASIS, AUSTRALIA, BUNKO, GUTENBERG, STANDARD, TEXTOS, UNGLUE (+1 more)

### Community 66 - "Test"
Cohesion: 0.36
Nodes (3): shouldPrefetchTranslation(), translationLookaheadPages(), TranslationRunwayTest

### Community 68 - "PdfPageSession"
Cohesion: 0.20
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 70 - "Book"
Cohesion: 0.19
Nodes (11): Book, BookProgressLabel(), bookRows(), FileArtwork(), PinnedBookTitle(), SheetAction(), Playback, estimatedReadingSpeed() (+3 more)

### Community 71 - "synthesisRanges"
Cohesion: 0.20
Nodes (3): synthesisRanges(), NarrationFlowTest, OfflineVoiceCatalogTest

### Community 72 - "LibraryV2"
Cohesion: 0.37
Nodes (4): FolderStore, FolderEditorV2(), LibraryV2(), ModernLibrary()

### Community 74 - "TuturiumCloud"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "Updates"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.12
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 80 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 81 - "ListeningStats.kt"
Cohesion: 0.24
Nodes (5): ListeningDay, StatsBucket, StatsSummary, MetricBars(), ListeningStatsTest

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "TranslationModel"
Cohesion: 0.27
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 85 - "offlineWordCues"
Cohesion: 0.24
Nodes (5): offlineWordCues(), PdfHighlightBand, pdfHighlightBands(), pdfSentenceHighlightHits(), WordHighlightTest

### Community 88 - "BookCatalog.kt"
Cohesion: 0.12
Nodes (24): accepts(), BookCatalogPage, BookCatalogSection, bookEntry(), bookType(), enqueueCatalogDownload(), foldBookSearch(), isAcquisition() (+16 more)

### Community 102 - ".open"
Cohesion: 0.16
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 113 - "locale"
Cohesion: 0.26
Nodes (5): catalogRatingIsbn(), CatalogRatings, CatalogWorkRating, catalogWorkRating(), CatalogRatingsTest

### Community 114 - "TranslationEngine"
Cohesion: 0.13
Nodes (8): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus, TranslationEngineTest

### Community 115 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 118 - ".startOffline"
Cohesion: 0.22
Nodes (3): countDocumentWords(), isIndonesian(), activateIndonesianVoice()

### Community 119 - "ActiveBookCatalog"
Cohesion: 0.22
Nodes (16): BookCatalogEntry, BookDownload, ActiveBookCatalog(), BookCatalogCard(), BookCatalogDetail(), BookCatalogScreen(), BookDownloadAction(), bookLanguages() (+8 more)

### Community 121 - "NarrationAudioCache.kt"
Cohesion: 0.23
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 123 - "parseBookCatalog"
Cohesion: 0.28
Nodes (3): bookGenreLabel(), parseBookCatalog(), BookCatalogTest

### Community 124 - "catalogUrl"
Cohesion: 0.47
Nodes (4): catalogUrl(), checkedSearchTemplate(), connectorFromUrl(), readBookConnector()

### Community 135 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 140 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

## Knowledge Gaps
- **33 isolated node(s):** `model`, `context`, `cached_prefix`, `ticket`, `prefill_ms` (+28 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 521 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **77 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `TranslationPages` to `.get`, `PdfWordHit`, `Library`, `.optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed`, `translation.cpp`, `LibraryV2FlowTest`, `PdfNarration.kt`, `Reader.kt`, `ListeningOptions`, `DriveArchive`, `PlaybackTest.kt`, `ReadingDocument`, `WordSelection`, `ListeningScreens.kt`, `.read`, `ReadingService`, `ReadingTimeline`, `Supertonic adaptif · Tuturium 1.3.17`, `PdfSourceStorageTest.kt`, `PdfPageSession`, `synthesisRanges`, `LibraryV2`, `TranslationReaderTest.kt`, `PlaybackNoCrashTest.kt`, `Section`, `.open`, `.startOffline`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `model`, `context`, `cached_prefix` to the rest of the system?**
  _33 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `BookCatalogScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.053544494720965306 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `PdfNarration.kt` to `PdfWordHit`, `Library`, `.optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed`, `Updates`, `ReadingService`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.13368983957219252 - nodes in this community are weakly interconnected._