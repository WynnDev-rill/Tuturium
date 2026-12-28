# Graph Report - t  (2026-12-28)

## Corpus Check
- 159 files · ~120,782 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2305 nodes · 5549 edges · 146 communities (80 shown, 66 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 578 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8ed1de7a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates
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
- .progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress
- with
- benchmark-adaptive-supertonic.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- LibraStyleClassifier
- PdfWordSelection.kt
- DocxPagePreview.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- StorageV2
- PdfNarrationPlan
- ReadingService.kt
- Pass
- BackupPolicy
- TuturiumCloud
- translation.cpp
- ReadingTimePresentation.kt
- .play
- TuturiumMenus.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ReadingModel.kt
- profile-android.sh
- update-graph.sh
- .notification
- PlaybackTest.kt
- Translation.kt
- Theme.kt
- TranslationDownloadService.kt
- .write
- PdfContentKind
- UtteranceProgressListener
- ReadingService
- SupertonicBuffer
- TranslationModel
- TranslationModel.kt
- LongPdfImportTest.kt
- OfflineVoices.kt
- ListeningOptions
- DriveArchive
- Java_id_tuturium_app_NativeTranslation_translate
- OfflineTranslationRouteTest
- SynthesizedAudio
- Java_id_tuturium_app_LibraNative_synthesizeNative
- README.md
- MainActivity
- LibraStyle
- Runtime
- TranslationModel.kt
- LibraryScreenV2.kt
- ReadingPace.kt
- IndonesianNormalizationTest
- Test
- Reader.kt
- SettingsScreen.kt
- NarrationOpus.kt
- OriginalPdfPages
- DriveAppDataClient
- file
- LibraryV2
- ImportTextSections
- .select
- FilterInputStream
- Riset Tuturium
- GoogleAccountAccess.kt
- instrumentationregistry
- RequestDeleter
- PDFTextStripper
- Writer
- SupertonicSettings
- ResultDeleter
- ReadingPosition
- Libra TTS — runtime dan pengukuran
- Akselerasi Supertonic 3 di Tuturium
- build-libra-runtime.sh
- .startOffline
- DocumentImportTest
- isInLibraryFolder
- ListeningScreens.kt
- .supportedSelection
- PreparedSpeech
- UtteranceAudioLength
- VoiceQuality
- .fromSaved
- WordSelection
- PdfNarration.kt
- AutomaticSpeed
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- findReaderMatches
- ReaderPlaybackBar
- TranslatedAudioReserve
- TranslationPages
- LibraNative
- MlKitTranslation
- Audit data, stabilitas, dan transisi Tuturium
- NarrationPipeline
- GoogleUpdateRegressionTest
- offlineWordCues
- ReaderSheetsV2.kt
- matchPdfWords
- Test
- PlaybackNoCrashTest.kt
- pdfTranslatedWordIndex
- Context
- Callback
- .findsNearestWordOnSameLineButNotAcrossPage
- TranslationEngineTest.kt
- Playback
- isCompatibleCloudAccount
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 81 edges
2. `ReadingService` - 65 edges
3. `Section` - 58 edges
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
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt

## Import Cycles
- None detected.

## Communities (146 total, 66 thin omitted)

### Community 0 - "Updates"
Cohesion: 0.23
Nodes (3): Release, UpdateCheckException, Updates

### Community 4 - "Library"
Cohesion: 0.06
Nodes (10): Book, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta(), ReaderQueueSheet() (+2 more)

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
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.13
Nodes (16): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+8 more)

### Community 14 - "steps"
Cohesion: 0.06
Nodes (33): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, RELEASE_SHA, TAG, TUTURIUM_STORE_PASSWORD (+25 more)

