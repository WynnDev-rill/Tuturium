# Graph Report - tuturium  (2027-01-01)

## Corpus Check
- 164 files · ~124,781 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2391 nodes · 5763 edges · 122 communities (68 shown, 54 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 610 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `40a35fa6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- LibraryV2FlowTest
- ReaderFlowTest.kt
- BookCovers.kt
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
- file
- with
- benchmark-adaptive-supertonic.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- LibraStyleClassifier
- Tuturium.kt
- .open
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- PlaybackNoCrashTest.kt
- Reader.kt
- vulkan_compat.cpp
- BackupPolicy
- TuturiumCloud
- translation.cpp
- BookActions
- .play
- Tuturium
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- MediaReadingCaption
- ReaderVoiceParityTest.kt
- Translation.kt
- Theme.kt
- TranslationDownloadService.kt
- .write
- SynthesizedAudio
- ReaderPlaybackBar
- ReadingService
- SupertonicBuffer
- TranslationModel
- NativeTranslation
- PreparedSpeech
- .install
- ListeningOptions
- TranslationEngineTest.kt
- Java_id_tuturium_app_NativeTranslation_translate
- OfflineTranslationRouteTest
- LibraStyle
- Java_id_tuturium_app_LibraNative_synthesizeNative
- Riset Tuturium
- MainActivity
- DocumentImportTest.kt
- Runtime
- TranslationModel.kt
- bookRows
- LibraryControlsTest
- Test
- Tuturium.kt
- SettingsScreen.kt
- .get
- OriginalPdfPages
- DriveAppDataClient
- LibraryV2
- LibraNative
- TuturiumAccountScreen.kt
- GoogleAccountAccess.kt
- ResultDeleter
- Libra TTS — runtime dan pengukuran
- Akselerasi Supertonic 3 di Tuturium
- build-libra-runtime.sh
- PdfMarginSheet.kt
- PdfNarration.kt
- isInLibraryFolder
- DriveArchiveTest
- PdfSourceStorageTest.kt
- LibraryPresentation.kt
- modelDownloadPercent
- Supertonic adaptif · Tuturium 1.3.17
- .sync
- PlaybackTest.kt
- LibraPcm.kt
- ImportTextSections
- ReaderSheetsV2.kt
- TranslatedAudioReserve
- MlKitTranslation
- Rujukan audit transisi dan kelancaran Tuturium
- FilterInputStream
- formatPlaybackTime
- PdfWordStripper
- PDFTextStripper
- Writer
- pdfTranslatedWordIndex
- Sink
- README.md
- Audit data, stabilitas, dan transisi Tuturium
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
10. `PreparedSpeech` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `OfflineAudio`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/OfflineAudio.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (122 total, 54 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "Session"
Cohesion: 0.13
Nodes (11): append_tokens(), decode(), Session, cached_prefix, context, decode_ms, hexagon, model (+3 more)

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
Cohesion: 0.13
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation() (+10 more)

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
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.20
Nodes (4): BackupNetworkUnavailable, CloudAccessException, DriveHttpException, DriveConsentRequired

### Community 22 - "ReadingDocument"
Cohesion: 0.17
Nodes (5): ReaderFlowTest, Bookmark, DocumentTextIndex, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "LibraStyleClassifier"
Cohesion: 0.15
Nodes (4): LibraStyleClassifier, Model, Prediction, LibraStyleClassifierTest

### Community 25 - "Tuturium.kt"
Cohesion: 0.14
Nodes (3): BookRow(), LibraryScreen(), PasteDialog()

### Community 26 - ".open"
Cohesion: 0.13
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 31 - "Reader.kt"
Cohesion: 0.07
Nodes (4): toggleSelected(), buildReaderLayout(), ReaderLayout, ReaderRow

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 35 - "translation.cpp"
Cohesion: 0.11
Nodes (3): accelerator(), Clock, RequestDeleter

### Community 38 - "Tuturium"
Cohesion: 0.16
Nodes (4): MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 40 - "release-notes.md"
Cohesion: 0.04
Nodes (46): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+38 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.14
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "MediaReadingCaption"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 51 - "Translation.kt"
Cohesion: 0.13
Nodes (14): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+6 more)

### Community 55 - "SynthesizedAudio"
Cohesion: 0.11
Nodes (10): libraHeader(), LibraPcm, Range, libraRanges(), amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue (+2 more)

### Community 56 - "ReaderPlaybackBar"
Cohesion: 0.07
Nodes (19): documentWordEnds(), newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample (+11 more)

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (14): UtteranceProgressListener, narrationBoostMb(), ReaderTimerSheet(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback (+6 more)

### Community 58 - "SupertonicBuffer"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 61 - "PreparedSpeech"
Cohesion: 0.14
Nodes (6): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PlaybackMetrics, PreparedSpeech

### Community 62 - ".install"
Cohesion: 0.29
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.06
Nodes (26): offlineWordCues(), closePdfToken(), matchPdfWords(), pdfKey(), Pass, selectSpokenWord(), WordSelection, forPass() (+18 more)

### Community 65 - "Java_id_tuturium_app_NativeTranslation_translate"
Cohesion: 0.21
Nodes (11): bytes(), cancelled(), elapsed_ms(), fail(), Java_id_tuturium_app_NativeTranslation_cancel(), Java_id_tuturium_app_NativeTranslation_close(), Java_id_tuturium_app_NativeTranslation_epoch(), Java_id_tuturium_app_NativeTranslation_generatedTokens() (+3 more)

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "LibraStyle"
Cohesion: 0.06
Nodes (31): AdaptiveVoice, LibraStyle, AUTO, CALM, CHEERFUL, DOCUMENTARY, DRAMATIC, EXCITED (+23 more)

### Community 68 - "Java_id_tuturium_app_LibraNative_synthesizeNative"
Cohesion: 0.24
Nodes (9): check_status(), float_pcm(), get_runtime(), Java_id_tuturium_app_LibraNative_cancelNative(), Java_id_tuturium_app_LibraNative_createNative(), Java_id_tuturium_app_LibraNative_destroyNative(), Java_id_tuturium_app_LibraNative_synthesizeNative(), throw_io() (+1 more)

### Community 69 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 72 - "Runtime"
Cohesion: 0.10
Nodes (10): Runtime, backend, model, registry, run_mutex, session, session_mutex, stopped (+2 more)

### Community 74 - "bookRows"
Cohesion: 0.19
Nodes (11): Book, matchesLibraryFilter(), BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), LibraryV2(), PinnedBookTitle() (+3 more)

### Community 75 - "LibraryControlsTest"
Cohesion: 0.13
Nodes (7): LibraryControlsTest, nextDriveUploadOffset(), remainingDriveBytes(), requireDriveSpace(), libraContextForPass(), synthesisThreadCount(), DriveCapacityTest

### Community 78 - "Tuturium.kt"
Cohesion: 0.18
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.38
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 80 - ".get"
Cohesion: 0.12
Nodes (5): DriveArchive, RestoreBook, SpaceRequired, LocalZipTransfer, Cancelled

### Community 81 - "OriginalPdfPages"
Cohesion: 0.19
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor, PdfTextSession

### Community 83 - "DriveAppDataClient"
Cohesion: 0.18
Nodes (5): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport

### Community 87 - "TuturiumAccountScreen.kt"
Cohesion: 0.09
Nodes (8): estimatedReadingSpeed(), hasPosition(), isReadComplete(), readingSpeed(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.14
Nodes (5): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 98 - "Libra TTS — runtime dan pengukuran"
Cohesion: 0.50
Nodes (3): 1.3.64, Libra TTS — runtime dan pengukuran, Sasaran kecepatan

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 100 - "build-libra-runtime.sh"
Cohesion: 0.67
Nodes (3): build_runtime(), PATH, build-libra-runtime.sh script

### Community 102 - "PdfNarration.kt"
Cohesion: 0.05
Nodes (30): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, DocumentImportTest, excluding(), NarrationPipeline (+22 more)

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 108 - "modelDownloadPercent"
Cohesion: 0.32
Nodes (4): modelDownloadPercent(), modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 109 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 110 - ".sync"
Cohesion: 0.23
Nodes (7): IncrementalDriveBackupTest, IncrementalDriveArchive, Asset, Index, LocalAsset, Packed, Result

### Community 114 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 115 - "ReaderSheetsV2.kt"
Cohesion: 0.25
Nodes (5): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderVoiceSheet()

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.18
Nodes (8): Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium, Audit Google dan pembaruan Tuturium 1.3.6, Identitas dan Google Cloud, Temuan, Uji langsung

### Community 123 - "formatPlaybackTime"
Cohesion: 0.38
Nodes (3): readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 130 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 131 - "Sink"
Cohesion: 0.25
Nodes (5): Sink, accept, env, frames, receiver

### Community 136 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.40
Nodes (5): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **62 isolated node(s):** `PATH`, `accept`, `env`, `frames`, `receiver` (+57 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 625 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `Library`, `DocumentImporter`, `ReaderContent`, `.open`, `Reader.kt`, `ListeningScreens.kt`, `.write`, `ReaderPlaybackBar`, `ReadingService`, `SupertonicBuffer`, `ListeningOptions`, `bookRows`, `LibraryControlsTest`, `Test`, `Tuturium.kt`, `.get`, `DriveAppDataClient`, `LibraryV2`, `PdfNarration.kt`, `DriveArchiveTest`, `PdfSourceStorageTest.kt`, `.sync`, `PlaybackTest.kt`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 52 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 52 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PATH`, `accept`, `env` to the rest of the system?**
  _62 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Updates.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11229946524064172 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `PdfNarration.kt` to `Updates.kt`, `Library`, `DocumentImporter`, `LibraNative`, `ReadingService`, `PreparedSpeech`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06477732793522267 - nodes in this community are weakly interconnected._