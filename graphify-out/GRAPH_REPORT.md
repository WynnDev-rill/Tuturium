# Graph Report - t  (2026-12-28)

## Corpus Check
- 161 files · ~122,215 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2341 nodes · 5640 edges · 145 communities (77 shown, 68 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 591 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `41f151f5`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- LibraryV2FlowTest
- ReaderFlowTest.kt
- BookCovers
- Library
- Design System: Tuturium
- Session
- steps
- Tuturium
- with
- DocumentImporter
- IndonesianNumbers.kt
- ModernScreens.kt
- steps
- ReaderContent
- DocumentImporter.kt
- NarrationOpus.kt
- with
- benchmark-adaptive-supertonic.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- LibraStyleClassifier
- NarrationPipeline
- DocxPagePreview.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- TranslationBlock
- TranslationPages
- benchmark-adaptive-supertonic.py
- Pass
- BackupPolicy
- TuturiumCloud
- translation.cpp
- BookActions
- PreparedSpeech
- TuturiumMenus.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- PreparedSpeech
- PlaybackTest.kt
- Translation.kt
- Theme.kt
- TranslationDownloadService.kt
- .write
- messagedigest
- ReadingTimeline
- ReadingService
- SupertonicBuffer
- TranslationModel
- TranslationModel.kt
- OfflineVoices.kt
- ListeningOptions
- .progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress
- Java_id_tuturium_app_NativeTranslation_translate
- OfflineTranslationRouteTest
- VoiceQuality
- Java_id_tuturium_app_LibraNative_synthesizeNative
- README.md
- MainActivity
- DocumentImportTest
- Runtime
- TranslationModel.kt
- bookRows
- LibraryControlsTest
- IndonesianNormalizationTest
- Test
- LibraryScreenV2.kt
- SettingsScreen.kt
- LocalZipTransfer
- OriginalPdfPages
- offlineWordCues
- DriveAppDataClient
- LibraryV2
- LibraNative
- TuturiumAccountScreen.kt
- PdfNarrationPlan
- PdfContentKind
- GoogleAccountAccess.kt
- Alur kode
- RequestDeleter
- ReaderLayout
- .findsNearestWordOnSameLineButNotAcrossPage
- LibraStyle
- ResultDeleter
- ReadingTimePresentation.kt
- Libra TTS — runtime dan pengukuran
- Akselerasi Supertonic 3 di Tuturium
- build-libra-runtime.sh
- PdfMarginSheet
- PdfMarginSettings
- isInLibraryFolder
- PdfSourceStorageTest.kt
- Book
- SupertonicSettings
- modelDownloadPercent
- Supertonic adaptif · Tuturium 1.3.17
- .sync
- PlaybackTest.kt
- LocalZipTransfer
- DriveAppDataClient.kt
- ImportTextSections
- TranslatedAudioReserve
- PdfNarration.kt
- matchPdfWords
- MlKitTranslation
- Audit data, stabilitas, dan transisi Tuturium
- FilterInputStream
- formatPlaybackTime
- LongPdfImportTest.kt
- PdfWordStripper
- .manualSourceAndNativeAbiLoadWithoutModelDownload
- PDFTextStripper
- Writer
- PlaybackNoCrashTest.kt
- pdfTranslatedWordIndex
- TranslationEngineTest.kt
- isCompatibleCloudAccount
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 82 edges
2. `ReadingService` - 65 edges
3. `Section` - 59 edges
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
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `OfflineAudio`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/OfflineAudio.kt

## Import Cycles
- None detected.

## Communities (145 total, 68 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.13
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "Session"
Cohesion: 0.11
Nodes (12): append_tokens(), bytes(), decode(), Session, cached_prefix, context, decode_ms, hexagon (+4 more)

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
Cohesion: 0.11
Nodes (23): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+15 more)

### Community 14 - "steps"
Cohesion: 0.06
Nodes (33): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, RELEASE_SHA, TAG, TUTURIUM_STORE_PASSWORD (+25 more)

### Community 15 - "ReaderContent"
Cohesion: 0.13
Nodes (13): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+5 more)

