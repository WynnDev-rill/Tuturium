# Graph Report - Tuturium  (2026-12-09)

## Corpus Check
- 137 files · ~103,370 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1824 nodes · 4565 edges · 96 communities (53 shown, 43 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 523 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a9ea3add`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- BookCatalogScreen.kt
- Translation
- ReadingDocument
- ReadingPace.kt
- Library
- Design System: Tuturium
- steps
- Tuturium
- with
- .optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed
- SupertonicBuffer
- ModernScreens.kt
- Riset Tuturium
- Alur kode
- ReaderContent
- Reader.kt
- with
- benchmark-adaptive-supertonic.py
- translation.cpp
- DriveArchive
- Benchmark Supertonic 3 · Tuturium 1.3.12
- Akselerasi Supertonic 3 di Tuturium
- Writer
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingTimePresentation.kt
- DocumentImportTest.kt
- OfflineVoices.kt
- DocumentImportTest
- DocumentImportTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- ReadingPace.kt
- ReadingDocument
- ListeningOptions
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- LibraryV2FlowTest
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Tuturium.kt
- .findsNearestWordOnSameLineButNotAcrossPage
- Tuturium.kt
- ReaderLayout
- StorageScreenV2.kt
- ReaderPlaybackBar
- ReadingPosition
- ReaderVoiceParityTest.kt
- ReadingService
- ReadingTimeline
- PlaybackTest.kt
- Supertonic adaptif · Tuturium 1.3.17
- .contextDistinguishesDatesTimesFractionsAndMath
- LongPdfImportTest.kt
- MediaReadingCaption
- Test
- PlaybackNoCrashTest.kt
- IndonesianNumbers.kt
- PdfContentKind
- README.md
- UtteranceAudioLength
- NarrationPipeline
- LibraryV2FlowTest
- Test
- TuturiumCloud.kt
- Updates
- UtteranceProgressListener
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- TranslationPages
- PreparedSpeech
- GoogleUpdateRegressionTest
- BookCatalog.kt
- LibraryControlsTest
- formatPlaybackTime
- Writer
- OfflineCatalog
- DocxPagePreview.kt

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 77 edges
2. `ReadingService` - 66 edges
3. `Section` - 49 edges
4. `ListeningOptions` - 45 edges
5. `ReaderContent()` - 43 edges
6. `Library` - 37 edges
7. `Translation` - 32 edges
8. `Book` - 32 edges
9. `LibraryV2()` - 32 edges
10. `PreparedSpeech` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (96 total, 43 thin omitted)

### Community 1 - "Translation"
Cohesion: 0.10
Nodes (11): Translation, Work, TranslationRequest, TranslationUnavailable, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor (+3 more)

### Community 2 - "ReadingDocument"
Cohesion: 0.20
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "ReadingPace.kt"
Cohesion: 0.34
Nodes (5): newReaderPace(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace

### Community 4 - "Library"
Cohesion: 0.06
Nodes (16): FolderStore, Book, Library, BookActions, countDocumentWords(), documentWordEnds(), isInLibraryFolder(), matchesLibraryFilter() (+8 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 7 - "steps"
Cohesion: 0.05
Nodes (36): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, REQUESTED_TAG, TAG, TUTURIUM_STORE_PASSWORD (+28 more)

### Community 8 - "Tuturium"
Cohesion: 0.12
Nodes (17): Aktivasi rilis otomatis (sekali saja), Akun Google dan pembaruan 1.3.6, Build dan pengujian, Desain, Katalog Buku, Menandatangani dan menerbitkan, Pasang dan gunakan, Pembaruan 1.1.1 (+9 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (31): concurrency, cancel-in-progress, group, jobs, verify, name, on, pull_request (+23 more)

### Community 10 - ".optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed"
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "SupertonicBuffer"
Cohesion: 0.20
Nodes (5): SupertonicBuffer, synthesisThreadCount(), findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 13 - "ModernScreens.kt"
Cohesion: 0.14
Nodes (17): FileArtwork(), DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricBars(), MetricPair(), ModernDetailHeader(), ModernHome() (+9 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "Alur kode"
Cohesion: 0.25
Nodes (6): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium, PdfMarginStore

### Community 16 - "ReaderContent"
Cohesion: 0.07
Nodes (24): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+16 more)

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 22 - "DriveArchive"
Cohesion: 0.13
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.23
Nodes (4): PdfContentSpan, PdfNarrationPlan, PdfNarrationStore, Key

### Community 25 - "Writer"
Cohesion: 0.13
Nodes (15): alignPdfHits(), closePdfToken(), matchPdfWords(), nearestPdfWord(), ocrPdfWordHits(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords() (+7 more)

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.18
Nodes (7): estimatedReadingSpeed(), hasPosition(), isReadComplete(), libraryReadingLabel(), narrationMillisPerWord(), readingPosition(), readingSpeed()

### Community 30 - "DocumentImportTest.kt"
Cohesion: 0.33
Nodes (4): clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.30
Nodes (5): OfflineVoiceRuntimeTest, refreshOfflineModels(), OfflinePass, OfflineModel, OfflineModelStore

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "ReadingPace.kt"
Cohesion: 0.28
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 37 - "ListeningOptions"
Cohesion: 0.10
Nodes (4): OfflineAudio, Clip, Listener, PlaybackMetrics

### Community 40 - "release-notes.md"
Cohesion: 0.12
Nodes (15): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+7 more)

### Community 45 - "LibraryV2FlowTest"
Cohesion: 0.27
Nodes (5): Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "Tuturium.kt"
Cohesion: 0.14
Nodes (6): TuturiumAbout(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium()

### Community 52 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 54 - "ReaderPlaybackBar"
Cohesion: 0.24
Nodes (4): playbackTimeCaption(), ReaderPlaybackBar(), ReadingPosition, timelineOptions()

### Community 55 - "ReadingPosition"
Cohesion: 0.18
Nodes (7): DocxPagePreview, OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.36
Nodes (3): readingTimeline(), ReadingTimeline, ReadingTimelineTest

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 62 - "LongPdfImportTest.kt"
Cohesion: 0.22
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 63 - "MediaReadingCaption"
Cohesion: 0.18
Nodes (4): MediaReadingCaption, Cue, PreparedSpeech, MediaReadingCaptionTest

### Community 64 - "Test"
Cohesion: 0.26
Nodes (5): NarrationAudioCache, AudioCue, synthesisRanges(), SynthesizedAudio, offlineWordCues()

### Community 67 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (18): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+10 more)

### Community 68 - "PdfContentKind"
Cohesion: 0.17
Nodes (10): cells(), layoutLines(), PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN (+2 more)

### Community 71 - "NarrationPipeline"
Cohesion: 0.19
Nodes (8): excluding(), NarrationPipeline, MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), PdfMargins, PdfMarginSettings, PdfNarrationTest

### Community 74 - "TuturiumCloud.kt"
Cohesion: 0.05
Nodes (16): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), driveAuthorization(), googleAccessMessage(), isAccountReauthFailure(), MainActivity, CloudAccessException (+8 more)

### Community 75 - "Updates"
Cohesion: 0.21
Nodes (3): Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.10
Nodes (4): formatPlaybackSpeed(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 80 - "TranslationPages"
Cohesion: 0.32
Nodes (3): TranslationPages, translationPaging(), TranslationPagesTest

### Community 82 - "PreparedSpeech"
Cohesion: 0.13
Nodes (9): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), seekBySeconds(), shouldRetrySpeechAtNormalSpeed(), IndonesianNormalizationTest (+1 more)

### Community 88 - "BookCatalog.kt"
Cohesion: 0.08
Nodes (31): BookCatalogEntry, BookCatalogPage, BookCatalogSection, bookEntry(), BookFileFormat, DOCX, EPUB, PDF (+23 more)

### Community 90 - "formatPlaybackTime"
Cohesion: 0.36
Nodes (3): readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 102 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (4): docxPageForPosition(), DocxPageIndex, DocxPagePreviews, DocxPreviewPositionTest

## Knowledge Gaps
- **10 isolated node(s):** `EPUB`, `PDF`, `DOCX`, `TEXT`, `DECORATION` (+5 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 449 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `Translation`, `ReadingDocument`, `ReadingPace.kt`, `Library`, `ListeningOptions`, `UtteranceAudioLength`, `NarrationPipeline`, `ListeningScreens.kt`, `Alur kode`, `TranslationPages`, `PreparedSpeech`, `Translation.kt`, `PlaybackTest.kt`, `MediaReadingCaption`?**
  _High betweenness centrality (0.142) - this node is a cross-community bridge._
- **Are the 43 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 43 INFERRED edges - model-reasoned connections that need verification._
- **What connects `EPUB`, `PDF`, `DOCX` to the rest of the system?**
  _10 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `BookCatalogScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07816091954022988 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `Library`, `NarrationPipeline`, `.optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed`, `Updates`, `Akselerasi Supertonic 3 di Tuturium`, `ReadingService`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Translation` be split into smaller, more focused modules?**
  _Cohesion score 0.10202020202020202 - nodes in this community are weakly interconnected._