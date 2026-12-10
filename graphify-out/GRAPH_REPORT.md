# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 144 files · ~113,340 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2089 nodes · 5145 edges · 134 communities (66 shown, 68 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 567 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cce34664`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- BookCatalogScreen.kt
- TranslationPages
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
- Alur kode
- Reader.kt
- Theme.kt
- with
- benchmark-adaptive-supertonic.py
- translation.cpp
- PreparedSpeech
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- PdfNarration.kt
- PdfWordSelection.kt
- ListeningOptions
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingPace.kt
- BookSource
- OfflineVoices.kt
- .get
- PlaybackTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- Tuturium.kt
- ReadingDocument
- WordSelection
- ReaderFlowTest.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- WordSelection
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- ReaderPlaybackBar
- ReadingTimeline
- BookFileFormat
- ReadingService
- ReadingTimeline
- TranslationDownloadService.kt
- ReaderContent
- PdfSourceStorageTest.kt
- countDocumentWords
- formatPlaybackTime
- .play
- BookProvider
- Test
- IndonesianNumbers.kt
- PdfPageSession
- README.md
- Test
- LibraryV2
- BookSourcesSettingsTest.kt
- TuturiumCloud
- Updates.kt
- UtteranceProgressListener
- IndonesianNormalizationTest
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- NativeTranslation
- LongPdfImportTest.kt
- PlaybackNoCrashTest.kt
- CloudAccessException
- TranslationModel
- offlineWordCues
- Book
- BookCatalog.kt
- StorageScreenV2.kt
- MainActivity
- TranslationModel.kt
- Context
- assertequals
- narrationMillisPerWord
- .mapsRepeatedPdfWordsInReadingOrder
- .open
- DocumentImportTest
- locale
- TranslationEngine
- GoogleAccountAccess.kt
- ActiveBookCatalog
- isCompatibleCloudAccount
- SynthesizedAudio
- GoogleAccessRegressionTest
- parseBookCatalog
- readBookConnector
- Test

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
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `ReadingService`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/ReadingService.kt

## Import Cycles
- None detected.

## Communities (134 total, 68 thin omitted)

