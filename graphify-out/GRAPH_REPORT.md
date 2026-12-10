# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 145 files · ~108,864 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2054 nodes · 4954 edges · 144 communities (60 shown, 84 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 554 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `20becffd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .play
- Book
- ReadingDocument
- NarrationPipeline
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
- LibraryV2
- Reader.kt
- BookActions
- with
- benchmark-adaptive-supertonic.py
- MlKitTranslation.kt
- PdfMarginSettings
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- ReaderSheetsV2.kt
- PdfWordSelection.kt
- ListeningOptions
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingPosition
- PdfNarration.kt
- TuturiumCloud.kt
- PlaybackTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- Tuturium.kt
- ReadingDocument
- GgufProfile
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- GgufMetadataReader
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- file
- TranslationReaderTest.kt
- LocalTranslationModels.kt
- NarrationAudioCache.kt
- ReaderVoiceParityTest.kt
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- ReaderContent
- isInLibraryFolder
- dispatchers
- GgufMetadataTest
- .play
- Test
- NarrationOpus.kt
- PdfPageSession
- README.md
- TranslationEngineTest.kt
- SynthesizedAudio
- ReaderContent
- TuturiumCloud
- DocxPagePreview.kt
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- file
- CloudAccessException
- androidx
- offlineWordCues
- StorageScreenV2.kt
- MainActivity
- TranslationModel.kt
- Supertonic adaptif · Tuturium 1.3.17
- LibraryScreenV2.kt
- DocumentImportTest
- GoogleAccountAccess.kt
- Audit data, stabilitas, dan transisi Tuturium
- isCompatibleCloudAccount
- .write
- GoogleAccessRegressionTest
- TranslationEngine
- pdfTranslatedWordIndex
- Test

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

## Communities (144 total, 84 thin omitted)

### Community 0 - ".play"
Cohesion: 0.15
Nodes (6): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PlaybackMetrics, PreparedSpeech

### Community 1 - "Book"
Cohesion: 0.13
Nodes (13): Book, documentWordEnds(), isInLibraryFolder(), matchesLibraryFilter(), sortBooks(), BookProgressLabel(), bookRows(), FolderEditorV2() (+5 more)

### Community 2 - "ReadingDocument"
Cohesion: 0.15
Nodes (6): DriveArchiveTest, ReaderFlowTest, DriveArchive, RestoreBook, ReadingDocument, Section

### Community 3 - "NarrationPipeline"
Cohesion: 0.18
Nodes (8): excluding(), NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, PdfNarrationTest

### Community 4 - "Library"
Cohesion: 0.13
Nodes (3): Bookmark, Library, countDocumentWords()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "NarrationAudioCache.kt"
Cohesion: 0.07
Nodes (35): accelerator(), append_tokens(), bytes(), cancelled(), Clock, decode(), elapsed_ms(), fail() (+27 more)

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
Cohesion: 0.18
Nodes (16): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+8 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "LibraryV2"
Cohesion: 0.44
Nodes (3): FolderStore, LibraryV2(), ModernLibrary()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 20 - "MlKitTranslation.kt"
Cohesion: 0.16
Nodes (3): awaitResult(), MlKitTranslation, TranslationUnavailable

### Community 21 - "PdfMarginSettings"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "ReaderSheetsV2.kt"
Cohesion: 0.28
Nodes (7): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet()

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.11
Nodes (15): PDFTextStripper, alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits() (+7 more)

