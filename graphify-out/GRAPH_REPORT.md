# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 143 files · ~108,402 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2033 nodes · 4895 edges · 152 communities (65 shown, 87 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 545 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f3879872`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .play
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
- README.md
- Alur kode
- Reader.kt
- Theme.kt
- with
- benchmark-adaptive-supertonic.py
- MlKitTranslation.kt
- PdfMarginSettings
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- DocumentImportTest
- PdfWordSelection.kt
- ListeningOptions
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReaderPlaybackBar
- LibraryV2
- PlaybackTest.kt
- Audit data, stabilitas, dan transisi Tuturium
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
- file
- .load
- PdfContentKind
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- TuturiumCloud.kt
- isInLibraryFolder
- dispatchers
- BookActions
- .play
- Test
- NarrationOpus.kt
- PdfPageSession
- benchmark-adaptive-supertonic.py
- TranslationEngineTest.kt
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
- DocxPagePreview.kt
- LibraryScreenV2.kt
- DocumentImportTest
- GoogleAccountAccess.kt
- Book
- LibraryPresentation.kt
- isCompatibleCloudAccount
- .write
- GoogleAccessRegressionTest
- TranslationEngine
- SynthesizedAudio
- pdfTranslatedWordIndex
- Test
- NativeVox
- Writer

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

## Communities (152 total, 87 thin omitted)

### Community 0 - ".play"
Cohesion: 0.23
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 1 - "TranslationPages"
Cohesion: 0.27
Nodes (3): TranslationPages, translationPaging(), TranslationPagesTest

### Community 2 - "ReadingDocument"
Cohesion: 0.20
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "PdfNarration.kt"
Cohesion: 0.30
Nodes (3): excluding(), NarrationPipeline, PdfNarrationTest

### Community 4 - "Library"
Cohesion: 0.13
Nodes (3): Bookmark, Library, countDocumentWords()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "NarrationAudioCache.kt"
Cohesion: 0.06
Nodes (37): accelerator(), append_tokens(), ascii_metadata(), bytes(), cancelled(), Clock, decode(), elapsed_ms() (+29 more)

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
Cohesion: 0.11
Nodes (6): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (15): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+7 more)

### Community 14 - "README.md"
Cohesion: 0.12
Nodes (10): Alur narasi Tuturium 1.3.19, Benchmark, Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium (+2 more)

### Community 15 - "Alur kode"
Cohesion: 0.09
Nodes (13): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+5 more)

### Community 16 - "Reader.kt"
Cohesion: 0.09
Nodes (5): formatPlaybackSpeed(), ReaderPlaybackBar(), ReaderTranslationSheet(), TranslationPageContent(), TranslationProgressBadge()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.21
Nodes (3): latency(), main(), main()

### Community 20 - "MlKitTranslation.kt"
Cohesion: 0.15
Nodes (3): awaitResult(), MlKitTranslation, TranslationUnavailable

### Community 21 - "PdfMarginSettings"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "DocumentImportTest"
Cohesion: 0.08
Nodes (25): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan() (+17 more)

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.15
Nodes (10): PDFTextStripper, alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits() (+2 more)

### Community 26 - "ListeningOptions"
Cohesion: 0.13
Nodes (9): forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed() (+1 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReaderPlaybackBar"
Cohesion: 0.12
Nodes (13): newReaderPace(), readerCenterDelta(), formatPlaybackTime(), playbackTimeCaption(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace (+5 more)

### Community 30 - "LibraryV2"
Cohesion: 0.44
Nodes (3): FolderStore, LibraryV2(), ModernLibrary()

### Community 33 - "PlaybackTest.kt"
Cohesion: 0.11
Nodes (3): PlaybackNoCrashTest, PlaybackTest, ReaderVoiceParityTest

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 36 - "ReadingDocument"
Cohesion: 0.21
Nodes (7): generatedTokens(), Progress, read(), TranslationRequest, Work, write(), TranslationSettings

### Community 37 - "WordSelection"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.08
Nodes (24): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+16 more)

### Community 45 - "WordSelection"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "file"
Cohesion: 0.13
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 53 - "LocalTranslationModels.kt"
Cohesion: 0.14
Nodes (7): GgufProfile, HUNYUAN, INSTRUCT, TRANSLATEGEMMA, VOXNEXUS, LocalGguf, LocalTranslationModels

### Community 54 - "file"
Cohesion: 0.14
Nodes (4): PdfSourceStorageTest, amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 55 - ".load"
Cohesion: 0.25
Nodes (4): readingTimeline(), ReadingTimeline, timelineOptions(), ReadingTimelineTest

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (14): narrationBoostMb(), OfflineVoice, UtteranceAudioLength, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback (+6 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "TuturiumCloud.kt"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 62 - "dispatchers"
Cohesion: 0.27
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 66 - "Test"
Cohesion: 0.18
Nodes (6): translationProfile(), shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), GgufProfileTest, TranslationRunwayTest

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.15
Nodes (4): encodeNarrationOpus(), NarrationResampler, synthesisRanges(), synthesisThreadCount()

### Community 68 - "PdfPageSession"
Cohesion: 0.17
Nodes (8): clampPdfOffset(), OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, pdfPanForZoom(), PdfTranslationOverlay(), PdfZoomAnchor

### Community 69 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.20
Nodes (7): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors()

### Community 72 - "ReaderContent"
Cohesion: 0.14
Nodes (9): ModernTrash(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog() (+1 more)

### Community 74 - "TuturiumCloud"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "Updates"
Cohesion: 0.18
Nodes (3): Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "androidx"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 85 - "offlineWordCues"
Cohesion: 0.15
Nodes (8): offlineWordCues(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit, ReaderLibraryUpdateTest, WordHighlightTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.23
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 94 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 102 - "DocxPagePreview.kt"
Cohesion: 0.14
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 115 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 116 - "Book"
Cohesion: 0.24
Nodes (9): Book, BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), PinnedBookTitle(), estimatedReadingSpeed(), hasPosition() (+1 more)

### Community 118 - "LibraryPresentation.kt"
Cohesion: 0.21
Nodes (5): documentWordEnds(), isInLibraryFolder(), matchesLibraryFilter(), sortBooks(), LibraryPresentationTest

### Community 140 - "TranslationEngine"
Cohesion: 0.25
Nodes (7): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus

### Community 143 - "SynthesizedAudio"
Cohesion: 0.61
Nodes (3): NarrationAudioCache, AudioCue, SynthesizedAudio

### Community 145 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 146 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

## Knowledge Gaps
- **22 isolated node(s):** `TRANSLATEGEMMA`, `HUNYUAN`, `INSTRUCT`, `VOXNEXUS`, `DECORATION` (+17 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **87 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `.play`, `TranslationPages`, `ReadingDocument`, `PdfNarration.kt`, `PlaybackTest.kt`, `WordSelection`, `ReadingDocument`, `ListeningScreens.kt`, `Book`, `PdfMarginSettings`, `DocumentImportTest`, `ListeningOptions`, `ReaderPlaybackBar`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `TRANSLATEGEMMA`, `HUNYUAN`, `INSTRUCT` to the rest of the system?**
  _22 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.12941176470588237 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `DocumentImportTest` to `PdfNarration.kt`, `Library`, `DocumentImporter.kt`, `Updates`, `ReadingService`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `NarrationAudioCache.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.061815336463223784 - nodes in this community are weakly interconnected._