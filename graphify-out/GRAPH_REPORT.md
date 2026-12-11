# Graph Report - tuturium-backup53  (2026-12-11)

## Corpus Check
- 147 files · ~111,314 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2092 nodes · 5153 edges · 115 communities (67 shown, 48 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 574 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1ed2dfe5`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .remove
- .read
- ReadingDocument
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
- ReaderSheetsV2.kt
- Reader.kt
- NarrationPipeline
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- MediaReadingCaption
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- BookActions
- PdfWordSelection.kt
- TranslationPages
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReaderPlaybackBar
- PdfNarration.kt
- assertequals
- Pass
- DocxPagePreview.kt
- TuturiumCloud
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
- DriveArchive
- Translation.kt
- ListeningOptions
- DriveBackupJob.kt
- .write
- withcontext
- ReadingService.kt
- ReadingService
- SupertonicBuffer
- TranslationModel
- LibraryScreenV2.kt
- PreparedSpeech
- dispatchers
- LibraryV2
- MlKitTranslation
- BackupPolicy
- OfflineTranslationRouteTest
- NarrationOpus.kt
- PdfPageImage
- README.md
- MainActivity
- Theme.kt
- Tuturium
- PdfMarginSheet.kt
- OfflineAudio.kt
- Updates.kt
- SynthesizedAudio
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- NativeTranslation
- LongPdfImportTest.kt
- .mapsRepeatedPdfWordsInReadingOrder
- DriveAppDataClient
- UtteranceProgressListener
- PdfWordHit
- SpeechControls.kt
- LibraryControlsTest
- .voice
- StorageV2
- GoogleAccountAccess.kt
- DocumentImportTest
- .manualSourceAndNativeAbiLoadWithoutModelDownload
- Writer
- ReaderLayout
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- nearestPdfWord
- PdfMarginSettings
- Test
- TranslationModel.kt
- TranslatedAudioReserve
- Audit data, stabilitas, dan transisi Tuturium
- formatPlaybackTime
- ReadingTimelineTest.kt
- isCompatibleCloudAccount
- SynthesizedAudio
- TuturiumCloud.kt
- TranslationEngine
- file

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

## Communities (115 total, 48 thin omitted)

### Community 0 - ".remove"
Cohesion: 0.41
Nodes (3): FolderStore, LibraryV2(), ModernLibrary()

### Community 2 - "ReadingDocument"
Cohesion: 0.14
Nodes (4): ReaderFlowTest, Bookmark, ReadingDocument, Section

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
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.14
Nodes (21): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+13 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderSheetsV2.kt"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 16 - "Reader.kt"
Cohesion: 0.08
Nodes (13): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+5 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "MediaReadingCaption"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "BookActions"
Cohesion: 0.30
Nodes (3): BookActions, documentWordEnds(), isInLibraryFolder()

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.17
Nodes (7): closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords()

### Community 26 - "TranslationPages"
Cohesion: 0.27
Nodes (3): TranslationPages, translationPaging(), TranslationPagesTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 28 - "OriginalPdfPages.kt"
Cohesion: 0.06
Nodes (8): clampPdfOffset(), OriginalPdfPages(), NestedScrollConnection, PdfPageIndicator(), pdfPanForZoom(), pdfWordOutsideViewport(), PdfZoomAnchor, ReaderFolderRegressionTest

### Community 29 - "ReaderPlaybackBar"
Cohesion: 0.09
Nodes (19): SpeedControlSheet(), newReaderPace(), formatPlaybackSpeed(), formatPlaybackTime(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+11 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.09
Nodes (20): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, cells(), layoutLines(), PdfContentKind (+12 more)

### Community 31 - "assertequals"
Cohesion: 0.17
Nodes (4): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest, TranslationEngineTest

### Community 32 - "Pass"
Cohesion: 0.44
Nodes (3): Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 33 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 36 - "PreparedSpeech"
Cohesion: 0.27
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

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
Nodes (29): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel(), voiceLabel() (+21 more)

### Community 49 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "DriveArchive"
Cohesion: 0.30
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 51 - "Translation.kt"
Cohesion: 0.13
Nodes (12): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+4 more)

### Community 52 - "ListeningOptions"
Cohesion: 0.20
Nodes (5): readingTimeline(), ListeningOptions, prepareSpeech(), safePreparedSpeech(), SpeechControlTest

### Community 55 - "withcontext"
Cohesion: 0.10
Nodes (3): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest

### Community 57 - "ReadingService"
Cohesion: 0.14
Nodes (3): narrationBoostMb(), Playback, ReadingService

### Community 58 - "SupertonicBuffer"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel"
Cohesion: 0.22
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "LibraryScreenV2.kt"
Cohesion: 0.06
Nodes (3): rememberBookCover(), SheetAction(), toggleSelected()

### Community 61 - "PreparedSpeech"
Cohesion: 0.24
Nodes (4): OfflineVoice, OfflineSession, ReadingSettings, PreparedSpeech

### Community 62 - "dispatchers"
Cohesion: 0.26
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "LibraryV2"
Cohesion: 0.16
Nodes (11): Book, sortBooks(), BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), estimatedReadingSpeed() (+3 more)

### Community 65 - "BackupPolicy"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 66 - "OfflineTranslationRouteTest"
Cohesion: 0.20
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.17
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 72 - "Tuturium"
Cohesion: 0.17
Nodes (3): MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 75 - "Updates.kt"
Cohesion: 0.11
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 77 - "SynthesizedAudio"
Cohesion: 0.36
Nodes (4): NarrationAudioCache, AudioCue, SynthesizedAudio, offlineWordCues()

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (5): isReadComplete(), AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.31
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "DriveAppDataClient"
Cohesion: 0.11
Nodes (11): MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, IncrementalDriveArchive, Asset, Index (+3 more)

### Community 85 - "PdfWordHit"
Cohesion: 0.26
Nodes (6): PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit, WordHighlightTest

### Community 86 - "SpeechControls.kt"
Cohesion: 0.25
Nodes (4): AutomaticSpeed, forPass(), rampedSpeed(), shouldRetrySpeechAtNormalSpeed()

### Community 89 - "StorageV2"
Cohesion: 0.22
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 94 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 112 - "PdfMarginSettings"
Cohesion: 0.19
Nodes (7): excluding(), NarrationPipeline, buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, alignPdfHits(), PdfNarrationTest

### Community 117 - "TranslatedAudioReserve"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 140 - "formatPlaybackTime"
Cohesion: 0.36
Nodes (3): matchesLibraryFilter(), readerCenterDelta(), ReaderReturnRegressionTest

### Community 143 - "ReadingTimelineTest.kt"
Cohesion: 0.27
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "SynthesizedAudio"
Cohesion: 0.21
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 146 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (7): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), DriveConsentRequired, GoogleAccessRegressionTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **28 isolated node(s):** `DAILY`, `WEEKLY`, `MONTHLY`, `MANUAL`, `CPU` (+23 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 518 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `.read`, `ReadingDocument`, `PreparedSpeech`, `WordSelection`, `ListeningScreens.kt`, `PdfMarginSettings`, `PreparedSpeech`, `ListeningOptions`, `MediaReadingCaption`, `SpeechControls.kt`, `withcontext`, `ReadingService.kt`, `TranslationPages`, `ReaderPlaybackBar`, `PdfNarration.kt`, `LibraryV2`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DAILY`, `WEEKLY`, `MONTHLY` to the rest of the system?**
  _28 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReadingDocument` be split into smaller, more focused modules?**
  _Cohesion score 0.13940256045519203 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `PdfNarration.kt` to `Library`, `DocumentImporter.kt`, `Updates.kt`, `PdfMarginSettings`, `ReadingService`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.11806543385490754 - nodes in this community are weakly interconnected._