### Community 26 - "ListeningOptions"
Cohesion: 0.08
Nodes (20): selectSpokenWord(), WordSelection, forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds() (+12 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingPosition"
Cohesion: 0.06
Nodes (21): newReaderPace(), readingTimeline(), readerCenterDelta(), formatPlaybackSpeed(), formatPlaybackTime(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot (+13 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.09
Nodes (18): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, cells(), PdfContentKind, DECORATION (+10 more)

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.18
Nodes (8): Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium, Audit Google dan pembaruan Tuturium 1.3.6, Identitas dan Google Cloud, Temuan, Uji langsung

### Community 35 - "Tuturium.kt"
Cohesion: 0.16
Nodes (5): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 36 - "ReadingDocument"
Cohesion: 0.21
Nodes (7): generatedTokens(), Progress, read(), TranslationRequest, Work, write(), TranslationSettings

### Community 37 - "GgufProfile"
Cohesion: 0.19
Nodes (8): GgufProfile, HUNYUAN, INSTRUCT, TRANSLATEGEMMA, VOXNEXUS, localGgufProfile(), translationProfile(), GgufProfileTest

### Community 40 - "release-notes.md"
Cohesion: 0.08
Nodes (25): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+17 more)

### Community 45 - "GgufMetadataReader"
Cohesion: 0.33
Nodes (3): GgufMetadata, GgufMetadataReader, readGgufMetadata()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (27): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+19 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 54 - "NarrationAudioCache.kt"
Cohesion: 0.16
Nodes (4): amplifyNarration(), narrationGain(), NarrationAudioTest, ReaderUpdateTest

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "ReaderContent"
Cohesion: 0.09
Nodes (14): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+6 more)

### Community 61 - "isInLibraryFolder"
Cohesion: 0.33
Nodes (4): clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 62 - "dispatchers"
Cohesion: 0.23
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 66 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 68 - "PdfPageSession"
Cohesion: 0.21
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 72 - "ReaderContent"
Cohesion: 0.15
Nodes (5): ReaderTranslationSheet(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 74 - "TuturiumCloud"
Cohesion: 0.25
Nodes (4): CloudAccessException, TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "DocxPagePreview.kt"
Cohesion: 0.06
Nodes (10): GoogleUpdateRegressionTest, docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), Release, UpdateCheckException (+2 more)

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.23
Nodes (3): DriveAppDataClient, RemoteFile, nextDriveUploadOffset()

### Community 84 - "androidx"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 85 - "offlineWordCues"
Cohesion: 0.14
Nodes (10): layoutLines(), PdfLine, nearestPdfWord(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit (+2 more)

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 91 - "TranslationModel.kt"
Cohesion: 0.12
Nodes (3): hex(), ModelDownloadError, NativeVox

### Community 94 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 104 - "LibraryScreenV2.kt"
Cohesion: 0.12
Nodes (3): FileArtwork(), SheetAction(), toggleSelected()

### Community 115 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 118 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.40
Nodes (5): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan

### Community 121 - ".write"
Cohesion: 0.17
Nodes (7): NarrationAudioCache, AudioCue, OfflineSynth, synthesisRanges(), synthesisThreadCount(), SynthesizedAudio, offlineWordCues()

### Community 140 - "TranslationEngine"
Cohesion: 0.25
Nodes (7): selectEngine(), TranslationEngine, AUTO, CPU, GPU, NPU, TranslationEngineStatus

### Community 145 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 146 - "Test"
Cohesion: 0.32
Nodes (4): modelDownloadPercent(), modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

## Knowledge Gaps
- **22 isolated node(s):** `model`, `context`, `cached_prefix`, `ticket`, `prefill_ms` (+17 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 539 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **84 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Alur kode` connect `PdfNarration.kt` to `NarrationPipeline`, `Library`, `DocumentImporter.kt`, `DocxPagePreview.kt`, `ReadingService`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `model`, `context`, `cached_prefix` to the rest of the system?**
  _22 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `.play` be split into smaller, more focused modules?**
  _Cohesion score 0.14532019704433496 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `.play`, `Book`, `ReadingDocument`, `NarrationPipeline`, `PlaybackTest.kt`, `ReadingDocument`, `ListeningScreens.kt`, `PdfMarginSettings`, `ListeningOptions`, `ReadingPosition`, `PdfNarration.kt`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Book` be split into smaller, more focused modules?**
  _Cohesion score 0.13043478260869565 - nodes in this community are weakly interconnected._