### Community 2 - "ReadingDocument"
Cohesion: 0.19
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "NarrationPipeline"
Cohesion: 0.17
Nodes (8): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, excluding(), NarrationPipeline, PdfNarrationTest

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
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.18
Nodes (17): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation() (+9 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "Alur kode"
Cohesion: 0.14
Nodes (9): AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderSearchBar(), readerTypeface() (+1 more)

### Community 16 - "Reader.kt"
Cohesion: 0.09
Nodes (3): forPass(), rampedSpeed(), shouldRetrySpeechAtNormalSpeed()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "PreparedSpeech"
Cohesion: 0.18
Nodes (4): MediaReadingCaption, Cue, PreparedSpeech, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "PdfNarration.kt"
Cohesion: 0.10
Nodes (16): buildPdfNarrationPlan(), cells(), PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN (+8 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.14
Nodes (9): alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords() (+1 more)

### Community 26 - "ListeningOptions"
Cohesion: 0.25
Nodes (4): ListeningOptions, prepareSpeech(), safePreparedSpeech(), SpeechControlTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 28 - "OriginalPdfPages.kt"
Cohesion: 0.05
Nodes (3): NestedScrollConnection, MarginOverlay(), PdfMarginSheet()

### Community 29 - "ReadingPace.kt"
Cohesion: 0.34
Nodes (5): newReaderPace(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.26
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 32 - ".get"
Cohesion: 0.22
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "Tuturium.kt"
Cohesion: 0.13
Nodes (6): BookSourcesSettings(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 36 - "ReadingDocument"
Cohesion: 0.15
Nodes (10): generatedTokens(), identify(), Progress, read(), source(), TranslationRequest, TranslationUnavailable, Work (+2 more)

### Community 37 - "WordSelection"
Cohesion: 0.27
Nodes (8): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationProgressPercent(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.09
Nodes (21): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+13 more)

### Community 45 - "WordSelection"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 53 - "ReaderPlaybackBar"
Cohesion: 0.20
Nodes (5): formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), ReadingPosition, ReaderLibraryUpdateTest

### Community 55 - "ReadingTimeline"
Cohesion: 0.25
Nodes (4): readingTimeline(), ReadingTimeline, timelineOptions(), ReadingTimelineTest

### Community 56 - "BookFileFormat"
Cohesion: 0.22
Nodes (8): BookFileFormat, AZW3, DOCX, EPUB, FB2, MOBI, PDF, TEXT

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (14): narrationBoostMb(), OfflineVoice, UtteranceAudioLength, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback (+6 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "ReaderContent"
Cohesion: 0.16
Nodes (14): Reader(), ReaderContent(), ReaderOptions(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet() (+6 more)

### Community 62 - "countDocumentWords"
Cohesion: 0.31
Nodes (4): countDocumentWords(), sortBooks(), seekBySeconds(), LibraryPresentationTest

### Community 63 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 64 - ".play"
Cohesion: 0.10
Nodes (6): OfflineVoiceRuntimeTest, OfflineAudio, Clip, Listener, OfflinePass, PlaybackMetrics

### Community 65 - "BookProvider"
Cohesion: 0.22
Nodes (9): BookProvider, ASIS, AUSTRALIA, BUNKO, GUTENBERG, STANDARD, TEXTOS, UNGLUE (+1 more)

### Community 66 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 67 - "IndonesianNumbers.kt"
Cohesion: 0.15
Nodes (4): encodeNarrationOpus(), NarrationResampler, synthesisRanges(), synthesisThreadCount()

### Community 68 - "PdfPageSession"
Cohesion: 0.20
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 72 - "LibraryV2"
Cohesion: 0.06
Nodes (20): LibraryControlsTest, FolderStore, BookActions, documentWordEnds(), isInLibraryFolder(), BookProgressLabel(), bookRows(), FileArtwork() (+12 more)

### Community 74 - "TuturiumCloud"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "Updates.kt"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "TranslationModel"
Cohesion: 0.22
Nodes (5): hex(), modelContentRangeMatches(), TranslationDownload, TranslationModel, Transfer

### Community 85 - "offlineWordCues"
Cohesion: 0.13
Nodes (11): offlineWordCues(), layoutLines(), PdfLine, nearestPdfWord(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits() (+3 more)

### Community 86 - "Book"
Cohesion: 0.48
Nodes (4): Book, estimatedReadingSpeed(), hasPosition(), readingSpeed()

### Community 88 - "BookCatalog.kt"
Cohesion: 0.14
Nodes (24): accepts(), BookCatalogPage, BookCatalogSection, bookEntry(), bookType(), catalogUrl(), enqueueCatalogDownload(), foldBookSearch() (+16 more)

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.24
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 94 - "narrationMillisPerWord"
Cohesion: 0.80
Nodes (3): libraryReadingLabel(), narrationMillisPerWord(), readingPosition()

### Community 102 - ".open"
Cohesion: 0.15
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, writeBytesSafely(), translationPaging()

### Community 113 - "locale"
Cohesion: 0.23
Nodes (4): catalogRatingIsbn(), CatalogRatings, catalogWorkRating(), CatalogRatingsTest

### Community 114 - "TranslationEngine"
Cohesion: 0.13
Nodes (8): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus, TranslationEngineTest

### Community 115 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 119 - "ActiveBookCatalog"
Cohesion: 0.18
Nodes (18): BookCatalogEntry, BookDownload, bookGenreLabel(), ActiveBookCatalog(), BookCatalogCard(), BookCatalogDetail(), BookCatalogScreen(), BookDownloadAction() (+10 more)

### Community 121 - "SynthesizedAudio"
Cohesion: 0.15
Nodes (6): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, NarrationAudioTest

### Community 124 - "readBookConnector"
Cohesion: 0.50
Nodes (4): checkedSearchTemplate(), connectorFromUrl(), readBookConnector(), ManageBookSourcesScreen()

## Knowledge Gaps
- **33 isolated node(s):** `AUTO`, `CPU`, `GPU`, `NPU`, `AZW3` (+28 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 521 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Alur kode` connect `NarrationPipeline` to `Library`, `DocumentImporter.kt`, `Updates.kt`, `PdfNarration.kt`, `ReadingService`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AUTO`, `CPU`, `GPU` to the rest of the system?**
  _33 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `BookCatalogScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07526881720430108 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `.play`, `TranslationPages`, `ReadingDocument`, `NarrationPipeline`, `PlaybackTest.kt`, `WordSelection`, `ListeningScreens.kt`, `Reader.kt`, `PreparedSpeech`, `Book`, `ListeningOptions`, `ReadingPace.kt`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.10795454545454546 - nodes in this community are weakly interconnected._