### Community 18 - "with"
Cohesion: 0.07
Nodes (26): TUTURIUM_LIBRA_ABIS, TUTURIUM_LIBRA_GPU, jobs, package, name, on, pull_request, push (+18 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.21
Nodes (3): latency(), main(), main()

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.14
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 22 - "ReadingDocument"
Cohesion: 0.14
Nodes (7): DriveArchiveTest, ReaderFlowTest, Bookmark, readingTimeline(), DocumentTextIndex, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "LibraStyleClassifier"
Cohesion: 0.15
Nodes (4): LibraStyleClassifier, Model, Prediction, LibraStyleClassifierTest

### Community 25 - "NarrationPipeline"
Cohesion: 0.30
Nodes (3): excluding(), NarrationPipeline, PdfNarrationTest

### Community 26 - "DocxPagePreview.kt"
Cohesion: 0.14
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "TranslationBlock"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 30 - "TranslationPages"
Cohesion: 0.27
Nodes (3): TranslationPages, translationPaging(), TranslationPagesTest

### Community 31 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.20
Nodes (7): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors()

### Community 32 - "Pass"
Cohesion: 0.44
Nodes (3): Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 34 - "TuturiumCloud"
Cohesion: 0.25
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 37 - "PreparedSpeech"
Cohesion: 0.08
Nodes (7): OfflineVoiceRuntimeTest, OfflineAudio, Clip, Listener, OfflinePass, PlaybackMetrics, PreparedSpeech

### Community 38 - "TuturiumMenus.kt"
Cohesion: 0.12
Nodes (10): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), MenuFrameRate() (+2 more)

### Community 40 - "release-notes.md"
Cohesion: 0.04
Nodes (45): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+37 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.08
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "PreparedSpeech"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 51 - "Translation.kt"
Cohesion: 0.13
Nodes (12): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+4 more)

### Community 54 - ".write"
Cohesion: 0.23
Nodes (5): libraContextForPass(), libraThreadCount(), OfflineSynth, synthesisRanges(), synthesisThreadCount()

### Community 55 - "messagedigest"
Cohesion: 0.16
Nodes (6): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, NarrationAudioTest

### Community 56 - "ReadingTimeline"
Cohesion: 0.20
Nodes (4): ReadingTimeline, timelineOptions(), LargeBookTest, ReadingTimelineTest

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (14): narrationBoostMb(), OfflineVoice, UtteranceAudioLength, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback (+6 more)

### Community 58 - "SupertonicBuffer"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 62 - "OfflineVoices.kt"
Cohesion: 0.35
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.20
Nodes (7): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 64 - ".progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress"
Cohesion: 0.28
Nodes (3): IncrementalDriveBackupTest, MemoryDrive, Stored

### Community 65 - "Java_id_tuturium_app_NativeTranslation_translate"
Cohesion: 0.26
Nodes (10): cancelled(), elapsed_ms(), fail(), Java_id_tuturium_app_NativeTranslation_cancel(), Java_id_tuturium_app_NativeTranslation_close(), Java_id_tuturium_app_NativeTranslation_epoch(), Java_id_tuturium_app_NativeTranslation_generatedTokens(), Java_id_tuturium_app_NativeTranslation_open() (+2 more)

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "VoiceQuality"
Cohesion: 0.14
Nodes (11): AdaptiveVoice, synthesisCost(), updatedCost(), VoiceQuality, AUTO, HIGH, LOW, MEDIUM (+3 more)

### Community 68 - "Java_id_tuturium_app_LibraNative_synthesizeNative"
Cohesion: 0.26
Nodes (8): check_status(), get_runtime(), Java_id_tuturium_app_LibraNative_cancelNative(), Java_id_tuturium_app_LibraNative_createNative(), Java_id_tuturium_app_LibraNative_destroyNative(), Java_id_tuturium_app_LibraNative_synthesizeNative(), throw_io(), utf8()

### Community 69 - "README.md"
Cohesion: 0.12
Nodes (10): Alur narasi Tuturium 1.3.19, Benchmark, Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium (+2 more)

