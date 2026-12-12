# Graph Report - Tuturium  (2026-12-12)

## Corpus Check
- 150 files · ~113,527 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2158 nodes · 5277 edges · 120 communities (65 shown, 55 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 580 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b56d8dd1`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- Test
- ReaderFlowTest.kt
- DocxPagePreview.kt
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
- ReaderSheetsV2.kt
- DriveArchive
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
- ReadingTimePresentation.kt
- PdfNarration.kt
- assertequals
- LibraryScreenV2.kt
- .open
- .markDirty
- LibraryV2FlowTest
- WordSelection
- ReaderContent
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- Tuturium.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- PlaybackTest.kt
- Translation.kt
- ListeningOptions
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
- Writer
- MlKitTranslation
- androidx
- Test
- file
- PdfPageSession
- README.md
- MainActivity
- PlaybackTest.kt
- LibraryV2
- AndroidJUnit4
- .play
- .parseLatestRelease
- OriginalPdfPages
- Updates
- TuturiumAccountScreen.kt
- TuturiumMenus.kt
- PdfPageImage
- DriveAppDataClient
- PreparedSpeech
- pdfHighlightBands
- DocxPagePreview.kt
- GoogleAccountAccess.kt
- .prefs
- instrumentationregistry
- DocumentImportTest
- isInLibraryFolder
- NativeTranslation
- Test
- Supertonic adaptif · Tuturium 1.3.17
- LanguagePackStatus
- PdfNarration.kt
- Test
- Rujukan audit transisi dan kelancaran Tuturium
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- SynthesizedAudio
- TuturiumCloud.kt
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
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (120 total, 55 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.20
Nodes (3): Release, UpdateCheckException, Updates

### Community 1 - "Test"
Cohesion: 0.15
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 4 - "Library"
Cohesion: 0.05
Nodes (13): Book, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta(), formatPlaybackTime() (+5 more)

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
Cohesion: 0.13
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderSheetsV2.kt"
Cohesion: 0.15
Nodes (8): AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderSearchBar(), readerTypeface()

### Community 17 - "DriveArchive"
Cohesion: 0.12
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 22 - "ReadingDocument"
Cohesion: 0.16
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "narrationGain"
Cohesion: 0.21
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.13
Nodes (15): alignPdfHits(), closePdfToken(), matchPdfWords(), nearestPdfWord(), ocrPdfWordHits(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords() (+7 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.08
Nodes (18): documentWordEnds(), newReaderPace(), readingTimeline(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+10 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.22
Nodes (6): Alur kode, PdfContentSpan, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "LibraryScreenV2.kt"
Cohesion: 0.12
Nodes (7): BookProgressLabel(), bookRows(), FileArtwork(), PinnedBookTitle(), rememberBookCover(), SheetAction(), toggleSelected()

### Community 33 - ".open"
Cohesion: 0.20
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.23
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 37 - "WordSelection"
Cohesion: 0.19
Nodes (6): Pass, selectSpokenWord(), WordSelection, ReaderLibraryUpdateTest, ReaderUpdateTest, ReaderWordSelectionTest

### Community 38 - "ReaderContent"
Cohesion: 0.24
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), RenameBookSheet(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet() (+4 more)

### Community 40 - "release-notes.md"
Cohesion: 0.05
Nodes (36): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+28 more)

### Community 45 - "Tuturium.kt"
Cohesion: 0.13
Nodes (3): BookRow(), LibraryScreen(), PasteDialog()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "Translation.kt"
Cohesion: 0.14
Nodes (10): BlockPriority, downloadLanguagePacks(), generatedTokens(), Progress, read(), TranslationRequest, TranslationUnavailable, Work (+2 more)

### Community 52 - "ListeningOptions"
Cohesion: 0.08
Nodes (17): ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), splitTranslationText(), TranslatedPage (+9 more)

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel.kt"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "Reader.kt"
Cohesion: 0.08
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 62 - "dispatchers"
Cohesion: 0.37
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 65 - "androidx"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 66 - "Test"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 69 - "README.md"
Cohesion: 0.20
Nodes (6): Graphify, Mengerjakan perubahan, Rilis, Tuturium, Alur narasi Tuturium 1.3.19, Benchmark

### Community 70 - "MainActivity"
Cohesion: 0.19
Nodes (3): googleAccessMessage(), isAccountReauthFailure(), MainActivity

### Community 72 - "LibraryV2"
Cohesion: 0.37
Nodes (4): FolderStore, FolderEditorV2(), LibraryV2(), ModernLibrary()

### Community 73 - "AndroidJUnit4"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 74 - ".play"
Cohesion: 0.09
Nodes (6): OfflineVoiceRuntimeTest, OfflineAudio, Clip, Listener, OfflinePass, PlaybackMetrics

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.10
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "TuturiumMenus.kt"
Cohesion: 0.11
Nodes (9): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider(), MenuFrameRate(), TuturiumDialog() (+1 more)

### Community 81 - "PdfPageImage"
Cohesion: 0.22
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor

### Community 83 - "DriveAppDataClient"
Cohesion: 0.06
Nodes (12): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset, Index (+4 more)

### Community 84 - "PreparedSpeech"
Cohesion: 0.18
Nodes (5): MediaReadingCaption, Cue, forPass(), PreparedSpeech, MediaReadingCaptionTest

### Community 89 - "DocxPagePreview.kt"
Cohesion: 0.12
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 95 - ".prefs"
Cohesion: 0.20
Nodes (8): SupertonicSettings(), VoicePerformance, VoiceQuality, AUTO, HIGH, LOW, MEDIUM, ULTRA

### Community 101 - "instrumentationregistry"
Cohesion: 0.23
Nodes (3): IncrementalDriveBackupTest, LibraryControlsTest, Bookmark

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 106 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 107 - "LanguagePackStatus"
Cohesion: 0.50
Nodes (4): LanguagePackStatus, DOWNLOADING, FAILED, READY

### Community 112 - "PdfNarration.kt"
Cohesion: 0.13
Nodes (11): excluding(), NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine (+3 more)

### Community 117 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.27
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "SynthesizedAudio"
Cohesion: 0.25
Nodes (6): NarrationAudioCache, AudioCue, synthesisRanges(), synthesisThreadCount(), SynthesizedAudio, offlineWordCues()

### Community 146 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **33 isolated node(s):** `AUTO`, `LOW`, `MEDIUM`, `HIGH`, `ULTRA` (+28 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 555 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `Library`, `DocumentImporter.kt`, `DriveArchive`, `ReadingTimePresentation.kt`, `PdfNarration.kt`, `.open`, `LibraryV2FlowTest`, `WordSelection`, `ReaderContent`, `ListeningScreens.kt`, `Translation.kt`, `ListeningOptions`, `.write`, `ReadingService`, `ReadingTimeline`, `Reader.kt`, `LibraryV2`, `OriginalPdfPages`, `instrumentationregistry`, `Test`, `PdfNarration.kt`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AUTO`, `LOW`, `MEDIUM` to the rest of the system?**
  _33 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07301587301587302 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `Library`, `.play`, `ListeningScreens.kt`, `PdfNarration.kt`, `PlaybackTest.kt`, `Translation.kt`, `PreparedSpeech`, `ListeningOptions`, `ReadingDocument`, `ReadingTimePresentation.kt`, `PdfNarration.kt`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.0546218487394958 - nodes in this community are weakly interconnected._