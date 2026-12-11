# Graph Report - tuturium-backup53  (2026-12-11)

## Corpus Check
- 147 files · ~111,671 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2096 nodes · 5159 edges · 113 communities (61 shown, 52 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 574 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1ed2dfe5`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Tuturium.kt
- BookCovers.kt
- Library
- Design System: Tuturium
- translation.cpp
- steps
- Tuturium
- with
- DocumentImporter.kt
- IndonesianNumbers.kt
- ModernScreens.kt
- Riset Tuturium
- ReaderContent
- Reader.kt
- NarrationPipeline
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- MediaReadingCaption
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- PdfWordSelection.kt
- TranslationPages
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReaderPlaybackBar
- PdfNarration.kt
- Pass
- DocxPagePreview.kt
- TuturiumCloud
- PdfWordHit
- PreparedSpeech
- WordSelection
- ReaderFlowTest.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Akselerasi Supertonic 3 di Tuturium
- PlaybackTest.kt
- Translation.kt
- ListeningOptions
- DriveBackupJob.kt
- .write
- ReaderVoiceParityTest.kt
- ReaderSheetsV2.kt
- ReadingService
- SupertonicBuffer
- TranslationModel
- LibraryScreenV2.kt
- DocumentImportTest
- dispatchers
- ReadingTimePresentation.kt
- MlKitTranslation
- BackupPolicy
- OfflineTranslationRouteTest
- NarrationOpus.kt
- Theme.kt
- README.md
- MainActivity
- PlaybackNoCrashTest.kt
- Tuturium
- Test
- OfflineAudio.kt
- TranslationModel.kt
- PdfSourceStorageTest.kt
- nearestPdfWord
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- NativeTranslation
- LongPdfImportTest.kt
- .mapsRepeatedPdfWordsInReadingOrder
- Updates.kt
- Alur kode
- TranslationEngineTest.kt
- instrumentationregistry
- LibraryControlsTest
- PDFTextStripper
- StorageV2
- GoogleAccountAccess.kt
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- PdfMarginSettings
- Test
- TranslatedAudioReserve
- Audit data, stabilitas, dan transisi Tuturium
- ReadingTimelineTest.kt
- isCompatibleCloudAccount
- .write
- TuturiumCloud.kt
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 79 edges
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
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `NarrationPipeline`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (113 total, 52 thin omitted)

### Community 0 - "Tuturium.kt"
Cohesion: 0.13
Nodes (5): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 4 - "Library"
Cohesion: 0.05
Nodes (15): Book, Library, BookActions, countDocumentWords(), documentWordEnds(), isInLibraryFolder(), matchesLibraryFilter(), sortBooks() (+7 more)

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

### Community 10 - "DocumentImporter.kt"
Cohesion: 0.07
Nodes (6): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.16
Nodes (15): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+7 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderContent"
Cohesion: 0.10
Nodes (16): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), findReaderMatches(), NarrationPauseControl(), ReaderAppearanceSheet() (+8 more)

### Community 16 - "Reader.kt"
Cohesion: 0.15
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 17 - "NarrationPipeline"
Cohesion: 0.26
Nodes (3): excluding(), NarrationPipeline, IndonesianNormalizationTest

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "MediaReadingCaption"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 22 - "ReadingDocument"
Cohesion: 0.07
Nodes (12): DriveArchiveTest, LibraryV2FlowTest, ReaderFlowTest, DriveArchive, RestoreBook, FolderStore, Bookmark, FolderEditorV2() (+4 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.15
Nodes (9): alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords() (+1 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 28 - "OriginalPdfPages.kt"
Cohesion: 0.05
Nodes (9): clampPdfOffset(), OriginalPdfPages(), NestedScrollConnection, PdfPageIndicator(), PdfPageSession, pdfPanForZoom(), pdfWordOutsideViewport(), PdfZoomAnchor (+1 more)

### Community 29 - "ReaderPlaybackBar"
Cohesion: 0.11
Nodes (12): newReaderPace(), readingTimeline(), playbackTimeCaption(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace, UtteranceAudioLength (+4 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.12
Nodes (14): cells(), layoutLines(), PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN (+6 more)

### Community 32 - "Pass"
Cohesion: 0.38
Nodes (4): Pass, selectSpokenWord(), forPass(), ReaderWordSelectionTest

### Community 33 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 34 - "TuturiumCloud"
Cohesion: 0.25
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 35 - "PdfWordHit"
Cohesion: 0.22
Nodes (7): PdfPageImage(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit, WordHighlightTest

### Community 36 - "PreparedSpeech"
Cohesion: 0.18
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PreparedSpeech

### Community 37 - "WordSelection"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.06
Nodes (33): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+25 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "Translation.kt"
Cohesion: 0.11
Nodes (14): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+6 more)

### Community 52 - "ListeningOptions"
Cohesion: 0.19
Nodes (7): ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 56 - "ReaderSheetsV2.kt"
Cohesion: 0.28
Nodes (7): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet()

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (13): UtteranceProgressListener, narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService (+5 more)

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "LibraryScreenV2.kt"
Cohesion: 0.10
Nodes (10): BookProgressLabel(), bookRows(), FileArtwork(), PinnedBookTitle(), rememberBookCover(), SheetAction(), toggleSelected(), ModernTrash() (+2 more)

### Community 62 - "dispatchers"
Cohesion: 0.26
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ReadingTimePresentation.kt"
Cohesion: 0.24
Nodes (3): libraryReadingLabel(), narrationMillisPerWord(), readingPosition()

### Community 65 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.19
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.18
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 72 - "Tuturium"
Cohesion: 0.16
Nodes (4): MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 73 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.08
Nodes (8): MarginOverlay(), PdfMarginSheet(), formatPlaybackSpeed(), ReaderPlaybackBar(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "Updates.kt"
Cohesion: 0.06
Nodes (15): GoogleUpdateRegressionTest, MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset (+7 more)

### Community 84 - "Alur kode"
Cohesion: 0.23
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 89 - "StorageV2"
Cohesion: 0.19
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 112 - "PdfMarginSettings"
Cohesion: 0.30
Nodes (4): buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, PdfNarrationTest

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 143 - "ReadingTimelineTest.kt"
Cohesion: 0.27
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - ".write"
Cohesion: 0.13
Nodes (7): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, offlineWordCues(), NarrationAudioTest

### Community 146 - "TuturiumCloud.kt"
Cohesion: 0.14
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **28 isolated node(s):** `CPU`, `GPU`, `NPU`, `DOWNLOADING`, `FAILED` (+23 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 522 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `Library`, `PreparedSpeech`, `WordSelection`, `ListeningScreens.kt`, `NarrationPipeline`, `PlaybackTest.kt`, `Alur kode`, `MediaReadingCaption`, `ReadingDocument`, `ListeningOptions`, `TranslationPages`, `LibraryScreenV2.kt`, `ReaderPlaybackBar`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CPU`, `GPU`, `NPU` to the rest of the system?**
  _28 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Tuturium.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1341991341991342 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `Library`, `DocumentImporter.kt`, `NarrationPipeline`, `Updates.kt`, `ReadingService`, `PdfNarration.kt`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10526315789473684 - nodes in this community are weakly interconnected._