### Community 15 - "ReaderContent"
Cohesion: 0.14
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 18 - "with"
Cohesion: 0.07
Nodes (26): TUTURIUM_LIBRA_ABIS, TUTURIUM_LIBRA_GPU, jobs, package, name, on, pull_request, push (+18 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.15
Nodes (5): nextDriveUploadOffset(), CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 21 - "DriveBackupJob.kt"
Cohesion: 0.12
Nodes (3): BackupNetworkUnavailable, BackupNotification, DriveBackupJob

### Community 22 - "ReadingDocument"
Cohesion: 0.17
Nodes (4): ReaderFlowTest, DocumentTextIndex, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "LibraStyleClassifier"
Cohesion: 0.15
Nodes (4): LibraStyleClassifier, Model, Prediction, LibraStyleClassifierTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.19
Nodes (3): PdfTextSession, PdfWordStripper, readPdfWords()

### Community 26 - "DocxPagePreview.kt"
Cohesion: 0.13
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "StorageV2"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 30 - "PdfNarrationPlan"
Cohesion: 0.28
Nodes (4): PdfContentSpan, PdfNarrationPlan, PdfNarrationStore, Key

### Community 31 - "ReadingService.kt"
Cohesion: 0.11
Nodes (4): availableVoices(), choice(), indonesianCandidates(), offlineVoices()

### Community 32 - "Pass"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 34 - "TuturiumCloud"
Cohesion: 0.23
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 36 - "ReadingTimePresentation.kt"
Cohesion: 0.22
Nodes (7): estimatedReadingSpeed(), hasPosition(), isReadComplete(), libraryReadingLabel(), narrationMillisPerWord(), readingPosition(), readingSpeed()

### Community 37 - ".play"
Cohesion: 0.11
Nodes (4): OfflineAudio, Clip, Listener, PlaybackMetrics

### Community 38 - "TuturiumMenus.kt"
Cohesion: 0.13
Nodes (8): BookRow(), LibraryScreen(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 40 - "release-notes.md"
Cohesion: 0.04
Nodes (45): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+37 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ReadingModel.kt"
Cohesion: 0.24
Nodes (11): chooseVoice(), firstPassByPdfPage(), googleIndonesianVoices(), indonesianVoiceLabel(), isIndonesian(), pdfPageForPass(), pdfPageForSection(), resolveIndonesianVoice() (+3 more)

### Community 49 - ".notification"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 51 - "Translation.kt"
Cohesion: 0.14
Nodes (13): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+5 more)

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 62 - "OfflineVoices.kt"
Cohesion: 0.35
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.18
Nodes (9): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), translationFilters() (+1 more)

### Community 64 - "DriveArchive"
Cohesion: 0.14
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 65 - "Java_id_tuturium_app_NativeTranslation_translate"
Cohesion: 0.26
Nodes (10): cancelled(), elapsed_ms(), fail(), Java_id_tuturium_app_NativeTranslation_cancel(), Java_id_tuturium_app_NativeTranslation_close(), Java_id_tuturium_app_NativeTranslation_epoch(), Java_id_tuturium_app_NativeTranslation_generatedTokens(), Java_id_tuturium_app_NativeTranslation_open() (+2 more)

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "SynthesizedAudio"
Cohesion: 0.26
Nodes (5): amplifyNarration(), NarrationAudioCache, AudioCue, SynthesizedAudio, NarrationAudioTest

### Community 68 - "Java_id_tuturium_app_LibraNative_synthesizeNative"
Cohesion: 0.26
Nodes (8): check_status(), get_runtime(), Java_id_tuturium_app_LibraNative_cancelNative(), Java_id_tuturium_app_LibraNative_createNative(), Java_id_tuturium_app_LibraNative_destroyNative(), Java_id_tuturium_app_LibraNative_synthesizeNative(), throw_io(), utf8()

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 71 - "LibraStyle"
Cohesion: 0.13
Nodes (15): LibraStyle, AUTO, CALM, CHEERFUL, DOCUMENTARY, DRAMATIC, EXCITED, FRIGHTENED (+7 more)

### Community 72 - "Runtime"
Cohesion: 0.12
Nodes (8): Runtime, backend, model, registry, run_mutex, session, session_mutex, threads

### Community 73 - "TranslationModel.kt"
Cohesion: 0.14
Nodes (6): modelDownloadPercent(), hex(), modelContentRangeMatches(), ModelDownloadError, strongModelEtag(), TranslationDownloadProtocolTest

### Community 74 - "LibraryScreenV2.kt"
Cohesion: 0.12
Nodes (7): BookProgressLabel(), bookRows(), FileArtwork(), PinnedBookTitle(), rememberBookCover(), SheetAction(), toggleSelected()

