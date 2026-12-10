# Graph Report - Tuturium  (2026-12-10)

## Corpus Check
- 142 files · ~107,301 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2022 nodes · 4840 edges · 155 communities (63 shown, 92 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 545 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3a6ff3cb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- LibraryV2
- Test
- ReadingDocument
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
- ReaderSheetsV2.kt
- ReaderActions.kt
- PlaybackNoCrashTest.kt
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- PreparedSpeech
- LibraryV2FlowTest
- Benchmark Supertonic 3 · Tuturium 1.3.12
- BookActions
- PdfWordSelection.kt
- TranslationPages
- Pemrosesan teks untuk narasi Tuturium
- ReadingTimePresentation.kt
- PdfNarration.kt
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
- ListeningOptions
- .write
- ReaderVoiceParityTest.kt
- Theme.kt
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- ReaderContent
- isInLibraryFolder
- dispatchers
- Book
- MlKitTranslation
- Test
- file
- PdfPageSession
- README.md
- MainActivity
- PlaybackTest.kt
- ReaderContent
- Listener
- .parseLatestRelease
- OriginalPdfPages
- Updates
- TuturiumAccountScreen.kt
- LibraryScreenV2.kt
- NativeTranslation
- LongPdfImportTest.kt
- CloudAccessException
- TranslationModel.kt
- pdfHighlightBands
- Offset
- StorageScreenV2.kt
- GoogleAccountAccess.kt
- DocumentImportTest
- LanguagePackStatus
- pdfHighlightWords
- nearestPdfWord
- PdfWordHit
- Test
- Rujukan audit transisi dan kelancaran Tuturium
- formatPlaybackTime
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- SynthesizedAudio
- TuturiumCloud.kt
- TranslationEngine
- Alur kode
- Supertonic adaptif · Tuturium 1.3.17
- ReaderLayout
- Audit data, stabilitas, dan transisi Tuturium
- instrumentationregistry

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
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (155 total, 92 thin omitted)

### Community 0 - "LibraryV2"
Cohesion: 0.39
Nodes (3): FolderStore, FolderEditorV2(), LibraryV2()

### Community 1 - "Test"
Cohesion: 0.32
Nodes (4): modelDownloadPercent(), modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 2 - "ReadingDocument"
Cohesion: 0.20
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 4 - "Library"
Cohesion: 0.13
Nodes (3): Bookmark, Library, countDocumentWords()

### Community 5 - "Design System: Tuturium"
Cohesion: 0.18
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
Cohesion: 0.22
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderSheetsV2.kt"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 16 - "ReaderActions.kt"
Cohesion: 0.12
Nodes (11): AppearanceChoice(), AppearanceSwitch(), findReaderMatches(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet(), readerCursorColor(), ReaderMatch (+3 more)

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 21 - "PreparedSpeech"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.13
Nodes (8): closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords(), Writer

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.06
Nodes (22): documentWordEnds(), newReaderPace(), readingTimeline(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile (+14 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.13
Nodes (12): cells(), PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE (+4 more)

### Community 32 - "Pass"
Cohesion: 0.25
Nodes (6): Pass, selectSpokenWord(), WordSelection, forPass(), ReaderUpdateTest, ReaderWordSelectionTest

### Community 33 - ".open"
Cohesion: 0.20
Nodes (6): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.27
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 36 - ".play"
Cohesion: 0.17
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, PreparedSpeech

### Community 37 - "WordSelection"
Cohesion: 0.25
Nodes (7): splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationProgressPercent(), TranslationSource

### Community 40 - "release-notes.md"
Cohesion: 0.07
Nodes (29): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+21 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.11
Nodes (9): Reader(), ReaderContent(), ReaderOptions(), ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent() (+1 more)

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "DriveArchive"
Cohesion: 0.15
Nodes (3): DriveArchiveTest, DriveArchive, RestoreBook

### Community 51 - "Translation.kt"
Cohesion: 0.18
Nodes (10): BlockPriority, downloadLanguagePacks(), generatedTokens(), Progress, read(), TranslationRequest, TranslationUnavailable, Work (+2 more)

### Community 52 - "ListeningOptions"
Cohesion: 0.14
Nodes (8): ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), IndonesianNormalizationTest, SpeechControlTest

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (12): narrationBoostMb(), availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService, OfflineSession (+4 more)

### Community 59 - "TranslationModel.kt"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 60 - "ReaderContent"
Cohesion: 0.06
Nodes (3): FileArtwork(), toggleSelected(), rate()

### Community 61 - "isInLibraryFolder"
Cohesion: 0.38
Nodes (3): isInLibraryFolder(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 62 - "dispatchers"
Cohesion: 0.30
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 63 - "Book"
Cohesion: 0.19
Nodes (7): Book, sortBooks(), BookProgressLabel(), bookRows(), PinnedBookTitle(), SheetAction(), LibraryPresentationTest

### Community 66 - "Test"
Cohesion: 0.10
Nodes (15): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+7 more)

### Community 67 - "file"
Cohesion: 0.17
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 72 - "ReaderContent"
Cohesion: 0.14
Nodes (8): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 75 - ".parseLatestRelease"
Cohesion: 0.21
Nodes (3): GoogleUpdateRegressionTest, Release, UpdateCheckException

### Community 76 - "OriginalPdfPages"
Cohesion: 0.31
Nodes (6): clampPdfOffset(), OriginalPdfPages(), PdfPageIndicator(), pdfPanForZoom(), PdfTranslationOverlay(), PdfZoomAnchor

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.08
Nodes (5): MarginOverlay(), PdfMarginSheet(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "LibraryScreenV2.kt"
Cohesion: 0.35
Nodes (6): SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 83 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 85 - "pdfHighlightBands"
Cohesion: 0.31
Nodes (4): PdfHighlightBand, pdfHighlightBands(), pdfSentenceHighlightHits(), WordHighlightTest

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.24
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 96 - "LanguagePackStatus"
Cohesion: 0.50
Nodes (4): LanguagePackStatus, DOWNLOADING, FAILED, READY

### Community 112 - "PdfWordHit"
Cohesion: 0.19
Nodes (10): excluding(), NarrationPipeline, buildPdfNarrationPlan(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings, alignPdfHits() (+2 more)

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.18
Nodes (8): Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium, Titik audit di Tuturium, Audit Google dan pembaruan Tuturium 1.3.6, Identitas dan Google Cloud, Temuan, Uji langsung

### Community 140 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.43
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "SynthesizedAudio"
Cohesion: 0.13
Nodes (7): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, offlineWordCues(), NarrationAudioTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

### Community 149 - "Alur kode"
Cohesion: 0.25
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 150 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 152 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 153 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.40
Nodes (5): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan

## Knowledge Gaps
- **24 isolated node(s):** `CPU`, `GPU`, `NPU`, `DOWNLOADING`, `FAILED` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 537 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **92 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `ReadingDocument`, `.play`, `WordSelection`, `PlaybackTest.kt`, `ListeningScreens.kt`, `PdfWordHit`, `ListeningOptions`, `PreparedSpeech`, `Alur kode`, `TranslationPages`, `ReadingTimePresentation.kt`, `Book`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CPU`, `GPU`, `NPU` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.12941176470588237 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `LibraryV2`, `Library`, `DocumentImporter.kt`, `PlaybackNoCrashTest.kt`, `LibraryV2FlowTest`, `ReaderLayout`, `TranslationPages`, `ReadingTimePresentation.kt`, `PdfNarration.kt`, `Pass`, `.open`, `.play`, `ReaderFlowTest.kt`, `ReaderTranslation.kt`, `ListeningScreens.kt`, `DriveArchive`, `ListeningOptions`, `.write`, `ReaderVoiceParityTest.kt`, `ReadingService`, `PlaybackTest.kt`, `PdfWordHit`, `Test`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `NarrationAudioCache.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06748911465892599 - nodes in this community are weakly interconnected._