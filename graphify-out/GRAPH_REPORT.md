# Graph Report - Tuturium  (2026-12-12)

## Corpus Check
- 151 files · ~113,883 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2177 nodes · 5317 edges · 143 communities (71 shown, 72 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 580 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `94575576`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- ReaderFlowTest.kt
- DocxPagePreview.kt
- Library
- Design System: Tuturium
- NarrationAudioCache.kt
- steps
- Tuturium
- with
- DocumentImporter.kt
- MainActivity.kt
- IndonesianNumbers.kt
- ModernScreens.kt
- Riset Tuturium
- ReaderSheetsV2.kt
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- GoogleUpdateRegressionTest
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- narrationGain
- PdfWordSelection.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingPace.kt
- PdfNarration.kt
- assertequals
- Book
- .open
- .markDirty
- ReadingService.kt
- Pass
- ReaderContent
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- .speakPrepared
- PlaybackTest.kt
- Translation.kt
- WordSelection
- Context
- .write
- PdfContentKind
- UtteranceProgressListener
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- Reader.kt
- DocumentImportTest.kt
- dispatchers
- ListeningOptions
- MlKitTranslation
- DriveArchive
- Test
- file
- PdfPageSession
- README.md
- MainActivity
- OfflineAudio.kt
- LibraryV2
- AndroidJUnit4
- .play
- TranslationModel.kt
- OriginalPdfPages
- Updates
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- PdfPageImage
- DriveAppDataClient
- PreparedSpeech
- pdfHighlightBands
- StorageScreenV2.kt
- GoogleAccountAccess.kt
- .prefs
- ReadingTimeline
- NeuralVoiceService.kt
- IncrementalDriveBackupTest.kt
- DocumentImportTest
- isInLibraryFolder
- NativeTranslation
- Test
- Supertonic adaptif · Tuturium 1.3.17
- LanguagePackStatus
- PdfWordHit
- PreparedSpeech
- IncrementalDriveArchive
- Test
- SupertonicOrt
- .enqueueGoogleSegment
- NarrationPipeline
- Rujukan audit transisi dan kelancaran Tuturium
- pdfHighlightBands
- ReaderPlaybackBar
- countDocumentWords
- formatPlaybackTime
- .synthesize
- pdfHighlightWords
- .manualSourceAndNativeAbiLoadWithoutModelDownload
- .mapsRepeatedPdfWordsInReadingOrder
- Alur kode
- Context
- AutomaticSpeed
- Rujukan audit transisi dan kelancaran Tuturium
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- SynthesizedAudio
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 80 edges
2. `ReadingService` - 65 edges
3. `Section` - 56 edges
4. `ListeningOptions` - 46 edges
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
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt

## Import Cycles
- None detected.

## Communities (143 total, 72 thin omitted)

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
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.13
Nodes (16): rememberBookCover(), DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation() (+8 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderSheetsV2.kt"
Cohesion: 0.16
Nodes (8): AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderSearchBar(), readerTypeface()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.08
Nodes (21): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+13 more)

### Community 22 - "ReadingDocument"
Cohesion: 0.15
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "narrationGain"
Cohesion: 0.28
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.13
Nodes (8): closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingPace.kt"
Cohesion: 0.28
Nodes (5): newReaderPace(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace

### Community 30 - "PdfNarration.kt"
Cohesion: 0.16
Nodes (8): cells(), layoutLines(), PdfContentSpan, PdfLine, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "Book"
Cohesion: 0.27
Nodes (10): Book, BookProgressLabel(), bookRows(), PinnedBookTitle(), estimatedReadingSpeed(), hasPosition(), libraryReadingLabel(), narrationMillisPerWord() (+2 more)

### Community 33 - ".open"
Cohesion: 0.22
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.23
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 35 - "ReadingService.kt"
Cohesion: 0.13
Nodes (4): availableVoices(), choice(), indonesianCandidates(), offlineVoices()

### Community 37 - "Pass"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 38 - "ReaderContent"
Cohesion: 0.09
Nodes (20): ModernTrash(), Reader(), ReaderContent(), ReaderOptions(), RenameBookSheet(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle() (+12 more)

### Community 40 - "release-notes.md"
Cohesion: 0.05
Nodes (36): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+28 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - ".speakPrepared"
Cohesion: 0.22
Nodes (3): OfflineVoice, ReadingSettings, OfflineVoiceCatalogTest

### Community 50 - "PlaybackTest.kt"
Cohesion: 0.11
Nodes (3): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest

### Community 51 - "Translation.kt"
Cohesion: 0.17
Nodes (8): BlockPriority, downloadLanguagePacks(), generatedTokens(), Progress, read(), TranslationUnavailable, Work, write()

### Community 52 - "WordSelection"
Cohesion: 0.18
Nodes (9): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationPages, TranslationSource (+1 more)

### Community 53 - "Context"
Cohesion: 0.10
Nodes (8): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, DriveBackupJob, BackupPolicyTest

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 57 - "ReadingService"
Cohesion: 0.16
Nodes (4): Playback, ReadingService, OfflineSession, Callback

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel.kt"
Cohesion: 0.27
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "Reader.kt"
Cohesion: 0.05
Nodes (6): FileArtwork(), SheetAction(), toggleSelected(), forPass(), rampedSpeed(), shouldRetrySpeechAtNormalSpeed()

### Community 62 - "dispatchers"
Cohesion: 0.37
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.25
Nodes (3): ListeningOptions, prepareSpeech(), SpeechControlTest

### Community 65 - "DriveArchive"
Cohesion: 0.26
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 66 - "Test"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 72 - "LibraryV2"
Cohesion: 0.08
Nodes (9): LibraryControlsTest, LibraryV2FlowTest, FolderStore, BookActions, documentWordEnds(), FolderEditorV2(), LibraryV2(), ModernLibrary() (+1 more)

### Community 73 - "AndroidJUnit4"
Cohesion: 0.32
Nodes (4): modelDownloadPercent(), modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 74 - ".play"
Cohesion: 0.16
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PlaybackMetrics

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.09
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.33
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 81 - "PdfPageImage"
Cohesion: 0.20
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor

### Community 83 - "DriveAppDataClient"
Cohesion: 0.13
Nodes (8): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException

### Community 84 - "PreparedSpeech"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.22
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.15
Nodes (4): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), GoogleAccessRegressionTest

### Community 95 - ".prefs"
Cohesion: 0.20
Nodes (8): SupertonicSettings(), VoicePerformance, VoiceQuality, AUTO, HIGH, LOW, MEDIUM, ULTRA

### Community 97 - "ReadingTimeline"
Cohesion: 0.25
Nodes (4): readingTimeline(), ReadingTimeline, timelineOptions(), ReadingTimelineTest

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 106 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 107 - "LanguagePackStatus"
Cohesion: 0.50
Nodes (4): LanguagePackStatus, DOWNLOADING, FAILED, READY

### Community 112 - "PdfWordHit"
Cohesion: 0.25
Nodes (8): MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, alignPdfHits(), PdfWordHit, PdfNarrationTest

### Community 113 - "PreparedSpeech"
Cohesion: 0.21
Nodes (3): excluding(), PreparedSpeech, safePreparedSpeech()

### Community 115 - "IncrementalDriveArchive"
Cohesion: 0.38
Nodes (6): IncrementalDriveArchive, Asset, Index, LocalAsset, Packed, Result

### Community 117 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.17
Nodes (9): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Audit Google dan pembaruan Tuturium 1.3.6, Identitas dan Google Cloud, Temuan (+1 more)

### Community 122 - "pdfHighlightBands"
Cohesion: 0.31
Nodes (4): PdfHighlightBand, pdfHighlightBands(), pdfSentenceHighlightHits(), WordHighlightTest

### Community 123 - "ReaderPlaybackBar"
Cohesion: 0.29
Nodes (4): formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), ReadingPosition

### Community 124 - "countDocumentWords"
Cohesion: 0.31
Nodes (4): countDocumentWords(), sortBooks(), seekBySeconds(), LibraryPresentationTest

### Community 125 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 132 - "Alur kode"
Cohesion: 0.40
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 136 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.50
Nodes (4): Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.36
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "SynthesizedAudio"
Cohesion: 0.27
Nodes (5): NarrationAudioCache, AudioCue, synthesisRanges(), SynthesizedAudio, offlineWordCues()

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **33 isolated node(s):** `DOWNLOADING`, `FAILED`, `READY`, `CPU`, `GPU` (+28 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 559 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **72 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `Alur kode`, `AutomaticSpeed`, `ReadingDocument`, `ReadingPace.kt`, `Book`, `ReadingService.kt`, `ListeningScreens.kt`, `.speakPrepared`, `PlaybackTest.kt`, `Translation.kt`, `WordSelection`, `ListeningOptions`, `.play`, `PreparedSpeech`, `PreparedSpeech`, `.enqueueGoogleSegment`, `NarrationPipeline`, `.publish`, `.synthesize`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DOWNLOADING`, `FAILED`, `READY` to the rest of the system?**
  _33 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07142857142857142 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `.manualSourceAndNativeAbiLoadWithoutModelDownload`, `Library`, `DocumentImporter.kt`, `PdfNarration.kt`, `Book`, `.open`, `Pass`, `ReaderContent`, `ListeningScreens.kt`, `.speakPrepared`, `WordSelection`, `.write`, `ReadingService`, `ReadingTimeline`, `ListeningOptions`, `DriveArchive`, `LibraryV2`, `ReadingTimeline`, `PdfWordHit`, `PreparedSpeech`, `NarrationPipeline`, `ReaderPlaybackBar`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.10984848484848485 - nodes in this community are weakly interconnected._