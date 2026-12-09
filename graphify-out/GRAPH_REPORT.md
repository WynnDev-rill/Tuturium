# Graph Report - Tuturium  (2026-12-09)

## Corpus Check
- 131 files · ~99,177 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1754 nodes · 4371 edges · 92 communities (54 shown, 38 thin omitted)
- Extraction: 88% EXTRACTED · 12% INFERRED · 0% AMBIGUOUS · INFERRED: 510 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `48bdd0bc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PreparedSpeech
- Translation
- PdfNarration.kt
- ReadingPace.kt
- Library
- Design System: Tuturium
- PdfMarginSheet.kt
- steps
- Tuturium
- with
- .optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed
- SupertonicBuffer
- ModernScreens.kt
- Riset Tuturium
- PdfWordHit
- LibraryV2
- Reader.kt
- with
- benchmark-adaptive-supertonic.py
- translation.cpp
- ReadingDocument
- Benchmark Supertonic 3 · Tuturium 1.3.12
- Akselerasi Supertonic 3 di Tuturium
- Writer
- CloudAccessException
- Pemrosesan teks untuk narasi Tuturium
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
- ReadingTimeline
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
- isMatchingDriveAccount
- Test
- .markDirty
- MainActivity
- UtteranceProgressListener
- .highlightUsesOnlyCurrentPassAndIntersectingWords
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- NestedScrollConnection
- PreparedSpeech
- GoogleAccountAccess.kt
- isCompatibleCloudAccount
- Updates.kt

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 77 edges
2. `ReadingService` - 66 edges
3. `Section` - 49 edges
4. `ListeningOptions` - 45 edges
5. `ReaderContent()` - 43 edges
6. `Library` - 37 edges
7. `Book` - 32 edges
8. `LibraryV2()` - 32 edges
9. `Translation` - 32 edges
10. `PreparedSpeech` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt
- `Alur kode` --references--> `ReadingService`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/ReadingService.kt
- `Alur kode` --references--> `Updates`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Updates.kt

## Import Cycles
- None detected.

## Communities (92 total, 38 thin omitted)

### Community 0 - "PreparedSpeech"
Cohesion: 0.22
Nodes (4): OfflineVoiceRuntimeTest, OfflinePass, synthesisRanges(), PreparedSpeech

### Community 1 - "Translation"
Cohesion: 0.08
Nodes (12): ReaderTranslationSheet(), Translation, Work, TranslationRequest, TranslationUnavailable, splitTranslationText(), TranslatedPage, TranslationBlock (+4 more)

### Community 2 - "PdfNarration.kt"
Cohesion: 0.20
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 3 - "ReadingPace.kt"
Cohesion: 0.34
Nodes (5): newReaderPace(), NarrationPaceSnapshot, PaceProfile, PaceSample, ReadingPace

### Community 4 - "Library"
Cohesion: 0.07
Nodes (9): Book, Library, countDocumentWords(), matchesLibraryFilter(), sortBooks(), readerCenterDelta(), formatPlaybackTime(), LibraryPresentationTest (+1 more)

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 7 - "steps"
Cohesion: 0.05
Nodes (36): concurrency, cancel-in-progress, group, GH_TOKEN, KEYSTORE_BASE64, REQUESTED_TAG, TAG, TUTURIUM_STORE_PASSWORD (+28 more)

### Community 8 - "Tuturium"
Cohesion: 0.12
Nodes (16): Aktivasi rilis otomatis (sekali saja), Akun Google dan pembaruan 1.3.6, Build dan pengujian, Desain, Menandatangani dan menerbitkan, Pasang dan gunakan, Pembaruan 1.1.1, Pembaruan 1.3.2 (+8 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (31): concurrency, cancel-in-progress, group, jobs, verify, name, on, pull_request (+23 more)

### Community 10 - ".optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed"
Cohesion: 0.06
Nodes (7): DocumentImporter, ExpandedDocumentBudget, FilterInputStream, PDFTextStripper, copyPlainText(), ImportTextSections, ImportTextSectionsTest

### Community 12 - "SupertonicBuffer"
Cohesion: 0.22
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 13 - "ModernScreens.kt"
Cohesion: 0.17
Nodes (15): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+7 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "PdfWordHit"
Cohesion: 0.40
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

### Community 16 - "LibraryV2"
Cohesion: 0.07
Nodes (22): FolderStore, BookActions, BookProgressLabel(), bookRows(), FileArtwork(), FolderEditorV2(), LibraryV2(), PinnedBookTitle() (+14 more)

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 22 - "ReadingDocument"
Cohesion: 0.05
Nodes (11): DriveArchiveTest, LibraryControlsTest, LibraryV2FlowTest, ReaderFlowTest, DriveArchive, RestoreBook, Bookmark, ReadingDocument (+3 more)

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.17
Nodes (7): layoutLines(), PdfContentSpan, PdfLine, PdfMarginStore, PdfNarrationPlan, PdfNarrationStore, Key

### Community 25 - "Writer"
Cohesion: 0.13
Nodes (9): alignPdfHits(), closePdfToken(), matchPdfWords(), ocrPdfWordHits(), pdfKey(), PdfWordStripper, readPdfWordHits(), readPdfWords() (+1 more)

### Community 26 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.25
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.20
Nodes (6): estimatedReadingSpeed(), hasPosition(), libraryReadingLabel(), narrationMillisPerWord(), readingPosition(), readingSpeed()

### Community 30 - "DocumentImportTest.kt"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.37
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 35 - "ReadingPace.kt"
Cohesion: 0.21
Nodes (3): amplifyNarration(), narrationGain(), NarrationAudioTest

### Community 37 - "ListeningOptions"
Cohesion: 0.09
Nodes (4): OfflineAudio, Clip, Listener, PlaybackMetrics

### Community 40 - "release-notes.md"
Cohesion: 0.13
Nodes (14): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+6 more)

### Community 45 - "LibraryV2FlowTest"
Cohesion: 0.27
Nodes (5): Pass, selectSpokenWord(), WordSelection, ReaderUpdateTest, ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Tuturium.kt"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 50 - "ReadingTimeline"
Cohesion: 0.16
Nodes (8): nearestPdfWord(), PdfHighlightBand, pdfHighlightBands(), pdfHighlightWords(), pdfSentenceHighlightHits(), PdfWordHit, ReaderAudioSelectionTest, WordHighlightTest

### Community 51 - "Tuturium.kt"
Cohesion: 0.12
Nodes (7): ModernTrash(), BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), TuturiumDialog()

### Community 52 - "ReaderLayout"
Cohesion: 0.60
Nodes (3): buildReaderLayout(), ReaderLayout, ReaderRow

### Community 53 - "StorageScreenV2.kt"
Cohesion: 0.17
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 54 - "ReaderPlaybackBar"
Cohesion: 0.19
Nodes (6): formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), ReadingPosition, timelineOptions(), seekBySeconds()

### Community 55 - "ReadingPosition"
Cohesion: 0.20
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (12): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), ReadingService, OfflineSession (+4 more)

### Community 58 - "ReadingTimeline"
Cohesion: 0.30
Nodes (4): documentWordEnds(), readingTimeline(), ReadingTimeline, ReadingTimelineTest

### Community 60 - "Supertonic adaptif · Tuturium 1.3.17"
Cohesion: 0.33
Nodes (6): Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 62 - "LongPdfImportTest.kt"
Cohesion: 0.27
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 63 - "MediaReadingCaption"
Cohesion: 0.36
Nodes (3): MediaReadingCaption, Cue, MediaReadingCaptionTest

### Community 64 - "Test"
Cohesion: 0.32
Nodes (4): NarrationAudioCache, AudioCue, SynthesizedAudio, offlineWordCues()

### Community 67 - "IndonesianNumbers.kt"
Cohesion: 0.10
Nodes (19): clockWords(), dateWords(), indonesianNumberReplacements(), parseRomanNumber(), romanHeadingReplacement(), romanWords(), spellDigits(), spellInteger() (+11 more)

### Community 68 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 71 - "NarrationPipeline"
Cohesion: 0.18
Nodes (7): excluding(), NarrationPipeline, buildPdfNarrationPlan(), cells(), PdfMargins, PdfMarginSettings, PdfNarrationTest

### Community 74 - ".markDirty"
Cohesion: 0.24
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.16
Nodes (3): AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 82 - "PreparedSpeech"
Cohesion: 0.13
Nodes (8): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), shouldRetrySpeechAtNormalSpeed(), IndonesianNormalizationTest, SpeechControlTest

### Community 83 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 102 - "Updates.kt"
Cohesion: 0.05
Nodes (10): GoogleUpdateRegressionTest, docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging(), Release, UpdateCheckException (+2 more)

## Knowledge Gaps
- **6 isolated node(s):** `DECORATION`, `FOOTER`, `FOOTNOTE`, `HEADER`, `MARGIN` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 434 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingDocument` connect `ReadingDocument` to `Translation`, `PdfNarration.kt`, `Library`, `.optimizedGraphKeepsIndonesianCuesAndPlaysInOrderAtFourTimesSpeed`, `SupertonicBuffer`, `LibraryV2`, `translation.cpp`, `Akselerasi Supertonic 3 di Tuturium`, `ReadingTimePresentation.kt`, `LibraryV2FlowTest`, `ListeningScreens.kt`, `ReaderLayout`, `ReaderPlaybackBar`, `ReadingService`, `ReadingTimeline`, `NarrationPipeline`, `Test`, `PreparedSpeech`, `Updates.kt`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Are the 43 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 43 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DECORATION`, `FOOTER`, `FOOTNOTE` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Translation` be split into smaller, more focused modules?**
  _Cohesion score 0.07581453634085213 - nodes in this community are weakly interconnected._
- **Why does `ReadingService` connect `ReadingService` to `Translation`, `ReadingPace.kt`, `Library`, `ListeningOptions`, `UtteranceAudioLength`, `NarrationPipeline`, `ListeningScreens.kt`, `PdfWordHit`, `LibraryV2`, `PreparedSpeech`, `ReadingDocument`, `PlaybackTest.kt`, `MediaReadingCaption`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.06896551724137931 - nodes in this community are weakly interconnected._