### Community 72 - "Runtime"
Cohesion: 0.12
Nodes (8): Runtime, backend, model, registry, run_mutex, session, session_mutex, threads

### Community 74 - "bookRows"
Cohesion: 0.25
Nodes (6): BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), rememberBookCover()

### Community 78 - "LibraryScreenV2.kt"
Cohesion: 0.06
Nodes (6): SheetAction(), toggleSelected(), humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.33
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 80 - "LocalZipTransfer"
Cohesion: 0.22
Nodes (3): DriveArchive, RestoreBook, SpaceRequired

### Community 81 - "OriginalPdfPages"
Cohesion: 0.19
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor, PdfTextSession

### Community 83 - "DriveAppDataClient"
Cohesion: 0.25
Nodes (3): DriveAppDataClient, RemoteFile, DriveBackupTransport

### Community 87 - "TuturiumAccountScreen.kt"
Cohesion: 0.07
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 89 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 91 - "Alur kode"
Cohesion: 0.29
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 93 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 95 - "LibraStyle"
Cohesion: 0.10
Nodes (16): LibraStyle, AUTO, CALM, CHEERFUL, DOCUMENTARY, DRAMATIC, EXCITED, FRIGHTENED (+8 more)

### Community 97 - "ReadingTimePresentation.kt"
Cohesion: 0.11
Nodes (14): newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace (+6 more)

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 102 - "PdfMarginSettings"
Cohesion: 0.41
Nodes (3): PdfMarginSettings, PdfNarrationStore, Key

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 106 - "Book"
Cohesion: 0.23
Nodes (6): Book, sortBooks(), estimatedReadingSpeed(), hasPosition(), readingSpeed(), LibraryPresentationTest

### Community 107 - "SupertonicSettings"
Cohesion: 0.27
Nodes (4): LibraStylePreferences, SupertonicSettings(), VoicePerformance, VoiceSettingRow()

### Community 108 - "modelDownloadPercent"
Cohesion: 0.32
Nodes (4): modelDownloadPercent(), modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 109 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 110 - ".sync"
Cohesion: 0.37
Nodes (6): IncrementalDriveArchive, Asset, Index, LocalAsset, Packed, Result

### Community 113 - "DriveAppDataClient.kt"
Cohesion: 0.23
Nodes (3): remainingDriveBytes(), requireDriveSpace(), DriveCapacityTest

### Community 114 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 118 - "PdfNarration.kt"
Cohesion: 0.27
Nodes (6): buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfWordHit

### Community 119 - "matchPdfWords"
Cohesion: 0.29
Nodes (4): closePdfToken(), matchPdfWords(), pdfKey(), ReaderUpdateTest

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 123 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 130 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **55 isolated node(s):** `DOWNLOADING`, `FAILED`, `READY`, `CPU`, `GPU` (+50 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 610 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `LibraryV2FlowTest`, `PlaybackNoCrashTest.kt`, `Library`, `DocumentImporter`, `ReaderContent`, `NarrationPipeline`, `DocxPagePreview.kt`, `TranslationPages`, `ListeningScreens.kt`, `PlaybackTest.kt`, `.write`, `ReadingTimeline`, `ReadingService`, `SupertonicBuffer`, `ListeningOptions`, `.progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress`, `IndonesianNormalizationTest`, `LocalZipTransfer`, `LibraryV2`, `PdfNarrationPlan`, `ReaderLayout`, `ReadingTimePresentation.kt`, `PdfMarginSettings`, `PdfSourceStorageTest.kt`, `PlaybackTest.kt`, `PdfNarration.kt`, `.manualSourceAndNativeAbiLoadWithoutModelDownload`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 52 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 52 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DOWNLOADING`, `FAILED`, `READY` to the rest of the system?**
  _55 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Updates.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `Updates.kt`, `Library`, `PreparedSpeech`, `DocumentImporter`, `LibraNative`, `PdfNarrationPlan`, `NarrationPipeline`, `ReadingService`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `LibraryV2FlowTest` be split into smaller, more focused modules?**
  _Cohesion score 0.1339031339031339 - nodes in this community are weakly interconnected._