# Graph Report - Tuturium  (2027-01-01)

## Corpus Check
- 165 files · ~125,435 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2427 nodes · 5831 edges · 121 communities (75 shown, 46 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 611 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `036cb638`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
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
- ReaderActions.kt
- file
- with
- benchmark-supertonic-estimator.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- LibraStyleClassifier
- ReadingService.kt
- DocxPagePreview.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ListeningOptions
- PlaybackNoCrashTest.kt
- Reader.kt
- vulkan_compat.cpp
- BackupPolicy
- TuturiumCloud
- translation.cpp
- PreparedSpeech
- OfflineAudio.kt
- Tuturium
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- .notification
- ReaderVoiceParityTest.kt
- Translation.kt
- benchmark-adaptive-supertonic.py
- TranslationModel.kt
- .write
- LibraPcm
- ReadingPosition
- ReadingService
- SupertonicBuffer
- Alur kode
- GoogleUpdateRegressionTest
- .play
- dispatchers
- WordSelection
- TranslationEngineTest.kt
- Java_id_tuturium_app_NativeTranslation_translate
- OfflineTranslationRouteTest
- LibraStyle
- Java_id_tuturium_app_LibraNative_synthesizeNative
- README.md
- MainActivity
- DocumentImportTest.kt
- Runtime
- LibraryScreenV2.kt
- SynthesizedAudio
- IndonesianNormalizationTest
- Test
- LibraryControlsTest
- SettingsScreen.kt
- DriveArchive
- OriginalPdfPages
- .voice
- DriveAppDataClient
- LongPdfImportTest.kt
- LibraryV2
- LibraWorker.kt
- TuturiumAccountScreen.kt
- Callback
- GoogleAccountAccess.kt
- UtteranceProgressListener
- AutomaticSpeed
- LanguagePackStatus
- ResultDeleter
- Libra TTS — runtime dan pengukuran
- Akselerasi Supertonic 3 di Tuturium
- build-libra-runtime.sh
- PdfNarration.kt
- PdfNarrationPlan
- isInLibraryFolder
- DriveArchiveTest
- PdfSourceStorageTest.kt
- Supertonic adaptif · Tuturium 1.3.17
- IncrementalDriveBackupTest.kt
- PlaybackTest.kt
- LibraPcm.kt
- ImportTextSections
- ReaderContent
- TranslatedAudioReserve
- MlKitTranslation
- Audit data, stabilitas, dan transisi Tuturium
- FilterInputStream
- PdfWordSelection.kt
- PDFTextStripper
- Writer
- assertnull
- Sink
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
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `LibraNative`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/LibraNative.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `NarrationPipeline`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt

## Import Cycles
- None detected.

## Communities (121 total, 46 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.15
Nodes (3): Release, UpdateCheckException, Updates

### Community 4 - "Library"
Cohesion: 0.05
Nodes (13): Book, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta(), formatPlaybackTime() (+5 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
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
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "steps"
Cohesion: 0.06
Nodes (33): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, RELEASE_SHA, TAG, TUTURIUM_STORE_PASSWORD (+25 more)

### Community 15 - "ReaderActions.kt"
Cohesion: 0.16
Nodes (8): AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderSearchBar(), readerTypeface()

### Community 17 - "file"
Cohesion: 0.12
Nodes (5): amplifyNarration(), narrationGain(), encodeNarrationOpus(), NarrationResampler, NarrationAudioTest

### Community 18 - "with"
Cohesion: 0.07
Nodes (26): TUTURIUM_LIBRA_ABIS, TUTURIUM_LIBRA_GPU, jobs, package, name, on, pull_request, push (+18 more)

### Community 19 - "benchmark-supertonic-estimator.py"
Cohesion: 0.21
Nodes (3): latency(), main(), main()

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 22 - "ReadingDocument"
Cohesion: 0.12
Nodes (5): LibraryV2FlowTest, ReaderFlowTest, DocumentTextIndex, ReadingDocument, Section

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "LibraStyleClassifier"
Cohesion: 0.15
Nodes (4): LibraStyleClassifier, Model, Prediction, LibraStyleClassifierTest

### Community 25 - "ReadingService.kt"
Cohesion: 0.11
Nodes (4): availableVoices(), choice(), indonesianCandidates(), offlineVoices()

### Community 26 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ListeningOptions"
Cohesion: 0.22
Nodes (6): ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 31 - "Reader.kt"
Cohesion: 0.06
Nodes (5): formatPlaybackSpeed(), ReaderPlaybackBar(), seekBySeconds(), readerPageColors(), TuturiumTheme()

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 34 - "TuturiumCloud"
Cohesion: 0.25
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 35 - "translation.cpp"
Cohesion: 0.11
Nodes (3): accelerator(), Clock, RequestDeleter

### Community 36 - "PreparedSpeech"
Cohesion: 0.18
Nodes (5): excluding(), OfflineSession, ReadingSettings, forPass(), PreparedSpeech

### Community 38 - "Tuturium"
Cohesion: 0.13
Nodes (7): BookRow(), LibraryScreen(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 40 - "release-notes.md"
Cohesion: 0.04
Nodes (46): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+38 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - ".notification"
Cohesion: 0.18
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 51 - "Translation.kt"
Cohesion: 0.16
Nodes (10): BlockPriority, downloadLanguagePacks(), generatedTokens(), Progress, read(), TranslationRequest, TranslationUnavailable, Work (+2 more)

### Community 52 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.20
Nodes (7): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors()

### Community 53 - "TranslationModel.kt"
Cohesion: 0.05
Nodes (12): modelDownloadPercent(), TranslationDownloadService, hex(), modelContentRangeMatches(), ModelDownloadError, NativeTranslation, strongModelEtag(), TranslationDownload (+4 more)

### Community 55 - "LibraPcm"
Cohesion: 0.24
Nodes (3): libraHeader(), LibraPcm, Range

### Community 56 - "ReadingPosition"
Cohesion: 0.08
Nodes (18): documentWordEnds(), newReaderPace(), readingTimeline(), playbackTimeCaption(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace (+10 more)

### Community 57 - "ReadingService"
Cohesion: 0.18
Nodes (3): narrationBoostMb(), Playback, ReadingService

### Community 58 - "SupertonicBuffer"
Cohesion: 0.18
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "Alur kode"
Cohesion: 0.29
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 61 - ".play"
Cohesion: 0.24
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 62 - "dispatchers"
Cohesion: 0.24
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "WordSelection"
Cohesion: 0.06
Nodes (23): offlineWordCues(), closePdfToken(), matchPdfWords(), pdfKey(), buildReaderLayout(), ReaderLayout, ReaderRow, Pass (+15 more)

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

### Community 69 - "README.md"
Cohesion: 0.12
Nodes (10): Alur narasi Tuturium 1.3.19, Benchmark, Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium (+2 more)

### Community 72 - "Runtime"
Cohesion: 0.10
Nodes (10): Runtime, backend, model, registry, run_mutex, session, session_mutex, stopped (+2 more)

### Community 74 - "LibraryScreenV2.kt"
Cohesion: 0.06
Nodes (10): BookProgressLabel(), bookRows(), FileArtwork(), PinnedBookTitle(), rememberBookCover(), SheetAction(), toggleSelected(), humanSize() (+2 more)

### Community 75 - "SynthesizedAudio"
Cohesion: 0.31
Nodes (6): NarrationAudioCache, AudioCue, libraContextForPass(), synthesisRanges(), synthesisThreadCount(), SynthesizedAudio

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.33
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 80 - "DriveArchive"
Cohesion: 0.10
Nodes (6): DriveArchive, RestoreBook, SpaceRequired, Bookmark, LocalZipTransfer, Cancelled

### Community 81 - "OriginalPdfPages"
Cohesion: 0.16
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfZoomAnchor, PdfTextSession

### Community 83 - "DriveAppDataClient"
Cohesion: 0.09
Nodes (14): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, remainingDriveBytes(), requireDriveSpace(), IncrementalDriveArchive (+6 more)

### Community 85 - "LibraryV2"
Cohesion: 0.35
Nodes (3): FolderStore, FolderEditorV2(), LibraryV2()

### Community 86 - "LibraWorker.kt"
Cohesion: 0.06
Nodes (5): LibraNative, Sink, LibraConnection, LibraPipe, LibraWorker

### Community 87 - "TuturiumAccountScreen.kt"
Cohesion: 0.09
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 93 - "LanguagePackStatus"
Cohesion: 0.50
Nodes (4): LanguagePackStatus, DOWNLOADING, FAILED, READY

### Community 98 - "Libra TTS — runtime dan pengukuran"
Cohesion: 0.50
Nodes (3): 1.3.64, Libra TTS — runtime dan pengukuran, Sasaran kecepatan

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 100 - "build-libra-runtime.sh"
Cohesion: 0.67
Nodes (3): build_runtime(), PATH, build-libra-runtime.sh script

### Community 101 - "PdfNarration.kt"
Cohesion: 0.15
Nodes (11): NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins (+3 more)

### Community 102 - "PdfNarrationPlan"
Cohesion: 0.15
Nodes (11): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE, PdfContentSpan (+3 more)

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 109 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 113 - "LibraPcm.kt"
Cohesion: 0.18
Nodes (3): libraRanges(), libraThreadCount(), LibraPcmTest

### Community 114 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 115 - "ReaderContent"
Cohesion: 0.24
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), RenameBookSheet(), ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet() (+4 more)

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 130 - "assertnull"
Cohesion: 0.27
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 131 - "Sink"
Cohesion: 0.25
Nodes (5): Sink, accept, env, frames, receiver

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **62 isolated node(s):** `model`, `context`, `cached_prefix`, `ticket`, `prefill_ms` (+57 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 629 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Alur kode` connect `Alur kode` to `Updates.kt`, `Library`, `PdfNarration.kt`, `PdfNarrationPlan`, `DocumentImporter`, `LibraWorker.kt`, `ReadingService`, `.play`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 52 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 52 INFERRED edges - model-reasoned connections that need verification._
- **What connects `model`, `context`, `cached_prefix` to the rest of the system?**
  _62 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Updates.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.14666666666666667 - nodes in this community are weakly interconnected._
- **Why does `Tuturium` connect `Alur kode` to `README.md`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `ReaderFlowTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06906906906906907 - nodes in this community are weakly interconnected._