### Community 75 - "ReadingPace.kt"
Cohesion: 0.28
Nodes (5): newReaderPace(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace

### Community 78 - "Reader.kt"
Cohesion: 0.05
Nodes (4): AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.33
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 80 - "NarrationOpus.kt"
Cohesion: 0.15
Nodes (5): encodeNarrationOpus(), NarrationResampler, libraContextForPass(), libraThreadCount(), synthesisThreadCount()

### Community 81 - "OriginalPdfPages"
Cohesion: 0.21
Nodes (5): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor

### Community 83 - "DriveAppDataClient"
Cohesion: 0.13
Nodes (11): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset, Index (+3 more)

### Community 85 - "LibraryV2"
Cohesion: 0.37
Nodes (4): FolderStore, FolderEditorV2(), LibraryV2(), ModernLibrary()

### Community 86 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 87 - ".select"
Cohesion: 0.27
Nodes (4): AdaptiveVoice, synthesisCost(), updatedCost(), VoiceQualityTest

### Community 89 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 95 - "SupertonicSettings"
Cohesion: 0.27
Nodes (4): LibraStylePreferences, SupertonicSettings(), VoicePerformance, VoiceSettingRow()

### Community 97 - "ReadingPosition"
Cohesion: 0.20
Nodes (5): documentWordEnds(), readingTimeline(), ReadingTimeline, LargeBookTest, ReadingTimelineTest

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 101 - ".startOffline"
Cohesion: 0.36
Nodes (3): OfflineVoice, OfflineSession, ReadingSettings

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 104 - "ListeningScreens.kt"
Cohesion: 0.29
Nodes (12): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel(), voiceLabel() (+4 more)

### Community 107 - "PreparedSpeech"
Cohesion: 0.24
Nodes (3): OfflineVoiceRuntimeTest, OfflinePass, PreparedSpeech

### Community 109 - "VoiceQuality"
Cohesion: 0.25
Nodes (7): VoiceQuality, AUTO, HIGH, LOW, MEDIUM, ULTRA, VERY_HIGH

### Community 111 - "WordSelection"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationProgressPercent(), TranslationSource

### Community 112 - "PdfNarration.kt"
Cohesion: 0.15
Nodes (10): MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings (+2 more)

### Community 116 - "ReaderPlaybackBar"
Cohesion: 0.21
Nodes (7): SpeedControlSheet(), formatPlaybackSpeed(), formatPlaybackTime(), playbackTimeCaption(), ReaderPlaybackBar(), ReadingPosition, timelineOptions()

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 120 - "MlKitTranslation"
Cohesion: 0.27
Nodes (3): awaitResult(), MlKitTranslation, TranslationUnavailable

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 122 - "NarrationPipeline"
Cohesion: 0.20
Nodes (7): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, excluding(), NarrationPipeline

### Community 126 - "ReaderSheetsV2.kt"
Cohesion: 0.40
Nodes (6): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderTimerSheet(), ReaderVoiceSheet()

### Community 127 - "matchPdfWords"
Cohesion: 0.29
Nodes (4): closePdfToken(), matchPdfWords(), pdfKey(), ReaderUpdateTest

### Community 128 - "Test"
Cohesion: 0.31
Nodes (4): isNewer(), splitSpeech(), versionParts(), ReadingModelTest

### Community 130 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **55 isolated node(s):** `AUTO`, `HIGH`, `LOW`, `MEDIUM`, `ULTRA` (+50 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 600 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **66 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Alur kode` connect `NarrationPipeline` to `Updates`, `Library`, `.play`, `Context`, `DocumentImporter`, `LibraNative`, `ReadingService`, `PdfNarrationPlan`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 51 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 51 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AUTO`, `HIGH`, `LOW` to the rest of the system?**
  _55 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06827880512091039 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `Test`, `LibraryV2FlowTest`, `Library`, `DocumentImporter`, `ReaderContent`, `.progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress`, `DocxPagePreview.kt`, `PdfNarrationPlan`, `Pass`, `ReadingTimePresentation.kt`, `ReadingModel.kt`, `.write`, `ReadingService`, `SupertonicBuffer`, `TranslationModel.kt`, `ListeningOptions`, `DriveArchive`, `IndonesianNormalizationTest`, `Test`, `NarrationOpus.kt`, `LibraryV2`, `instrumentationregistry`, `ReadingPosition`, `.startOffline`, `PdfNarration.kt`, `ReaderPlaybackBar`, `TranslationPages`, `NarrationPipeline`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.058115025594700394 - nodes in this community are weakly interconnected._