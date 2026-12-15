<div align="center">

# FormSaathi

### *Government Forms Made Simple. In Your Language.*

[![Platform](https://img.shields.io/badge/Platform-Android-0D9488?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-0D2447?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Design](https://img.shields.io/badge/UI-Material%20Design%203-0D9488?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![OCR](https://img.shields.io/badge/OCR-ML%20Kit%20Bundled%20Offline-0D2447?style=for-the-badge)](https://developers.google.com/ml-kit/vision/text-recognition)
[![Languages](https://img.shields.io/badge/Languages-English%20%7C%20%E0%B0%A4%E0%B1%86%E0%B0%B2%E0%B1%81%E0%B0%97%E0%B1%81%20%7C%20%E0%A4%B9%E0%A4%BF%E0%A4%A8%E0%A5%8D%E0%A4%A6%E0%A5%80-0D9488?style=for-the-badge)](#multilingual-accessibility)
[![MinSDK](https://img.shields.io/badge/Min%20SDK-24%20%7C%20Target%2036-1E3A66?style=for-the-badge)](#tech-stack)

**An offline-first native Android accessibility assistant that scans printed government forms on-device, explains every field in plain Telugu, English, and Hindi with spoken voice guidance, flags unknown lines safely, and validates required supporting documents before submission.**

</div>

---

## Why FormSaathi?

Millions of citizens struggle with dense, English-printed government forms (such as **Income Certificate** applications) at Revenue, Tehsildar, MeeSeva, or Sachivalayam counters. A single misunderstanding—writing monthly salary instead of 12-month family income, skipping a supporting enclosure, or misreading an unfamiliar field—can lead to application rejection and wasted trips.

**FormSaathi solves this offline, privately, and directly on the citizen's phone:**
- **Zero Cloud Dependency for Core Flow** — OCR, knowledge base lookup, rule-based document validation, and DataStore progress persistence all run locally.
- **Privacy by Design** — Aadhaar numbers, addresses, and scanned form images never leave the device (`allowBackup="false"`, excluded from cloud/device backup, and temporary scan cache purged automatically).
- **Honest AI & Rule Transparency** — Never invents official rules or guesses unknown fields; separates **Verified Official Rules** (with authority, portal URL, and verification date) from **Provisional Demo Rules**.

---

## End-to-End Citizen Workflow

```mermaid
flowchart LR
    A["1. Welcome &<br/>Language Select<br/>(EN • తెలుగు • हिन्दी)"] --> B["2. Home Dashboard<br/>Scan Form / Resume /<br/>Supported Forms"]
    B --> C["3. Document Scanner<br/>Camera • Photo Picker •<br/>Built-in Sample Forms"]
    C --> D["4. On-Device OCR<br/>ImagePreprocessor +<br/>Bundled ML Kit Latin v2"]
    D --> E["5. OCR Review<br/>Editable Fields • Confidence<br/>Unknown & Unsupported Alerts"]
    E --> F["6. Field Guide & Voice<br/>Plain Explanations • Examples<br/>Tips • Offline TTS Controls"]
    F --> G["7. Document Checklist<br/>Authority Profile Switcher •<br/>Rule Validation & Warnings"]
    G --> H["8. Readiness Report<br/>Score Gauge • Quick-Fix Jumps<br/>Voice Summary • Share Sheet"]

    style A fill:#0D2447,stroke:#0D9488,color:#FFFFFF
    style C fill:#E6EEF8,stroke:#0D2447,color:#0D2447
    style D fill:#D9F3EE,stroke:#0D9488,color:#064E47
    style E fill:#FEF3C7,stroke:#B45309,color:#78350F
    style H fill:#0D9488,stroke:#0D2447,color:#FFFFFF
```

---

## System Architecture

FormSaathi follows a clean **MVVM + Layered Domain Architecture** in Kotlin and Jetpack Compose:

```mermaid
flowchart TB
    subgraph UI["Jetpack Compose UI Layer (Material 3)"]
        S1["WelcomeScreen & HomeScreen"]
        S2["ScannerScreen & OcrReviewScreen"]
        S3["FieldGuideScreen & VoiceAssistantControlCard"]
        S4["ChecklistScreen & ReadinessReportScreen"]
        NAV["FormSaathiApp (Navigation Compose)"]
        STR["LocalizedStringsProvider (EN / TE / HI)"]
    end

    subgraph VM["State Management"]
        FVM["FormSaathiViewModel<br/>(StateFlow&lt;FormSaathiUiState&gt;)"]
    end

    subgraph ENGINE["Offline Engines & Domain Logic"]
        PREP["ImagePreprocessor<br/>(Grayscale + Contrast Stretch)"]
        OCR["MlKitOcrEngine : OcrEngine<br/>(Bundled text-recognition:16.0.1)"]
        PARSER["FormParser<br/>(Alias Matching + Unknown Line Guard)"]
        VAL["DocumentValidator<br/>(Authority Rules + Readiness Score)"]
        TTS["VoiceAssistantManager<br/>(Android TextToSpeech + Pack Check)"]
    end

    subgraph DATA["Local Data & Persistence (Zero Network)"]
        KB["KnowledgeBaseRepository<br/>(assets/knowledge_base.json)"]
        PREFS["LocalPreferencesRepository<br/>(Jetpack DataStore Preferences)"]
        SAMP["SampleDocumentGenerator<br/>(High-DPI Bitmap Renderer)"]
        BML["BitmapLoader<br/>(EXIF Rotation + Cache Purge)"]
    end

    UI --> NAV --> FVM
    STR -.-> UI
    FVM --> PREP --> OCR --> PARSER
    FVM --> VAL
    FVM --> TTS
    FVM --> KB
    FVM --> PREFS
    FVM --> SAMP
    FVM --> BML
```

---

## OCR Processing & Decision Pipeline

FormSaathi **never hardcodes fake OCR outputs**. Even the built-in demonstration forms are rendered into high-resolution Bitmaps by `SampleDocumentGenerator` and processed pixel-by-pixel by `MlKitOcrEngine`.

```mermaid
flowchart TD
    IN["Input Image<br/>(Camera / Photo Picker / Sample Bitmap)"] --> CHK{"Resolution >= 160x160?"}
    CHK -- No --> ERR["OcrOutcome.Error<br/>Ask for clearer photo"]
    CHK -- Yes --> PRE["ImagePreprocessor.prepareForOcr()<br/>Scale &ge; 900px + Grayscale + 1.25x Contrast"]
    PRE --> MLK["ML Kit TextRecognition<br/>(text-recognition-bundled-common:17.0.0)"]
    MLK --> EMPTY{"Any text lines<br/>extracted?"}
    EMPTY -- No --> E2["OcrOutcome.Error (Empty)<br/>Lighting & framing guidance"]
    EMPTY -- Yes --> SCORE["FormParser.parse()<br/>Score keywords + normalized field aliases"]
    SCORE --> MATCH{"Score >= 6 &<br/>Supported Form?"}
    MATCH -- No --> UNSUP["OcrOutcome.UnsupportedForm<br/>Show detected header + raw OCR text<br/>Offer Scan Another or Manual Guide"]
    MATCH -- Yes --> SPLIT["Extract Known Fields + Confidence<br/>Preserve Unknown Lines Separately"]
    SPLIT --> REV["OcrOutcome.SupportedMatch<br/>Editable Fields + Unknown Field Warnings"]

    style UNSUP fill:#FEF3C7,stroke:#B45309,color:#78350F
    style ERR fill:#FEE2E2,stroke:#B91C1C,color:#7F1D1D
    style REV fill:#D1FAE5,stroke:#047857,color:#064E3B
```

### Handling Unknown Fields & Unsupported Forms
1. **Unsupported Documents** *(e.g., Store Receipt, Electricity Bill, Caste/Residence Forms)*:
   - Caught when `FormParser` finds insufficient form-signature matches.
   - Displays the actual extracted header, full raw OCR text, and clear guidance without pretending the document is supported.
2. **Unknown Fields on Supported Forms** *(e.g., `Mandal Revenue Inspector Code: MRI-SURYAPET-08` or blank `Ward Officer Remarks _____`)*:
   - Never silently dropped and **never guessed**.
   - Surfaced in a dedicated amber **Unrecognized Lines / Unknown Fields** section advising the citizen to verify with the counter clerk.

---

## Multilingual Accessibility

Every screen, badge, validation rule, field explanation, example, tip, and voice script is localized across three languages:

| Language | Script | UI & Knowledge Base | Offline Voice (TTS) Behavior |
| :--- | :--- | :--- | :--- |
| **English** | Latin | Full (`LocalizedStringsProvider` + JSON) | `en-IN` via Android `TextToSpeech` |
| **Telugu** | తెలుగు | Full (`LocalizedStringsProvider` + JSON) | `te-IN` checked via `isLanguageAvailable()`; blocks garbled fallback & offers system Voice Pack installer if missing |
| **Hindi** | हिन्दी | Full (`LocalizedStringsProvider` + JSON) | `hi-IN` checked via `isLanguageAvailable()`; blocks garbled fallback & offers system Voice Pack installer if missing |

### Voice Playback Controls (`VoiceAssistantManager`)
- **Play / Stop Toggle** with live animated speaking indicator.
- **Adjustable Speech Speed**: `0.75x Slow`, `1.0x Normal`, `1.15x Fast` (persisted in DataStore).
- **Missing Voice Data Detection**: Proactively checks `ENGLISH`, `TELUGU`, and `HINDI` on TTS engine initialization and provides an **Install Voice Pack** action (`TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA`) if a language pack is absent on the device.

---

## Audited Knowledge Base & Authority Profiles

Requirements in `app/src/main/assets/knowledge_base.json` are configurable by issuing authority and explicitly distinguish **Verified Official Rules** from **Provisional Demo Rules**:

| Authority Profile | Portal Reference | Last Verified | Key Rule Behavior |
| :--- | :--- | :--- | :--- |
| **Telangana Revenue (MeeSeva)** | `ts.meeseva.telangana.gov.in` | `2026-12-01` | Application Form, Identity Proof, Address Proof & Ration/Food Security Card evaluated as baseline mandatory |
| **Andhra Pradesh (Sachivalayam)** | `gramasachivalayam.ap.gov.in` | `2026-12-01` | Rice Card / Household mapping prioritized alongside Identity & Address Proof |
| **General State Revenue / Tehsildar** | `services.india.gov.in` | `2026-12-01` | Ration Card mandatory if entered; otherwise recommended alongside Address Proof |

### Rule Transparency in `DocumentValidator`
- **Verified Rules (`verificationStatus: "verified"`)**: Carry `issuingAuthority`, `sourceUrl`, and `lastVerifiedDate` in `knowledge_base.json` and render a **Verified Official Rule** badge in `ChecklistScreen`.
- **Provisional Demo Rules (`verificationStatus: "provisional_demo"`)**: Conditional heuristics (such as **Supporting Income Proof** when occupation mentions salaried/business, or **Student Bonafide / Fee Receipt** when purpose mentions scholarship) are clearly labeled **Provisional Demo Rule** so citizens confirm local counter variations.
- **Unsupported Forms**: `caste_certificate` and `residence_certificate` are explicitly marked `"supported": false` in both the catalog and UI.

---

## Offline Telugu OCR Integration Strategy

> **Current OCR Scope**: `MlKitOcrEngine` uses `com.google.mlkit:text-recognition:16.0.1` (`text-recognition-bundled-common:17.0.0`), which runs **100% offline** for **printed Latin/English script forms** (including Indian government forms printed in English). Printed Telugu and Devanagari script recognition is not included in ML Kit v2.

To support **printed Telugu-script forms offline** without compromising privacy or adding cloud dependencies, `MlKitOcrEngine.kt` defines `OcrCapabilities` and `SupportedOcrScript` as the extension point for a two-engine router:

```mermaid
flowchart LR
    BMP["Preprocessed Form Bitmap"] --> ROUTER{"MultiScriptOcrRouter<br/>(Script Selection / Detector)"}
    ROUTER -- "English / Latin Form" --> MLKIT["MlKitOcrEngine<br/>(Active: Bundled Latin v2)"]
    ROUTER -- "Telugu Printed Form<br/>(Planned Strategy)" --> TEL["IndicOcrEngine<br/>(Bundled tel.traineddata /<br/>On-Device LiteRT Telugu Model)"]
    MLKIT --> PARSE["FormParser<br/>(ocrAliases + ocrAliasesTe)"]
    TEL --> PARSE

    style MLKIT fill:#D1FAE5,stroke:#047857,color:#064E3B
    style TEL fill:#E6EEF8,stroke:#0D2447,color:#0D2447
```

---

## Privacy & Security Architecture

| Safeguard | Implementation |
| :--- | :--- |
| **On-Device Processing** | Zero Retrofit, OkHttp, Firebase, or Gemini network calls in the form-assistance pipeline. |
| **Cloud Backup Opt-Out** | `android:allowBackup="false"` in `AndroidManifest.xml` plus `<exclude>` rules in `backup_rules.xml` & `data_extraction_rules.xml` covering `sharedpref`, `datastore/`, and `forms/`. |
| **Zero Storage Permissions** | Gallery selection uses the zero-permission **Android Photo Picker** (`ActivityResultContracts.PickVisualMedia`), compliant with Google Play policy. |
| **Least-Privilege Camera** | `CAMERA` permission is requested at runtime only when tapping **Take Photo**, with graceful fallback to gallery/sample scans if denied. |
| **Temporary File Hygiene** | `BitmapLoader.cleanupScanCache()` deletes temporary camera files from `cacheDir/scans/` on app startup and immediately after decoding. |
| **No PII Logging** | Sensitive values (Aadhaar numbers, family income, addresses, raw OCR text) are never written to Android `Log`. |

---

## Project Structure

```text
app/src/main/
├── assets/
│   └── knowledge_base.json              # Audited multilingual schema, authority profiles & document rules
├── java/com/example/
│   ├── MainActivity.kt                  # Edge-to-edge host activity
│   ├── data/
│   │   ├── KnowledgeBaseRepository.kt   # Moshi-powered asset loader
│   │   ├── LocalPreferencesRepository.kt# DataStore persistence (language, rate, authority, progress)
│   │   └── SampleDocumentGenerator.kt   # High-DPI sample Income Certificate & Receipt Bitmap generator
│   ├── domain/
│   │   └── DocumentValidator.kt         # Rule-based checklist evaluator & ReadinessReport generator
│   ├── model/
│   │   ├── AppLanguage.kt               # EN / TE / HI enum & TTS Locales
│   │   ├── KnowledgeModels.kt           # AuthorityProfile, FormTemplate, RequiredDocumentRule
│   │   └── ScanModels.kt                # OcrOutcome, DetectedField, UnknownField, ReadinessReport
│   ├── ocr/
│   │   ├── BitmapLoader.kt              # EXIF-aware URI decoder & scan cache cleanup
│   │   ├── FormParser.kt                # Alias matcher, multiline parser & unknown-field isolator
│   │   ├── ImagePreprocessor.kt         # Resolution guard, scaling & grayscale contrast stretch
│   │   └── MlKitOcrEngine.kt            # Bundled ML Kit TextRecognition + OcrCapabilities
│   ├── ui/
│   │   ├── FormSaathiApp.kt             # Navigation Compose graph across all screens
│   │   ├── components/FormSaathiComponents.kt # TopBar offline pill, Stepper, VoiceAssistantControlCard
│   │   ├── screens/                     # Welcome, Home, Scanner, OcrReview, FieldGuide, Checklist, ReadinessReport
│   │   ├── strings/LocalizedUiStrings.kt# Complete EN / TE / HI UI localization
│   │   └── theme/                       # Deep Navy, Clean White & Teal M3 theme + bundled fonts
│   ├── viewmodel/FormSaathiViewModel.kt # StateFlow orchestration across OCR, voice, rules & persistence
│   └── voice/VoiceAssistantManager.kt   # Android TextToSpeech wrapper + missing voice-pack detection
└── test/java/com/example/
    ├── ExampleUnitTest.kt
    ├── ExampleRobolectricTest.kt        # App resource smoke test
    ├── FormParserAndValidatorTest.kt    # OCR parsing, confidence, unknown/unsupported & rule tests
    └── KnowledgeBaseAndStorageTest.kt   # JSON schema, DataStore, ImagePreprocessor & sample generator tests
```

---

## Tech Stack

- **UI**: Kotlin, Jetpack Compose, Material Design 3, Navigation Compose, Edge-to-Edge (`WindowInsets.safeDrawing`)
- **Typography**: Locally bundled `Plus Jakarta Sans` & `Inter` (`res/font/`) with system fallback for Telugu & Devanagari scripts
- **Offline OCR**: `com.google.mlkit:text-recognition:16.0.1` (`text-recognition-bundled-common:17.0.0`)
- **Voice**: Native `android.speech.tts.TextToSpeech`
- **Local Storage**: Jetpack DataStore Preferences + Moshi (`1.15.2` with KSP codegen)
- **Testing**: JUnit 4, Kotlin Coroutines Test, Robolectric (`4.16.1`)

---

## Building & Running Tests

### Compile Debug APK
```bash
./gradlew :app:assembleDebug
```

### Run Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Verification Scope
- Verified via Gradle compilation (`compile_applet` / `:app:assembleDebug`) and 9 passing local JVM/Robolectric tests (`ExampleUnitTest`, `ExampleRobolectricTest`, `FormParserAndValidatorTest`, `KnowledgeBaseAndStorageTest`).
- Physical-device / emulator testing (live camera capture, airplane-mode native ML Kit inference, and hardware TTS audio playback) should be executed on an Android device or emulator with Play Services / TTS voice packs installed.
