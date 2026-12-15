# 💱 CurrencyConverterApp — Android Currency Converter & Community Chat

![Android](https://img.shields.io/badge/Android-Min%20SDK%2023%20%7C%20Target%20SDK%2036-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-ED8B00?logo=openjdk&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20Firestore-FFCA28?logo=firebase&logoColor=black)
![Material Design](https://img.shields.io/badge/Material%20Design-3-757575?logo=materialdesign&logoColor=white)

An Android mobile application built in **Java** that combines **real-time currency conversion across 160+ world currencies** (with offline rate caching), **Firebase Authentication**, a **personal profile with Cloud Firestore conversion history**, and a **real-time community chat pool**.

---

## Features

- **Real-Time Currency Conversion:** Converts across 160+ ISO currency codes using the [ExchangeRate-API](https://open.er-api.com/) (`open.er-api.com/v6/latest/{currency}`) with one-tap currency swap and searchable dropdown selectors
- **Offline Rate Fallback:** Automatically caches exchange rates in `SharedPreferences` (`RatesCache`) so recent currency pairs continue to work offline
- **Firebase Authentication:** Email & password sign-up and login (`RegisterActivity`, `LoginActivity`) with persistent sessions and logout
- **User Profile & Conversion History:** Displays user details, lets users pick & save a resized local profile photo (`500px` max in internal storage), and streams the latest 20 conversions live from Cloud Firestore with one-tap batch clear (`ProfileActivity`)
- **Real-Time Community Chat Pool:** Live group messaging powered by Cloud Firestore snapshot listeners (`ChatActivity`), ordered chronologically with sender attribution

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 11 |
| **Platform** | Android (`minSdk 23`, `compileSdk 36`, `targetSdk 36`) |
| **UI** | Material Components (`1.13.0`), AppCompat, ConstraintLayout, RecyclerView, Glide (`4.16.0`) |
| **Backend / Auth / DB** | Firebase BoM `33.7.0` (Firebase Authentication + Cloud Firestore) |
| **Exchange Rates API** | `https://open.er-api.com/v6/latest/{base}` (free, no API key required) |
| **Build System** | Gradle Kotlin DSL (`build.gradle.kts`, Version Catalog `libs.versions.toml`, AGP `8.13.2`) |

---

## Project Structure

```text
CurrencyConverterApp/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/currencyconverterapp/
│       │   ├── LoginActivity.java               # Firebase Auth sign-in
│       │   ├── RegisterActivity.java            # New user registration + Firestore profile creation
│       │   ├── CurrencyConverterActivity.java   # Live API conversion, offline cache & history logging
│       │   ├── ProfileActivity.java             # User profile, local avatar picker & conversion history
│       │   ├── ChatActivity.java                # Real-time Firestore community chat
│       │   ├── ChatAdapter.java / ChatMessage.java
│       │   └── HistoryAdapter.java / ConversionHistory.java
│       └── res/
│           ├── layout/                          # XML layouts for all activities & list items
│           ├── menu/main_menu.xml               # Toolbar menu (Profile, Chat, Logout)
│           └── drawable/ & values/              # UI styling & Material themes
├── gradle/libs.versions.toml
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Firestore Data Model

```text
users/{uid}
├── name: string
├── email: string
└── history/{docId}
    ├── fromCurrency: string
    ├── toCurrency: string
    ├── amount: number
    ├── result: number
    └── timestamp: Timestamp

chat/{messageId}
├── message: string
├── senderId: string
├── senderName: string
└── timestamp: Timestamp
```

---

## Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (latest version supporting AGP `8.13.2` and Android SDK 36)
- JDK 11+
- An Android Emulator or physical Android device (Android 6.0 / API 23+)

### Setup Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/tahasammoury/CurrencyConverterApp.git
   ```

2. **Open in Android Studio**
   - Select **File → Open** and choose the `CurrencyConverterApp` folder.
   - Wait for Gradle sync to complete.

3. **Connect your own Firebase project (optional / recommended for forks)**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with package name `com.example.currencyconverterapp`.
   - Enable **Authentication → Email/Password** and **Cloud Firestore**.
   - Download your `google-services.json` and place it in `app/google-services.json`.

4. **Build and run**
   - Click **Run ▶** in Android Studio, or build via command line:
     ```bash
     ./gradlew assembleDebug
     ```
