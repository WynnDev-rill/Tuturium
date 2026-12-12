# Graph Report - Tuturium  (2026-12-12)

## Corpus Check
- 147 files · ~111,818 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 2108 nodes · 5172 edges · 109 communities (59 shown, 50 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 578 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b354c347`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Updates.kt
- DocxPagePreview.kt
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
- benchmark-adaptive-supertonic.py
- with
- benchmark-adaptive-supertonic.py
- TranslationDownloadService.kt
- GoogleUpdateRegressionTest
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- narrationGain
- PdfWordSelection.kt
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingTimePresentation.kt
- PdfNarration.kt
- PdfMargins
- .open
- .markDirty
- icons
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
- PlaybackTest.kt
- Translation.kt
- ListeningOptions
- Context
- .write
- PdfContentKind
- UtteranceProgressListener
- ReadingService
- ReadingTimeline
- TranslationModel.kt
- Reader.kt
- DocumentImportTest.kt
- dispatchers
- Writer
- MlKitTranslation
- androidx
- Test
- file
- PdfPageSession
- README.md
- MainActivity
- PlaybackTest.kt
- LibraryV2
- AndroidJUnit4
- Listener
- .parseLatestRelease
- OriginalPdfPages
- Updates
- TuturiumAccountScreen.kt
- Tuturium
- LongPdfImportTest.kt
- file
- Tuturium
- pdfHighlightBands
- StorageScreenV2.kt
- GoogleAccountAccess.kt
- After
- PdfWordHit
- Test
- Rujukan audit transisi dan kelancaran Tuturium
- pdfTranslatedWordIndex
- isCompatibleCloudAccount
- SynthesizedAudio
- TuturiumCloud.kt
- TranslationEngine

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 80 edges
2. `ReadingService` - 65 edges
3. `Section` - 56 edges
4. `ListeningOptions` - 46 edges
5. `ReaderContent()` - 45 edges
6. `Library` - 39 edges
7. `LibraryV2()` - 34 edges
8. `WordSelection` - 33 edges
9. `Book` - 32 edges
10. `TuturiumCloud` - 28 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `ReadingService`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/ReadingService.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt

## Import Cycles
- None detected.

## Communities (109 total, 50 thin omitted)

### Community 0 - "Updates.kt"
Cohesion: 0.17
Nodes (3): Release, UpdateCheckException, Updates

### Community 4 - "Library"
Cohesion: 0.05
Nodes (15): Book, Bookmark, Library, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readingTimeline(), readerCenterDelta() (+7 more)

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
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 13 - "ModernScreens.kt"
Cohesion: 0.14
Nodes (14): durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile(), ModernStatistics() (+6 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderSheetsV2.kt"
Cohesion: 0.13
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 17 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.24
Nodes (6): chunks(), engine(), run_synthesis(), generate(), score(), word_errors()

### Community 18 - "with"
Cohesion: 0.08
Nodes (23): jobs, package, name, on, pull_request, push, workflow_dispatch, runs-on (+15 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.18
Nodes (4): replay(), latency(), main(), main()

### Community 22 - "ReadingDocument"
Cohesion: 0.06
Nodes (9): LibraryControlsTest, LibraryV2FlowTest, ReaderFlowTest, ReadingDocument, Section, NativeTranslation, TranslationPages, translationPaging() (+1 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "narrationGain"
Cohesion: 0.28
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.22
Nodes (5): closePdfToken(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords()

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.08
Nodes (17): documentWordEnds(), newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample (+9 more)

### Community 30 - "PdfNarration.kt"
Cohesion: 0.17
Nodes (8): Alur kode, cells(), PdfContentSpan, PdfMarginSettings, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 32 - "PdfMargins"
Cohesion: 0.29
Nodes (3): MarginOverlay(), PdfMarginSheet(), PdfMargins

### Community 33 - ".open"
Cohesion: 0.19
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, DocxPreviewPositionTest

### Community 34 - ".markDirty"
Cohesion: 0.25
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 35 - "icons"
Cohesion: 0.33
Nodes (4): PdfHighlightBand, pdfHighlightBands(), pdfSentenceHighlightHits(), WordHighlightTest

### Community 36 - ".play"
Cohesion: 0.23
Nodes (4): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass

### Community 37 - "WordSelection"
Cohesion: 0.06
Nodes (26): isInLibraryFolder(), clampPdfOffset(), OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, pdfPanForZoom(), pdfWordOutsideViewport() (+18 more)

### Community 40 - "release-notes.md"
Cohesion: 0.06
Nodes (35): 1.3.53, Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23 (+27 more)

### Community 45 - "ReaderTranslation.kt"
Cohesion: 0.13
Nodes (6): ReaderTranslationSheet(), translationGlass(), TranslationLabel(), TranslationLanguageButton(), TranslationPageContent(), TranslationProgressBadge()

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.10
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "Translation.kt"
Cohesion: 0.13
Nodes (14): BlockPriority, downloadLanguagePacks(), generatedTokens(), LanguagePackStatus, DOWNLOADING, FAILED, READY, Progress (+6 more)

### Community 52 - "ListeningOptions"
Cohesion: 0.07
Nodes (14): MediaReadingCaption, Cue, excluding(), forPass(), ListeningOptions, PreparedSpeech, prepareSpeech(), rampedSpeed() (+6 more)

### Community 55 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (12): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService, OfflineSession (+4 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.19
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 59 - "TranslationModel.kt"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 62 - "dispatchers"
Cohesion: 0.34
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 65 - "androidx"
Cohesion: 0.24
Nodes (7): BackupFrequency, DAILY, MANUAL, MONTHLY, WEEKLY, BackupPolicy, BackupPolicyTest

### Community 66 - "Test"
Cohesion: 0.19
Nodes (10): isSimpleTranslationBlock(), mlKitMinimumPercent(), OfflineTranslationRoute, offlineTranslationRoute(), GEMMA, MISSING, ML_KIT, ORIGINAL (+2 more)

### Community 67 - "file"
Cohesion: 0.15
Nodes (4): encodeNarrationOpus(), NarrationResampler, synthesisRanges(), synthesisThreadCount()

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 72 - "LibraryV2"
Cohesion: 0.06
Nodes (24): FolderStore, BookActions, BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), LibraryV2(), PinnedBookTitle() (+16 more)

### Community 73 - "AndroidJUnit4"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 75 - ".parseLatestRelease"
Cohesion: 0.09
Nodes (3): hex(), ModelDownloadError, writeBytesSafely()

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.07
Nodes (4): AccountDetailRow(), DriveBackupScreen(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "Tuturium"
Cohesion: 0.19
Nodes (12): ModernTrash(), rate(), SettingCard(), SettingsScreen(), UpdateDialog(), VoiceOption(), VoiceSlider(), BookRow() (+4 more)

### Community 83 - "file"
Cohesion: 0.05
Nodes (15): DriveArchiveTest, IncrementalDriveBackupTest, MemoryDrive, Stored, DriveAppDataClient, RemoteFile, DriveBackupTransport, DriveArchive (+7 more)

### Community 84 - "Tuturium"
Cohesion: 0.40
Nodes (4): Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 89 - "StorageScreenV2.kt"
Cohesion: 0.22
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 90 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 112 - "PdfWordHit"
Cohesion: 0.30
Nodes (8): NarrationPipeline, buildPdfNarrationPlan(), layoutLines(), PdfLine, alignPdfHits(), ocrPdfWordHits(), PdfWordHit, PdfNarrationTest

### Community 117 - "Test"
Cohesion: 0.25
Nodes (4): shouldPrefetchTranslation(), TranslatedAudioReserve, translationLookaheadPages(), TranslationRunwayTest

### Community 121 - "Rujukan audit transisi dan kelancaran Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 143 - "pdfTranslatedWordIndex"
Cohesion: 0.36
Nodes (3): pdfTranslatedWordIndex(), pdfTranslatedWordStarts(), PdfTranslationHighlightTest

### Community 145 - "SynthesizedAudio"
Cohesion: 0.36
Nodes (4): NarrationAudioCache, AudioCue, SynthesizedAudio, offlineWordCues()

### Community 146 - "TuturiumCloud.kt"
Cohesion: 0.13
Nodes (6): nextDriveUploadOffset(), BackupNetworkUnavailable, CloudAccessException, DriveHttpException, isMatchingDriveAccount(), GoogleAccessRegressionTest

### Community 147 - "TranslationEngine"
Cohesion: 0.33
Nodes (4): TranslationEngine, CPU, GPU, NPU

## Knowledge Gaps
- **28 isolated node(s):** `DAILY`, `WEEKLY`, `MONTHLY`, `MANUAL`, `MARGIN` (+23 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 534 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **50 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `Library`, `.play`, `WordSelection`, `LibraryV2`, `ListeningScreens.kt`, `PdfWordHit`, `PlaybackTest.kt`, `ListeningOptions`, `ReadingDocument`, `ReadingTimePresentation.kt`, `PdfNarration.kt`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 50 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DAILY`, `WEEKLY`, `MONTHLY` to the rest of the system?**
  _28 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReadingDocument` be split into smaller, more focused modules?**
  _Cohesion score 0.09090909090909091 - nodes in this community are weakly interconnected._
- **Why does `ReadingDocument` connect `ReadingDocument` to `.open`, `Library`, `WordSelection`, `PlaybackTest.kt`, `LibraryV2`, `DocumentImporter.kt`, `OriginalPdfPages`, `ListeningScreens.kt`, `ReaderSheetsV2.kt`, `PdfWordHit`, `file`, `ListeningOptions`, `.write`, `ReadingService`, `ReadingTimeline`, `ReadingTimePresentation.kt`, `PdfNarration.kt`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.05370843989769821 - nodes in this community are weakly interconnected._