# Graph Report - tuturium-libra  (2026-12-23)

## Corpus Check
- 158 files · ~119,154 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2262 nodes · 5493 edges · 109 communities (62 shown, 47 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 575 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a789ac66`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- ReadingDocument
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
- LibraryScreenV2.kt
- ReaderContent
- file
- with
- benchmark-adaptive-supertonic.py
- TuturiumCloud.kt
- DriveBackupJob.kt
- PlaybackTest.kt
- Benchmark Supertonic 3 · Tuturium 1.3.12
- LibraStyleClassifier
- PdfWordSelection.kt
- DocxPagePreview.kt
- Pemrosesan teks untuk narasi Tuturium
- StorageScreenV2.kt
- PdfMarginSettings
- assertequals
- WordSelection
- BackupPolicy
- TuturiumCloud
- translation.cpp
- ReadingTimePresentation.kt
- OfflineAudio.kt
- ReaderSheetsV2.kt
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- ReaderTranslation.kt
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- PreparedSpeech
- ReaderVoiceParityTest.kt
- Translation.kt
- Theme.kt
- TranslationDownloadService.kt
- .write
- PdfContentKind
- UtteranceProgressListener
- ReadingService
- SupertonicBuffer
- TranslationModel
- NativeTranslation
- DocumentImportTest.kt
- OfflineVoices.kt
- ListeningOptions
- MlKitTranslation
- Java_id_tuturium_app_NativeTranslation_translate
- OfflineTranslationRouteTest
- SynthesizedAudio
- Java_id_tuturium_app_LibraNative_synthesizeNative
- README.md
- MainActivity
- .play
- Runtime
- Test
- PdfMarginSheet.kt
- TranslationModel.kt
- IndonesianNormalizationTest
- Test
- Reader.kt
- SettingsScreen.kt
- NarrationOpus.kt
- PdfPageSession
- DriveAppDataClient
- Offset
- ImportTextSections
- Alur kode
- FilterInputStream
- Riset Tuturium
- GoogleAccountAccess.kt
- instrumentationregistry
- RequestDeleter
- PDFTextStripper
- Writer
- LibraStyle
- ResultDeleter
- ReadingPosition
- Libra TTS — runtime dan pengukuran
- Akselerasi Supertonic 3 di Tuturium
- build-libra-runtime.sh
- DocumentImportTest
- isInLibraryFolder
- OriginalPdfPages
- PdfNarration.kt
- TranslatedAudioReserve
- Rujukan audit transisi dan kelancaran Tuturium
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 80 edges
2. `ReadingService` - 65 edges
3. `Section` - 57 edges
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

## Communities (109 total, 47 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 1 - "ReadingDocument"
Cohesion: 0.07
Nodes (10): DriveArchiveTest, LibraryControlsTest, LibraryV2FlowTest, ReaderFlowTest, DriveArchive, FolderStore, LibraryV2(), DocumentTextIndex (+2 more)

### Community 4 - "Library"
Cohesion: 0.06
Nodes (12): RestoreBook, Book, Bookmark, Library, BookActions, countDocumentWords(), matchesLibraryFilter(), sortBooks() (+4 more)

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

### Community 14 - "LibraryScreenV2.kt"
Cohesion: 0.10
Nodes (10): BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), rememberBookCover(), SheetAction(), toggleSelected() (+2 more)

### Community 15 - "ReaderContent"
Cohesion: 0.11
Nodes (15): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), findReaderMatches(), NarrationPauseControl(), ReaderAppearanceSheet() (+7 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (7): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), DriveConsentRequired, GoogleAccessRegressionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "LibraStyleClassifier"
Cohesion: 0.15
Nodes (4): LibraStyleClassifier, Model, Prediction, LibraStyleClassifierTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.16
Nodes (5): closePdfToken(), pdfKey(), PdfTextSession, PdfWordStripper, readPdfWords()

### Community 26 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (4): docxPageForPosition(), DocxPageIndex, DocxPagePreviews, DocxPreviewPositionTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "StorageScreenV2.kt"
Cohesion: 0.15
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 30 - "PdfMarginSettings"
Cohesion: 0.19
Nodes (6): PdfContentSpan, PdfMarginSettings, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "WordSelection"
Cohesion: 0.07
Nodes (17): offlineWordCues(), matchPdfWords(), Pass, selectSpokenWord(), WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock (+9 more)

### Community 33 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 36 - "ReadingTimePresentation.kt"
Cohesion: 0.16
Nodes (8): formatPlaybackSpeed(), ReaderPlaybackBar(), estimatedReadingSpeed(), hasPosition(), libraryReadingLabel(), narrationMillisPerWord(), readingPosition(), readingSpeed()

### Community 38 - "ReaderSheetsV2.kt"
Cohesion: 0.12
Nodes (10): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), MenuFrameRate() (+2 more)

### Community 40 - "release-notes.md"
Cohesion: 0.04
Nodes (44): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+36 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "PreparedSpeech"
Cohesion: 0.14
Nodes (6): MediaReadingCaption, Cue, excluding(), forPass(), PreparedSpeech, MediaReadingCaptionTest

### Community 51 - "Translation.kt"
Cohesion: 0.11
Nodes (14): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+6 more)

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (11): narrationBoostMb(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService, OfflineSession, Callback (+3 more)

### Community 59 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 62 - "OfflineVoices.kt"
Cohesion: 0.29
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "ListeningOptions"
Cohesion: 0.21
Nodes (7): ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 65 - "Java_id_tuturium_app_NativeTranslation_translate"
Cohesion: 0.26
Nodes (10): cancelled(), elapsed_ms(), fail(), Java_id_tuturium_app_NativeTranslation_cancel(), Java_id_tuturium_app_NativeTranslation_close(), Java_id_tuturium_app_NativeTranslation_epoch(), Java_id_tuturium_app_NativeTranslation_generatedTokens(), Java_id_tuturium_app_NativeTranslation_open() (+2 more)

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "SynthesizedAudio"
Cohesion: 0.13
Nodes (7): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, synthesisRanges(), SynthesizedAudio, NarrationAudioTest

### Community 68 - "Java_id_tuturium_app_LibraNative_synthesizeNative"
Cohesion: 0.26
Nodes (8): check_status(), get_runtime(), Java_id_tuturium_app_LibraNative_cancelNative(), Java_id_tuturium_app_LibraNative_createNative(), Java_id_tuturium_app_LibraNative_destroyNative(), Java_id_tuturium_app_LibraNative_synthesizeNative(), throw_io(), utf8()

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 71 - ".play"
Cohesion: 0.18
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 72 - "Runtime"
Cohesion: 0.12
Nodes (8): Runtime, backend, model, registry, run_mutex, session, session_mutex, threads

### Community 73 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 78 - "Reader.kt"
Cohesion: 0.05
Nodes (9): buildReaderLayout(), ReaderLayout, ReaderRow, synthesisCost(), updatedCost(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar() (+1 more)

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.29
Nodes (6): rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider()

### Community 80 - "NarrationOpus.kt"
Cohesion: 0.15
Nodes (5): encodeNarrationOpus(), NarrationResampler, libraContextForPass(), libraThreadCount(), synthesisThreadCount()

### Community 83 - "DriveAppDataClient"
Cohesion: 0.08
Nodes (12): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset, Index (+4 more)

### Community 86 - "ImportTextSections"
Cohesion: 0.33
Nodes (3): copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 87 - "Alur kode"
Cohesion: 0.33
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 89 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 95 - "LibraStyle"
Cohesion: 0.06
Nodes (29): AdaptiveVoice, LibraStyle, AUTO, CALM, CHEERFUL, DOCUMENTARY, DRAMATIC, EXCITED (+21 more)

### Community 97 - "ReadingPosition"
Cohesion: 0.08
Nodes (15): documentWordEnds(), newReaderPace(), readingTimeline(), playbackTimeCaption(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace (+7 more)

### Community 99 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 103 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 108 - "OriginalPdfPages"
Cohesion: 0.24
Nodes (6): DocxPagePreview, OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfZoomAnchor, translationPaging()

### Community 112 - "PdfNarration.kt"
Cohesion: 0.19
Nodes (8): NarrationPipeline, buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfWordHit, PdfNarrationTest

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **55 isolated node(s):** `CPU`, `GPU`, `NPU`, `DAILY`, `MANUAL` (+50 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 572 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **47 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `WordSelection`, `ReadingDocument`, `ReadingPosition`, `Library`, `.play`, `ListeningScreens.kt`, `LibraryScreenV2.kt`, `PdfNarration.kt`, `PreparedSpeech`, `PlaybackTest.kt`, `Alur kode`, `ListeningOptions`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CPU`, `GPU`, `NPU` to the rest of the system?**
  _55 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Updates.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11229946524064172 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `Updates.kt`, `Library`, `.play`, `DocumentImporter`, `PdfNarration.kt`, `DriveAppDataClient`, `ReadingService`, `PdfMarginSettings`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `ReadingDocument` be split into smaller, more focused modules?**
  _Cohesion score 0.06862026862026863 - nodes in this community are weakly interconnected._