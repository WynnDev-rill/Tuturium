# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 142 files · ~107,159 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2010 nodes · 4833 edges · 138 communities (60 shown, 78 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 545 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `58d5e271`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PreparedSpeech
- TranslationPages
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
- Alur kode
- Reader.kt
- Theme.kt
- with
- benchmark-adaptive-supertonic.py
- MlKitTranslation.kt
- PdfMarginSettings
- LibraryV2
- Benchmark Supertonic 3 · Tuturium 1.3.12
- DocumentImportTest
- PdfWordSelection.kt
- ListeningOptions
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReaderPlaybackBar
- DocxPagePreview
- PlaybackTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- Tuturium.kt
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
- file
- TranslationReaderTest.kt
- LocalTranslationModels.kt
- instrumentationregistry
- .load
- PdfContentKind
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- TuturiumCloud.kt
- isInLibraryFolder
- .open
- ReaderLayout
- .play
- Test
- .write
- PdfPageSession
- README.md
- TranslationEngine
- SynthesizedAudio
- ReaderContent
- TuturiumCloud
- Updates
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- file
- CloudAccessException
- androidx
- offlineWordCues
- nearestPdfWord
- StorageScreenV2.kt
- MainActivity
- Color
- Supertonic adaptif · Tuturium 1.3.17
- Composable
- LibraryScreenV2.kt
- GoogleAccountAccess.kt
- isCompatibleCloudAccount
- GoogleAccessRegressionTest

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

## Communities (138 total, 78 thin omitted)

### Community 0 - "PreparedSpeech"
Cohesion: 0.24
Nodes (3): OfflineVoiceRuntimeTest, OfflinePass, PreparedSpeech

### Community 2 - "ReadingDocument"
Cohesion: 0.15
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "PdfNarration.kt"
Cohesion: 0.30
Nodes (3): excluding(), NarrationPipeline, PdfNarrationTest

### Community 4 - "Library"
Cohesion: 0.06
Nodes (15): RestoreBook, Book, Bookmark, Library, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta() (+7 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "NarrationAudioCache.kt"
Cohesion: 0.06
Nodes (29): accelerator(), append_tokens(), ascii_metadata(), bytes(), cancelled(), Clock, decode(), elapsed_ms() (+21 more)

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
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (19): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+11 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "Alur kode"
Cohesion: 0.12
Nodes (13): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+5 more)

### Community 16 - "Reader.kt"
Cohesion: 0.08
Nodes (6): ReaderTranslationSheet(), TranslationPageContent(), TranslationProgressBadge(), forPass(), rampedSpeed(), shouldRetrySpeechAtNormalSpeed()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "PdfMarginSettings"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 22 - "LibraryV2"
Cohesion: 0.09
Nodes (9): LibraryV2FlowTest, FolderStore, BookActions, documentWordEnds(), BookProgressLabel(), bookRows(), FolderEditorV2(), LibraryV2() (+1 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "DocumentImportTest"
Cohesion: 0.07
Nodes (26): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, DocumentImportTest, MarginOverlay(), PdfMarginSheet() (+18 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.15
Nodes (9): alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords() (+1 more)

### Community 26 - "ListeningOptions"
Cohesion: 0.21
Nodes (4): ListeningOptions, prepareSpeech(), safePreparedSpeech(), SpeechControlTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReaderPlaybackBar"
Cohesion: 0.08
Nodes (18): newReaderPace(), pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+10 more)

### Community 31 - "DocxPagePreview"
Cohesion: 0.31
Nodes (4): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPreviewPositionTest

### Community 33 - "PlaybackTest.kt"
Cohesion: 0.11
Nodes (3): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.13
Nodes (12): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium (+4 more)

### Community 35 - "Tuturium.kt"
Cohesion: 0.12
Nodes (4): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog()

### Community 36 - "ReadingDocument"
Cohesion: 0.18
Nodes (8): generatedTokens(), Progress, read(), TranslationRequest, TranslationUnavailable, Work, write(), TranslationSettings

### Community 37 - "WordSelection"
Cohesion: 0.28
Nodes (6): splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.08
Nodes (23): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+15 more)

### Community 45 - "WordSelection"
Cohesion: 0.27
Nodes (5): Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.08
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 53 - "LocalTranslationModels.kt"
Cohesion: 0.13
Nodes (8): GgufProfile, HUNYUAN, INSTRUCT, TRANSLATEGEMMA, LocalGguf, LocalTranslationModels, translationProfile(), GgufProfileTest

### Community 55 - ".load"
Cohesion: 0.29
Nodes (3): readingTimeline(), ReadingTimeline, timelineOptions()

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "TuturiumCloud.kt"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 61 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 63 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 64 - ".play"
Cohesion: 0.10
Nodes (4): OfflineAudio, Clip, Listener, PlaybackMetrics

### Community 66 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 67 - ".write"
Cohesion: 0.07
Nodes (17): refreshOfflineModels(), amplifyNarration(), NarrationAudioCache, narrationGain(), encodeNarrationOpus(), NarrationResampler, AudioCue, OfflineSynth (+9 more)

### Community 68 - "PdfPageSession"
Cohesion: 0.22
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay()

### Community 70 - "TranslationEngine"
Cohesion: 0.13
Nodes (8): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus, TranslationEngineTest

### Community 72 - "ReaderContent"
Cohesion: 0.17
Nodes (3): MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 74 - "TuturiumCloud"
Cohesion: 0.25
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "Updates"
Cohesion: 0.19
Nodes (3): Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.31
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "androidx"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 85 - "offlineWordCues"
Cohesion: 0.19
Nodes (7): PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit, ReaderLibraryUpdateTest, WordHighlightTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.24
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 91 - "Color"
Cohesion: 0.14
Nodes (5): hex(), modelContentRangeMatches(), ModelDownloadError, strongModelEtag(), TranslationDownloadProtocolTest

### Community 94 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 104 - "LibraryScreenV2.kt"
Cohesion: 0.12
Nodes (3): FileArtwork(), SheetAction(), toggleSelected()

### Community 115 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

## Knowledge Gaps
- **21 isolated node(s):** `model`, `context`, `cached_prefix`, `ticket`, `prefill_ms` (+16 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 527 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **78 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `.play`, `TranslationPages`, `ReadingDocument`, `PdfNarration.kt`, `Library`, `WordSelection`, `PlaybackTest.kt`, `ReadingDocument`, `ListeningScreens.kt`, `PdfMarginSettings`, `DocumentImportTest`, `ListeningOptions`, `ReaderPlaybackBar`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `model`, `context`, `cached_prefix` to the rest of the system?**
  _21 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReadingDocument` be split into smaller, more focused modules?**
  _Cohesion score 0.14761904761904762 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `DocumentImportTest` to `PdfNarration.kt`, `Library`, `DocumentImporter.kt`, `Updates`, `ReadingService`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.05706760316066725 - nodes in this community are weakly interconnected._