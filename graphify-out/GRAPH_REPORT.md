# Graph Report - tuturium-dot-update  (2026-12-09)

## Corpus Check
- 136 files · ~106,507 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 6, .ttf 5, (none) 2)

## Summary
- 1949 nodes · 4853 edges · 125 communities (59 shown, 66 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 550 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9cbc8653`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- BookCatalogScreen.kt
- TranslationBlock
- ReadingDocument
- NarrationPipeline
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
- ReaderContent
- Tuturium
- Reader.kt
- with
- benchmark-adaptive-supertonic.py
- .write
- DriveArchive
- Benchmark Supertonic 3 · Tuturium 1.3.12
- PdfNarrationPlan
- PdfWordSelection.kt
- CloudAccessException
- Pemrosesan teks untuk narasi Tuturium
- OriginalPdfPages.kt
- ReadingTimePresentation.kt
- isInLibraryFolder
- OfflineVoices.kt
- DocumentImportTest
- DocumentImportTest.kt
- Audit data, stabilitas, dan transisi Tuturium
- MainActivity
- Translation.kt
- .play
- release-notes.md
- check-release.sh
- setup-signing-secrets.sh
- test-playback.sh
- WordSelection
- ListeningScreens.kt
- profile-android.sh
- update-graph.sh
- Akselerasi Supertonic 3 di Tuturium
- nearestPdfWord
- TranslationModel
- GoogleAccountAccess.kt
- NarrationOpus.kt
- LibraryV2
- PdfPageImage
- PlaybackTest.kt
- ReadingService
- SupertonicBuffer
- TranslationDownloadService.kt
- TuturiumSheet
- file
- dispatchers
- MediaReadingCaption
- .play
- BookActions
- NarrationOpus.kt
- PdfContentKind
- README.md
- IndonesianNormalizationTest
- NarrationPipeline
- LibraryV2FlowTest
- Test
- .markDirty
- Translation.kt
- UtteranceProgressListener
- offlineWordCues
- TuturiumAccountScreen.kt
- SettingsScreen.kt
- ReadingDocument
- PlaybackTest.kt
- ListeningOptions
- TranslationModel.kt
- Theme.kt
- isCompatibleCloudAccount
- Book
- pdfHighlightWords
- BookCatalog.kt
- LibraryControlsTest
- formatPlaybackTime
- .bundledLanguageIdentifierAndNativeAbiLoadWithoutModelDownload
- GoogleAccessRegressionTest
- Test
- DocxPagePreview.kt
- Alur kode
- .read
- .mapsRepeatedPdfWordsInReadingOrder
- Writer
- .theSameSpeechPassCanContinueOnTheNextPage
- .translate

## God Nodes (most connected - your core abstractions)
1. `ReadingDocument` - 75 edges
2. `ReadingService` - 65 edges
3. `Section` - 51 edges
4. `ListeningOptions` - 46 edges
5. `ReaderContent()` - 45 edges
6. `Library` - 37 edges
7. `WordSelection` - 33 edges
8. `Book` - 32 edges
9. `LibraryV2()` - 32 edges
10. `PreparedSpeech` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Implementasi 1.3.24` --references--> `NarrationPipeline`  [INFERRED]
  docs/narration-text-processing.md → app/src/main/java/id/tuturium/app/NarrationPipeline.kt
- `Alur kode` --references--> `DocumentImporter`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/DocumentImporter.kt
- `Alur kode` --references--> `PdfMarginStore`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `PdfNarrationPlan`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/PdfNarration.kt
- `Alur kode` --references--> `Library`  [INFERRED]
  AGENTS.md → app/src/main/java/id/tuturium/app/Library.kt

## Import Cycles
- None detected.

## Communities (125 total, 66 thin omitted)

### Community 0 - "BookCatalogScreen.kt"
Cohesion: 0.06
Nodes (3): FileArtwork(), SheetAction(), toggleSelected()

### Community 1 - "TranslationBlock"
Cohesion: 0.23
Nodes (8): WordSelection, splitTranslationText(), TranslatedPage, TranslationBlock, TranslationCursor, translationFilters(), translationProgressPercent(), TranslationSource

### Community 2 - "ReadingDocument"
Cohesion: 0.18
Nodes (3): ReaderFlowTest, ReadingDocument, Section

### Community 3 - "NarrationPipeline"
Cohesion: 0.29
Nodes (4): excluding(), NarrationPipeline, alignPdfHits(), PdfNarrationTest

### Community 5 - "Design System: Tuturium"
Cohesion: 0.20
Nodes (10): Avoid (Anti-patterns), Colors, Design Dials, Design System: Tuturium, Key Effects, Motion, Pattern, Pre-Delivery Checklist (+2 more)

### Community 6 - "translation.cpp"
Cohesion: 0.10
Nodes (14): append_tokens(), bytes(), cancelled(), decode(), fail(), Java_id_tuturium_app_NativeTranslation_cancel(), Java_id_tuturium_app_NativeTranslation_close(), Java_id_tuturium_app_NativeTranslation_epoch() (+6 more)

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
Cohesion: 0.18
Nodes (16): DocumentArt(), durationLabel(), HomeGoogleAvatar(), MetricPair(), ModernDetailHeader(), ModernHome(), ModernNavigation(), ModernProfile() (+8 more)

### Community 14 - "Riset Tuturium"
Cohesion: 0.25
Nodes (8): Aset dan komponen, PDF vertikal dan kecepatan otomatis 1.3.13, Pembaca dan koneksi Drive 1.3.11, Pembanding Android, Perbaikan 1.3.15, Riset Tuturium, Sorotan dan waktu kata 1.3.32, Suara lokal 1.3.8

### Community 15 - "ReaderContent"
Cohesion: 0.13
Nodes (12): Reader(), ReaderContent(), ReaderOptions(), AppearanceChoice(), AppearanceSwitch(), NarrationPauseControl(), ReaderAppearanceSheet(), ReaderAudioSheet() (+4 more)

### Community 16 - "Tuturium"
Cohesion: 0.13
Nodes (8): BookRow(), LibraryScreen(), ModernUpdateMenu(), PasteDialog(), Tuturium(), MenuFrameRate(), TuturiumDialog(), TuturiumMenu()

### Community 17 - "Reader.kt"
Cohesion: 0.10
Nodes (3): ReaderTranslationSheet(), TranslationPageContent(), TranslationProgressBadge()

### Community 18 - "with"
Cohesion: 0.09
Nodes (21): jobs, package, name, on, push, workflow_dispatch, runs-on, steps (+13 more)

### Community 19 - "benchmark-adaptive-supertonic.py"
Cohesion: 0.12
Nodes (10): chunks(), engine(), replay(), run_synthesis(), generate(), score(), word_errors(), latency() (+2 more)

### Community 22 - "DriveArchive"
Cohesion: 0.14
Nodes (4): DriveArchiveTest, DriveArchive, RestoreBook, Bookmark

### Community 23 - "Benchmark Supertonic 3 · Tuturium 1.3.12"
Cohesion: 0.33
Nodes (6): Benchmark Supertonic 3 · Tuturium 1.3.12, Kandidat akselerasi, Pengujian lanjutan di POCO F6, Perbandingan perubahan aplikasi, Regresi dan pengukuran emulator Android 15, Reproduksi

### Community 24 - "PdfNarrationPlan"
Cohesion: 0.26
Nodes (4): PdfContentSpan, PdfNarrationPlan, PdfNarrationStore, Key

### Community 25 - "PdfWordSelection.kt"
Cohesion: 0.15
Nodes (12): closePdfToken(), matchPdfWords(), nearestPdfWord(), ocrPdfWordHits(), PdfHighlightBand, pdfHighlightBands(), pdfKey(), pdfSentenceHighlightHits() (+4 more)

### Community 26 - "CloudAccessException"
Cohesion: 0.19
Nodes (5): DriveAppDataClient, RemoteFile, nextDriveUploadOffset(), CloudAccessException, DriveHttpException

### Community 27 - "Pemrosesan teks untuk narasi Tuturium"
Cohesion: 0.29
Nodes (7): ICU, CLDR, dan Revo Norm, Implementasi 1.3.24, Pemrosesan teks untuk narasi Tuturium, Penerapan pada pembaca offline, Pengujian host, Rujukan pembaca, Verifikasi Android dan pembaruan

### Community 29 - "ReadingTimePresentation.kt"
Cohesion: 0.08
Nodes (18): documentWordEnds(), newReaderPace(), formatPlaybackSpeed(), playbackTimeCaption(), ReaderPlaybackBar(), NarrationPaceSnapshot, PaceProfile, PaceSample (+10 more)

### Community 30 - "isInLibraryFolder"
Cohesion: 0.29
Nodes (5): isInLibraryFolder(), clampPdfOffset(), pdfPanForZoom(), pdfWordOutsideViewport(), ReaderFolderRegressionTest

### Community 31 - "OfflineVoices.kt"
Cohesion: 0.24
Nodes (5): refreshOfflineModels(), ModelFile, OfflineCatalog, OfflineModel, OfflineModelStore

### Community 34 - "Audit data, stabilitas, dan transisi Tuturium"
Cohesion: 0.12
Nodes (13): Audit data, stabilitas, dan transisi Tuturium, Bukti pengujian, Jalur penyimpanan, Risiko tersisa dan alasan tidak mengganti arsitektur, Temuan dan keputusan, Cara mengukur dan kriteria penerimaan, Pola dari produk dan panduan platform, Rujukan audit transisi dan kelancaran Tuturium (+5 more)

### Community 36 - "Translation.kt"
Cohesion: 0.14
Nodes (9): identify(), Progress, read(), source(), TranslationRequest, TranslationUnavailable, Work, write() (+1 more)

### Community 40 - "release-notes.md"
Cohesion: 0.12
Nodes (16): Tuturium 1.3.17, Tuturium 1.3.18, Tuturium 1.3.19, Tuturium 1.3.20, Tuturium 1.3.21, Tuturium 1.3.22, Tuturium 1.3.23, Tuturium 1.3.24 (+8 more)

### Community 45 - "WordSelection"
Cohesion: 0.27
Nodes (6): buildReaderLayout(), ReaderLayout, ReaderRow, Pass, selectSpokenWord(), ReaderWordSelectionTest

### Community 46 - "ListeningScreens.kt"
Cohesion: 0.11
Nodes (28): IndonesianVoiceAvatar(), ListeningSettingsV2(), OfflineModelCard(), SkipOptionsSheet(), SpeedControlSheet(), SwitchRow(), VerticalSpeedSlider(), VoiceDetailPanel() (+20 more)

### Community 49 - "Akselerasi Supertonic 3 di Tuturium"
Cohesion: 0.18
Nodes (11): Akselerasi Supertonic 3 di Tuturium, Benchmark host x86-64, Graf ONNX CPU, Implementasi, LiteRT dan XNNPACK, Paralelisme dan pengaturan thread, Pengukuran POCO F6, Pengukuran satu langkah estimator LiteRT/XNNPACK (+3 more)

### Community 51 - "TranslationModel"
Cohesion: 0.26
Nodes (3): TranslationDownload, TranslationModel, Transfer

### Community 52 - "GoogleAccountAccess.kt"
Cohesion: 0.22
Nodes (3): driveAuthorization(), googleAccessMessage(), isAccountReauthFailure()

### Community 53 - "NarrationOpus.kt"
Cohesion: 0.16
Nodes (6): amplifyNarration(), NarrationAudioCache, narrationGain(), AudioCue, SynthesizedAudio, NarrationAudioTest

### Community 54 - "LibraryV2"
Cohesion: 0.37
Nodes (4): FolderStore, FolderEditorV2(), LibraryV2(), ModernLibrary()

### Community 55 - "PdfPageImage"
Cohesion: 0.20
Nodes (6): OriginalPdfPages(), PdfPageImage(), PdfPageIndicator(), PdfPageSession, PdfTranslationOverlay(), PdfZoomAnchor

### Community 57 - "ReadingService"
Cohesion: 0.06
Nodes (13): narrationBoostMb(), OfflineVoice, availableVoices(), choice(), indonesianCandidates(), offlineVoices(), Playback, ReadingService (+5 more)

### Community 58 - "SupertonicBuffer"
Cohesion: 0.22
Nodes (4): SupertonicBuffer, findReaderMatches(), ReaderMatch, ContinuousReadingTest

### Community 60 - "TuturiumSheet"
Cohesion: 0.35
Nodes (8): ReaderMenuAction(), ReaderMenuSheet(), ReaderMenuToggle(), ReaderNotesSheet(), ReaderQueueSheet(), ReaderTimerSheet(), ReaderVoiceSheet(), TuturiumSheet()

### Community 62 - "dispatchers"
Cohesion: 0.29
Nodes (4): humanSize(), LocalStorage, StorageInspector, StorageV2()

### Community 63 - "MediaReadingCaption"
Cohesion: 0.18
Nodes (4): MediaReadingCaption, Cue, PreparedSpeech, MediaReadingCaptionTest

### Community 64 - ".play"
Cohesion: 0.19
Nodes (5): OfflineVoiceRuntimeTest, OfflineAudio, Clip, OfflinePass, synthesisRanges()

### Community 67 - "NarrationOpus.kt"
Cohesion: 0.19
Nodes (3): encodeNarrationOpus(), NarrationResampler, synthesisThreadCount()

### Community 68 - "PdfContentKind"
Cohesion: 0.29
Nodes (7): PdfContentKind, DECORATION, FOOTER, FOOTNOTE, HEADER, MARGIN, TABLE

### Community 69 - "README.md"
Cohesion: 0.14
Nodes (8): Alur narasi Tuturium 1.3.19, Benchmark, Alternatif yang dipertimbangkan, Antrean dan cache, Metode, Reproduksi, Supertonic adaptif · Tuturium 1.3.17, Verifikasi Android 15

### Community 71 - "NarrationPipeline"
Cohesion: 0.20
Nodes (8): MarginOverlay(), PdfMarginSheet(), buildPdfNarrationPlan(), cells(), layoutLines(), PdfLine, PdfMargins, PdfMarginSettings

### Community 74 - ".markDirty"
Cohesion: 0.29
Nodes (3): TuturiumCloud, DriveConsentRequired, TuturiumCloudState

### Community 75 - "Translation.kt"
Cohesion: 0.12
Nodes (4): GoogleUpdateRegressionTest, Release, UpdateCheckException, Updates

### Community 78 - "TuturiumAccountScreen.kt"
Cohesion: 0.11
Nodes (4): isReadComplete(), AccountDetailRow(), GoogleAvatar(), TuturiumAccountScreen()

### Community 79 - "SettingsScreen.kt"
Cohesion: 0.35
Nodes (7): rate(), SettingCard(), SettingsScreen(), UpdateScreen(), VersionBlock(), VoiceOption(), VoiceSlider()

### Community 82 - "ListeningOptions"
Cohesion: 0.20
Nodes (7): forPass(), ListeningOptions, prepareSpeech(), rampedSpeed(), safePreparedSpeech(), shouldRetrySpeechAtNormalSpeed(), SpeechControlTest

### Community 86 - "Book"
Cohesion: 0.19
Nodes (10): Book, sortBooks(), BookProgressLabel(), bookRows(), PinnedBookTitle(), readingTimeline(), estimatedReadingSpeed(), hasPosition() (+2 more)

### Community 88 - "BookCatalog.kt"
Cohesion: 0.07
Nodes (40): accepts(), BookCatalogEntry, BookCatalogPage, BookCatalogSection, bookEntry(), BookFileFormat, DOCX, EPUB (+32 more)

### Community 90 - "formatPlaybackTime"
Cohesion: 0.31
Nodes (4): matchesLibraryFilter(), readerCenterDelta(), formatPlaybackTime(), ReaderReturnRegressionTest

### Community 93 - "Test"
Cohesion: 0.38
Nodes (3): modelContentRangeMatches(), strongModelEtag(), TranslationDownloadProtocolTest

### Community 102 - "DocxPagePreview.kt"
Cohesion: 0.15
Nodes (5): docxPageForPosition(), DocxPageIndex, DocxPagePreview, DocxPagePreviews, translationPaging()

### Community 112 - "Alur kode"
Cohesion: 0.33
Nodes (5): Alur kode, Graphify, Mengerjakan perubahan, Rilis, Tuturium

## Knowledge Gaps
- **15 isolated node(s):** `GUTENBERG`, `STANDARD`, `EPUB`, `PDF`, `DOCX` (+10 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 476 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **66 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReadingService` connect `ReadingService` to `.play`, `TranslationBlock`, `ReadingDocument`, `NarrationPipeline`, `ListeningScreens.kt`, `Alur kode`, `ReadingDocument`, `ListeningOptions`, `PlaybackTest.kt`, `Book`, `ReadingTimePresentation.kt`, `MediaReadingCaption`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `ReadingDocument` (e.g. with `.exportsAndRestoresBooksAndBookmarks()` and `.invalidLaterBookDoesNotRestoreEarlierBookOrApplyDeletion()`) actually correct?**
  _`ReadingDocument` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `GUTENBERG`, `STANDARD`, `EPUB` to the rest of the system?**
  _15 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `BookCatalogScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06201550387596899 - nodes in this community are weakly interconnected._
- **Why does `Alur kode` connect `Alur kode` to `NarrationPipeline`, `Library`, `DocumentImporter.kt`, `Translation.kt`, `.read`, `PdfNarrationPlan`, `ReadingService`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `ReadingService` (e.g. with `Alur kode` and `narrationBoostMb()`) actually correct?**
  _`ReadingService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Library` be split into smaller, more focused modules?**
  _Cohesion score 0.13368983957219252 - nodes in this community are weakly interconnected._