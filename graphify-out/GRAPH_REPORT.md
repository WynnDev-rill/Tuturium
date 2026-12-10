# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 142 files · ~106,932 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2012 nodes · 4822 edges · 144 communities (59 shown, 85 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 544 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cfb5d08e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Test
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
- Riset Tuturium
- ReaderContent
- PdfMarginSheet.kt
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- PreparedSpeech
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- ReaderMenuSheet
- PdfWordSelection.kt
- TranslationPages
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingPosition
- PdfNarration.kt
- assertequals
- Pass
- .open
- .markDirty
- .play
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
- Tuturium.kt
- DriveArchive
- Translation.kt
- .manualSourceAndNativeAbiLoadWithoutModelDownload
- .write
- ReaderVoiceParityTest.kt
- Tuturium.kt
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- ReaderContent
- isInLibraryFolder
- dispatchers
- Theme.kt
- MlKitTranslation
- Test
- file
- PdfPageSession
- README.md
- MainActivity
- PdfSourceStorageTest.kt
- ReaderContent
- Listener
- Updates.kt
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- LongPdfImportTest.kt
- CloudAccessException
- ReadingTimeline
- PdfWordHit
- .mapsRepeatedPdfWordsInReadingOrder
- StorageScreenV2.kt
- GoogleAccountAccess.kt
- DocumentImportTest
- Writer
- PdfContentKind
- pdfHighlightWords
- nearestPdfWord
- LibraryControlsTest
- TranslationModel.kt
- Rujukan audit transisi dan kelancaran Tuturium
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- GoogleAccessRegressionTest
- TranslationEngine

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
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (144 total, 85 thin omitted)

### Community 1 - "Test"
Cohesion: 0.40
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 2 - "ReadingDocument"
Cohesion: 0.16
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "PdfNarration.kt"
Cohesion: 0.13
Nodes (14): NarrationPipeline, buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings, PdfMarginStore (+6 more)

### Community 4 - "Library"
Cohesion: 0.05
Nodes (21): FolderStore, Book, Bookmark, Library, BookActions, countDocumentWords(), documentWordEnds(), matchesLibraryFilter() (+13 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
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
Cohesion: 0.17
Nodes (18): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernLibrary() (+10 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderContent"
Cohesion: 0.20
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "PreparedSpeech"
Cohesion: 0.08
Nodes (12): MediaReadingCaption, Cue, excluding(), forPass(), PreparedSpeech, prepareSpeech(), rampedSpeed(), safePreparedSpeech() (+4 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "ReaderMenuSheet"
Cohesion: 0.25
Nodes (7): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet()

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.16
Nodes (7): closePdfToken(), matchPdfWords(), PdfHighlightBand, pdfHighlightBands(), pdfKey(), pdfSentenceHighlightHits(), PdfWordStripper

### Community 26 - "TranslationPages"
Cohesion: 0.23
Nodes (4): ListeningOptions, TranslationPages, translationPaging(), TranslationPagesTest

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingPosition"
Cohesion: 0.10
Nodes (16): newReaderPace(), readerCenterDelta(), formatPlaybackSpeed(), formatPlaybackTime(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+8 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.16
Nodes (9): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfContentSpan, PdfNarrationPlan, PdfNarrationStore (+1 more)

### Community 32 - "Pass"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 33 - ".open"
Cohesion: 0.13
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.26
Nodes (4): isMatchingDriveAccount(), TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 36 - ".play"
Cohesion: 0.17
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PlaybackMetrics

### Community 37 - "WordSelection"
Cohesion: 0.30
Nodes (7): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.07
Nodes (28): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+20 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "DriveArchive"
Cohesion: 0.13
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 51 - "Translation.kt"
Cohesion: 0.18
Nodes (7): BlockPriority, generatedTokens(), Progress, read(), TranslationUnavailable, Work, write()

### Community 54 - ".write"
Cohesion: 0.25
Nodes (5): NarrationAudioCache, AudioCue, OfflineSynth, synthesisRanges(), SynthesizedAudio

### Community 56 - "Tuturium.kt"
Cohesion: 0.14
Nodes (5): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 57 - "ReadingService"
Cohesion: 0.05
Nodes (13): narrationBoostMb(), OfflineVoice, UtteranceAudioLength, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService (+5 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.21
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel.kt"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "ReaderContent"
Cohesion: 0.07
Nodes (4): FileArtwork(), toggleSelected(), rate(), readerTypeface()

### Community 61 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 62 - "dispatchers"
Cohesion: 0.27
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 66 - "Test"
Cohesion: 0.10
Nodes (15): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+7 more)

### Community 67 - "file"
Cohesion: 0.10
Nodes (6): amplifyNarration(), narrationGain(), encodeNarrationOpus(), NarrationResampler, synthesisThreadCount(), NarrationAudioTest

### Community 68 - "PdfPageSession"
Cohesion: 0.21
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 72 - "ReaderContent"
Cohesion: 0.16
Nodes (4): MenuFrameRate(), TuturiumDialog(), TuturiumMenu(), TuturiumSheet()

### Community 75 - "Updates.kt"
Cohesion: 0.10
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.12
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.40
Nodes (6): SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 84 - "ReadingTimeline"
Cohesion: 0.25
Nodes (4): readingTimeline(), ReadingTimeline, timelineOptions(), ReadingTimelineTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 96 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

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
- **21 isolated node(s):** `CPU`, `GPU`, `NPU`, `cached_prefix`, `context` (+16 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 530 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **85 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `ReadingDocument`, `PdfNarration.kt`, `Library`, `.play`, `WordSelection`, `ListeningScreens.kt`, `PreparedSpeech`, `ReaderVoiceParityTest.kt`, `TranslationPages`, `ReadingPosition`, `PdfNarration.kt`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CPU`, `GPU`, `NPU` to the rest of the system?**
  _21 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PdfNarration.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1282051282051282 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `PdfNarration.kt` to `PdfNarration.kt`, `Library`, `DocumentImporter.kt`, `Updates.kt`, `ReadingService`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.05036344755970924 - nodes in this community are weakly interconnected._