<div align="center">

# 🏛️ Safeer-e-Mohalla (سفیرِ محلہ)
### *Empowering Local Artisans & Preserving Pakistani Cultural Heritage with Multi-Agent AI*

[![Android](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%201.9%2B-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%26%20Material%203-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://developer.android.com/jetpack/compose)
[![AI Engine](https://img.shields.io/badge/AI%20Engine-Groq%20Llama%203.3%2070B%20%2F%20Gemini-FF6F00?style=for-the-badge&logo=google&logoColor=white)](https://console.groq.com)
[![Localization](https://img.shields.io/badge/Language-Bilingual%20(English%20%26%20Urdu%20RTL)-006699?style=for-the-badge)](https://developer.android.com/guide/topics/resources/multilingual-support)

---

**Safeer-e-Mohalla** ("Ambassador of the Neighborhood") is a civic-tech native Android application designed to document, preserve, and escalate local Pakistani culture, traditional crafts, and oral heritage at the Union Council level using a Multi-Agent AI system.

</div>

---

## 📌 Executive Summary & Problem Statement

Across Pakistan's historical Union Councils (such as Lahore, Multan, Chiniot, and Peshawar), master artisans—from truck art painters and Chinioti wood sculptors to Multani blue potters and Phulkari embroiderers—possess generations of unwritten oral history, symbolic craftsmanship, and cultural memory.

Without digital preservation, this intangible cultural heritage risks disappearing. **Safeer-e-Mohalla** solves this challenge by:
1. **Engaging Artisans Daily**: Providing tailored, AI-generated daily prompts in English and Urdu to capture authentic artisan memories and techniques.
2. **Empowering Local Government**: Allowing Union Council officers to verify citizens, manage heritage registries, and view automated weekly AI reports.
3. **Escalating National Treasures**: Employing a two-pass AI Agent architecture that analyzes local stories and automatically recommends high-value oral histories for national archives and public media (e.g., Pakistan Television - PTV).

---

## ✨ Key Features

| Feature | Description |
| :--- | :--- |
| **🎨 Artisan Documentation Hub** | Daily AI-curated prompts customized for specific professions (Truck Art, Woodworking, Pottery, Embroidery, Painting). |
| **🤖 Dual-Agent AI Pipeline** | **Agent 1** analyzes submissions, extracts cultural tags, and critiques heritage impact. **Agent 2** recommends national escalation candidates with justifications. |
| **🛡️ Citizen Verification Guard** | CNIC photo verification workflow for Union Council administrators ensuring authenticity before awarding gamification rewards. |
| **🏆 Gamification & XP System** | Verified citizens earn XP, level up ("Heritage Trainee" ➔ "Master Preservationist" ➔ "Grand Heritage Artisan"), and receive community ratings. |
| **🏛️ Union Council Dashboard** | Government management portal for citizen verification, Union Council boundary tracking, and AI weekly report generation. |
| **📲 Direct WhatsApp Integration** | Instant sharing of compiled AI cultural summaries directly to government heritage officers via WhatsApp. |
| **🌐 Native Urdu & RTL Support** | Full bilingual support (English & Urdu) featuring real-time Right-to-Left (RTL) layout switching in Jetpack Compose. |
| **🔌 Zero-Friction Demo Mode** | Built-in local fallback AI generators and seed data mechanism for seamless offline evaluation during hackathon demos. |

---

## 🧠 Multi-Agent AI Architecture

The application uses an advanced **2-Pass Multi-Agent LLM Pipeline** powered by `llama-3.3-70b-versatile` (Groq API) with Google Gemini compatibility:

```mermaid
graph TD
    A[Citizen Submission] --> B[Room Local Database]
    B --> C[Government Weekly AI Trigger]
    
    subgraph Multi-Agent AI Pipeline
        C --> D[Agent 1: Cultural Story Analyst]
        D -->|Extract Tags & Critique Impact| E[Story Analysis Output]
        E -->|Preserve Verbatim Text| F[Agent 2: National Archive Escalation Officer]
        F -->|Evaluate Historical Significance| G[Escalation Recommendations]
    end
    
    G --> H[Weekly Cultural Heritage Report]
    H --> I[Union Council Officer View]
    H --> J[WhatsApp Export to Cultural Ministry / PTV]
```

### 1. Task Generation Engine
Dynamically generates custom documentation prompts avoiding repetitive topics by maintaining a history of previous user task headings.

### 2. Agent 1: Cultural Story Analyst
- Preserves original user submitted text **100% verbatim**.
- Extracts 3–5 contextual heritage tags (e.g., `#TruckArt`, `#ChiniotWoodcraft`, `#Kashikari`).
- Generates a cultural impact critique highlighting oral preservation value.

### 3. Agent 2: National Archive Escalation Officer
- Evaluates analyzed stories against national archival standards.
- Recommends whether a story should be forwarded to **PTV (Pakistan Television)** or the **National Digital Cultural Archive**.
- Provides a detailed 1-paragraph justification for each recommendation.

---

## 🛠️ Technology Stack

- **UI Framework**: Native Android with [Jetpack Compose](https://developer.android.com/jetpack/compose) & Material 3
- **Programming Language**: [Kotlin 1.9+](https://kotlinlang.org/) (Coroutines & StateFlow)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern + Clean Architecture
- **Local Persistence**: [Room Database](https://developer.android.com/training/data-storage/room) (SQLite ORM) with KSP
- **Key-Value Storage**: Jetpack DataStore Preferences
- **Networking & API**: OkHttp 3, Retrofit, Moshi JSON Serialization
- **AI & LLM Integration**: Groq API (`llama-3.3-70b-versatile`) with structured JSON schema outputs + Firebase AI SDK support
- **Testing**: Roborazzi (Screenshot testing), JUnit4, Robolectric

---

## 📂 Project Structure

```
safeer-e-mohalla/
├── app/
│   ├── src/main/java/com/example/
│   │   ├── MainActivity.kt                 # Main Activity Host
│   │   ├── data/
│   │   │   ├── local/                      # Room Database (DAOs, Entities, AppDatabase)
│   │   │   │   ├── AreaDao.kt
│   │   │   │   ├── ReportDao.kt
│   │   │   │   ├── SubmissionDao.kt
│   │   │   │   ├── TaskDao.kt
│   │   │   │   ├── UserDao.kt
│   │   │   │   └── PreferencesManager.kt   # DataStore for Theme & Language settings
│   │   │   ├── model/                      # Domain Entities & Moshi JSON Models
│   │   │   │   └── Entities.kt             # User, Area, Task, Submission, Report, StoryAnalysis
│   │   │   ├── remote/                     # Groq LLM API Client & Multi-Agent Prompts
│   │   │   │   └── GroqApiClient.kt
│   │   │   └── repository/                 # MohallaRepository (Single source of truth)
│   │   │       └── MohallaRepository.kt
│   │   └── ui/
│   │       ├── navigation/                 # AppNavigation & Routes
│   │       │   └── AppNavigation.kt
│   │       ├── screens/                    # Jetpack Compose Screens
│   │       │   ├── CitizenHomeScreen.kt    # Citizen Daily Task & Submission Screen
│   │       │   ├── CitizenSetupScreen.kt   # Citizen Registration & CNIC Upload
│   │       │   ├── EntryScreen.kt          # Role Selection & Demo Quick-Login
│   │       │   ├── GovernmentDashboardScreen.kt # Union Council Admin Portal & AI Reports
│   │       │   └── SettingsScreen.kt       # Theme, Language, WhatsApp & Reset
│   │       ├── theme/                      # Material 3 Color, Type, and Theme Specs
│   │       └── viewmodel/                  # MainViewModel, CitizenViewModel, GovernmentViewModel
│   ├── build.gradle.kts                    # App-level Dependencies & Secrets Gradle Config
├── build.gradle.kts                        # Root Gradle Build Configuration
├── settings.gradle.kts                     # Project Settings & Repositories
└── metadata.json                           # Hackathon Project Metadata
```

---

## 🚀 How to Run & Build

### Prerequisites

- **Android Studio**: Ladybug (2024.2.1) or newer recommended.
- **JDK**: Version 11 or higher.
- **Android SDK**: API Level 36 (minSdk API 24 - Android 7.0+).

### Steps

1. **Environment Setup**:
   Create a `.env` file in the `safeer-e-mohalla/` directory (refer to `.env.example`):
   ```env
   GROQ_API_KEY=your_groq_api_key_here
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
   *Note: If no API key is set, the app defaults to built-in local fallback generators for smooth testing.*

2. **Open in Android Studio**:
   Select **Open** and choose the `safeer-e-mohalla` directory.

3. **Build & Run**:
   Run on an emulator or physical device.

---

## 🧪 Hackathon Demonstration Guide

Safeer-e-Mohalla includes an automated **Demo Data Seeding** mechanism to make evaluation fast and effortless:

1. **Launch App**: Open the app to land on the `EntryScreen`.
2. **Quick Login**: Click **"Seed & Quick Login (Demo)"** under Citizen or Government roles.
3. **Pre-Loaded Profiles**: Includes 5 authentic artisan profiles:
   - 🚚 **Ustadh Rashid Khan** *(Truck Art Master)*
   - 🪵 **Mian Ahmad** *(Chinioti Wood Carver)*
   - 🏺 **Shahid Multani** *(Kashikari Blue Potter)*
   - 🧵 **Bano Begum** *(Phulkari Embroidery Artisan)*
   - 🎨 **Zubair** *(Mughal Miniature Painter)*
4. **Try Citizen Portal**: Submit a new story prompt, earn XP, and view level updates.
5. **Switch to Government Portal**: Approve pending citizen verifications, view Union Council UC-12 area radius, and click **"Run Weekly AI Analysis"** to experience the 2-Pass Multi-Agent pipeline in real-time.
6. **Share Report**: Click **"Share Report via WhatsApp"** to preview officer dispatch capabilities.

---

## 🔒 Security & Privacy Notice

> [!IMPORTANT]
> **PII Protection**: Citizen CNIC numbers and photo URI identifiers are classified as sensitive Personally Identifiable Information (PII). In this client project, CNIC photos are kept local to device storage (`Room`). For production deployment, all PII must be encrypted at rest using Android KeyStore and processed via secure serverless proxies.

---

## 👥 Team & Acknowledgments

Developed by **Random Access Memories** for the **Google AI Seekho Hackathon / GDG Hackathon**.

<div align="center">
  <sub>Built with ❤️ for Pakistan's Cultural Heritage Preservation</sub>
</div>
