# 🥬 EcoSort AI: The Hyperlocal Waste Guide

[![Kotlin](https://img.shields.io/badge/Kotlin-Modern-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-4CAF50?logo=android)](https://developer.android.com/jetpack/compose)
[![AI](https://img.shields.io/badge/AI-Gemini%202.5%20Flash-00B0FF?logo=google)](https://ai.google.dev/)
[![Map](https://img.shields.io/badge/Map-OpenStreetMap%20%2F%20Leaflet.js-2E6F40?logo=openstreetmap)](https://openstreetmap.org)
[![Database](https://img.shields.io/badge/Database-Firebase%20Firestore%20%2F%20Auth-FFCA28?logo=firebase)](https://firebase.google.com)
[![License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)

EcoSort AI is a sleek, offline-first and cloud-synced hyperlocal waste management assistant that bridges advanced artificial intelligence with community action to make disposal effortless and environmentally impactful. Styled with a premium Light Slate-Green & Charcoal palette, the application helps users point their camera at household trash to get real-time sorting instructions, locate localized specialized recycling centers on a fluid map within a 200km radius, report logs of their recycling actions, and share achievements to a live community feed.

---

## 📱 Detailed Screen Walkthrough

### 1. Splash & Authentication (`auth`)
* **Purpose**: Simple, secure gateway.
* **Features**: High-contrast modern input form with entry fade-in scaling branding animations and single-click mock Google Sign-In supporting rapid guest setups.

### 2. Onboarding Walkthrough (Modal Slideover)
* **Purpose**: Staged tutorial overlay explaining how to use the app.
* **Features**: Staggered slides detailing: Scan & Sort, Bins Locator, and the Community Impact Feed with smooth sliding button controls.

### 3. Home Dashboard (`home`)
* **Purpose**: The central mission control.
* **Features**:
  * **Environmental Impact Metrics**: Visual indicators showcasing calculated CO2 emission offsets (e.g. kg of CO2 saved) and total items sorted with active radial shadows.
  * **Daily Streak Card**: Streak progress meters reflecting daily recycling goals.
  * **Quick-Filters Carousel**: Quick category chips mapping specialized bin types (🥬 Compost, 🔋 E-Waste, 🍷 Glass, ♻️ Blue Bins) which auto-navigates and filters the Bins Finder map.
  * **Quick Scan Action Bar**: Prominent breathing trigger launcher that prompts the Camera scanner.

### 4. Live Scanning Camera (`camera`)
* **Purpose**: Capture the target waste item.
* **Features**:
  * Real CameraX Viewfinder layout with a circular scanning overlay and a pulsating laser-line scanner guide.
  * **Interactive Trash Simulator**: A custom card tray allowing emulator testing. Clicking any sample card (e.g., *Plastic Water Bottle*, *Banana Peel*, *Alkaline Battery*, *Greasy Pizza Box*) simulates a real scan, letting you inspect the AI sorting result sheet with zero physical camera hardware!

### 5. AI Sorting Result Sheet (`result`)
* **Purpose**: Present categorization intelligence returned by Gemini models.
* **Features**:
  * **Classification Header**: Emereld Green (Recycle), Brown (Compost), Dark Grey (Landfill), or Orange (Special Waste) status pills.
  * **Sorting Advice**: Highly parsed bulleted list representing exact disposal instructions.
  * **Environmental Feedback**: Lifecyle summary detailing the CO2 offset impact.
  * **Nearest Bins Suggestions**: Instant recommendation carousel of the closest bins.

### 6. Interactive Bins Finder (`map`)
* **Purpose**: Navigate to physical waste dropoffs.
* **Features**:
  * **Leaflet.js WebView Map**: A fully interactive OpenStreetMap WebView rendering customized marker pins. No paid Google Maps billing or API keys required!
  * **Intelligent Distance Engine**: Queries OpenStreetMap Overpass interpreter in real time, filtering spots within a **1km to 200km radius** using a slider.
  * **Directions routing**: One-click navigation launches native Geo Intents directly in Google Maps.

### 7. Community Social Feed (`community`)
* **Purpose**: Encourage social accountability and community milestones.
* **Features**: Real-time social wall showcasing user posts and accomplishments. Supports real-time like count increments and a sliding comments drawer panel.

### 8. User Account Portal (`account`)
* **Purpose**: Managing progress and credentials.
* **Features**: Unlocked/locked visual achievement badges (Waste Warrior, Rookie, Master, Legend), accumulative points, streak counters, and a secure Gemini API Key manager saving to `SharedPreferences`.

---

## 🛠️ Core Technologies & Architecture

* **Language**: Modern Kotlin (compiled with Gradle)
* **Presentation Layer**: Jetpack Compose & Material 3 Guidelines
* **Architecture**: Model-View-ViewModel (MVVM) with clean state separations
* **Geospatial Processing**: OpenStreetMap Overpass QL API + Leaflet.js
* **Generative AI**: Google Generative AI Android SDK (`gemini-2.5-flash`)
* **Dynamic preference caching**: SharedPreferences key configuration
* **Backend Database**: Firebase SDK (Firestore + Auth)

---

## 🛡️ Preemptive Safety & Offline Guest Safeness

The application is built with world-class defensive programming practices, making it **100% crashproof** and ready to showcase on any device or simulator:

1. **Throwable Catch Shields**: Any class-loading or initialization exceptions caused by missing Google Services or unconfigured Firebase packages are intercepted using general `Throwable` catches in `EcoSortViewModel`. The app immediately falls back to guest offline profile databases.
2. **Nullable GPS location manager**: Wrapping fused location tasks in try-catches ensures the app does not crash if run on an emulator without GPS sensors.
3. **CameraX Viewfinder Isolation**: Isolating the process camera viewfinder future inside thread catch loops guarantees that the app fails silently and lets you test using the **Trash Simulator tray** if camera hardware is unavailable.

---

## 🚀 Getting Started & Setup

### Prerequisites
* **Android Studio** (Koala / Ladybug or newer recommended)
* Android SDK (API 24 or higher supported, target SDK 36)
* JDK 17 / Gradle 8.0+

### Step 1: Clone the Repository
```bash
git clone https://github.com/yourusername/EcoSortAI.git
cd EcoSortAI
```

### Step 2: Open and Compile
1. Launch Android Studio and click **Open Project**, then select the `EcoSortAI` root folder.
2. Allow Gradle sync to complete successfully.
3. Run the Kotlin compiler task or build a debug assembly:
   * **In Android Studio**: Click the green **Run (Play)** button.
   * **In console**:
     ```bash
     .\gradlew.bat compileDebugKotlin
     .\gradlew.bat installDebug
     ```

### Step 3: Configure your Gemini Key
To perform live, real-time AI scans:
1. Obtain an API Key from the [Google AI Studio](https://aistudio.google.com/).
2. Run the application, click on the **Account** tab, paste your key into the **Gemini API Key** field, and click **Save**.
3. Go back to the scanner, capture any waste item, and see live Gemini 2.5 Flash classification!

---

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
