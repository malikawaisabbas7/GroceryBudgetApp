# 🛒 Grocery List & Budget Management App

> **A native Kotlin Android application for managing grocery purchases, tracking monthly expenses, monitoring budget thresholds, analyzing spending habits, and generating PDF expense reports — all with offline-first local storage.**

[![Android SDK](https://img.shields.io/badge/API-24%2B%20(Android%207.0%2B)-brightgreen?style=flat-square&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Material Design](https://img.shields.io/badge/UI-Material%20Design%203-6750A4?style=flat-square)](https://m3.material.io/)
[![SQLite](https://img.shields.io/badge/Storage-SharedPreferences%20%2F%20Local-orange?style=flat-square)](https://developer.android.com/training/data-storage/shared-preferences)
[![License](https://img.shields.io/badge/License-MIT-purple?style=flat-square)](LICENSE)

---

## 🎥 Live App Demo

> **Clients & Recruiters:** Watch a short walkthrough demonstrating grocery management, monthly budget tracking, and expense monitoring on an Android device.

<p align="center">
  <img src="docs/demo.gif" alt="Grocery List and Budget Management App Demo" width="280"/>
</p>

---

## 📸 Screenshots

| Home & Budget Overview | Add Item & Unit Price | Spending Analytics | PDF Report |
|:---:|:---:|:---:|:---:|
| <img src="Screenshot_20260103_232714.png" width="220" alt="Home and budget overview"/> | <img src="Screenshot_20260103_232739.png" width="220" alt="Grocery item management"/> | <img src="Screenshot_20260103_232757.png" width="220" alt="Spending analytics"/> | <img src="docs/screenshots/pdf-report.png" width="220" alt="PDF expense report"/> |

---

## 💡 Business Use Case & Problem Solved

### The Problem

- **Impulse Buying & Budget Overruns:** Consumers often exceed their intended monthly grocery budget because they lack an organized way to monitor spending.
- **Lack of Item-Level Insights:** Traditional expense trackers often focus on total spending without recording item quantities, unit prices, categories, and payment methods.
- **Privacy & Connectivity Issues:** Cloud-dependent financial applications may require internet access and external data storage for everyday expense tracking.

### The Solution

Grocery List & Budget Management provides a centralized Android application for organizing grocery purchases and monitoring monthly spending.

- **Real-Time Budget Monitoring:** Displays spending progress, remaining balance, and budget threshold warnings.
- **Detailed Expense Tracking:** Records grocery items, quantities, unit prices, categories, and payment methods.
- **Spending Analytics:** Provides weekly and monthly spending insights through graphical reports.
- **Offline-First Storage:** Maintains application data locally on the device.
- **PDF Expense Reports:** Generates downloadable reports containing grocery and budget information.

---

## ✨ Key Features

### 🔐 Multi-User Local Authentication & Security

- Local user registration and login.
- Password recovery through the application's OTP notification workflow.
- Per-user SharedPreferences isolation using `GroceryPrefs_<email>`.
- Separate locally stored preferences for individual user accounts.

### 💰 Monthly Budget Management & Threshold Alerts

- Set monthly budget limits for specific months and years.
- Monitor total spending and remaining balance.
- Interactive `LinearProgressIndicator` showing budget utilization.
- Low-budget warning when remaining budget falls below 20%.
- Budget-exceeded dialog when spending exceeds the defined limit.
- Monthly budget history tracking.

### 🛒 Itemized Grocery Management

- Add grocery items with names, prices, quantities, categories, and payment methods.
- Automatically calculate unit prices using `price / quantity`.
- Create custom grocery categories using the `+ Add Category` functionality.
- Highlight over-budget items using custom red background styling.
- Search grocery entries.
- Sort items by:
  - Purchase date
  - Name (A–Z)
  - Price (Low–High)
  - Price (High–Low)
- Edit and manage existing grocery entries.

### 📊 Reports & Visual Analytics

- Integrated MPAndroidChart bar charts.
- Four-week spending analysis.
- Six-month historical spending trends.
- Payment method breakdown:
  - Cash
  - Card
  - Easypaisa
  - JazzCash
- Category-based expenditure analysis.
- Predictive spending forecast based on historical six-month averages.

### 📄 PDF Report Generation

- Generate expense reports using HTML-rendered tables.
- Include grocery details and budget information in reports.
- Export generated PDF files directly to the device.
- Save reports inside `Documents/GroceryApp` using Android MediaStore APIs.

---

## 🛠️ Tech Stack & Architecture

### Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Kotlin |
| Platform | Native Android |
| Minimum SDK | API 24 (Android 7.0 Nougat) |
| Target SDK | API 36 (Android 15) |
| Architecture | Android MVC |
| UI | XML, Material Design 3 |
| UI Components | ConstraintLayout, RecyclerView, BottomNavigationView, CoordinatorLayout |
| Local Storage | SharedPreferences |
| Charts & Analytics | MPAndroidChart 3.1.0 |
| JSON Serialization | Google Gson |
| PDF Generation | Android PdfDocument, WebView |
| Authentication | Custom AuthManager |
| Notifications | Android Notification Manager |
| Email / OTP | JavaMail API |

### Architecture Overview

The application follows an Android MVC-based structure with separate helper classes for authentication, local storage, date utilities, and notification management.

The main responsibilities are organized as follows:

- **Activities:** Handle application screens, user interactions, and navigation.
- **Adapters:** Manage grocery lists and budget history using RecyclerView.
- **Models:** Represent grocery items and monthly budget history.
- **Storage Service:** Handles local preference-based data persistence.
- **Authentication Manager:** Manages local registration, login, and password recovery workflows.
- **Utility Classes:** Handle date formatting and budget notifications.

---

## 🏗️ Architecture & Project Structure

```text
com.example.grocerybudgetapp/
│
├── adapter/
│   ├── GroceryAdapter.kt
│   └── BudgetHistoryAdapter.kt
│
├── auth/
│   └── AuthManager.kt
│
├── model/
│   ├── GroceryItem.kt
│   └── BudgetHistory.kt
│
├── storage/
│   └── StorageService.kt
│
├── util/
│   ├── DateUtils.kt
│   └── BudgetNotificationHelper.kt
│
├── Activities/
│   ├── MainActivity.kt
│   ├── AddItemActivity.kt
│   ├── BudgetActivity.kt
│   ├── ReportsActivity.kt
│   ├── PdfActivity.kt
│   ├── SettingsActivity.kt
│   ├── LoginActivity.kt
│   └── RegisterActivity.kt
│
└── res/
    ├── layout/
    ├── drawable/
    ├── values/
    └── mipmap/
```

---

## 🧠 Technical Challenges Faced & Solutions

| # | Engineering Challenge | Technical Solution |
|---|---|---|
| 1 | **Dynamic Unit Price Calculation** | Implemented a calculated Kotlin property `unitPrice = price / quantity` in the `GroceryItem` model and dynamically updated input calculations using `TextWatcher` in `AddItemActivity`. |
| 2 | **Identifying Over-Budget Items** | Implemented `getOverBudgetIndex()` in `MainActivity` to calculate cumulative grocery expenses and identify the point where spending exceeds the available budget. Custom red background drawables visually distinguish over-budget entries. |
| 3 | **Multi-User Data Isolation** | Used dynamically generated SharedPreferences names (`GroceryPrefs_$email`) to maintain separate locally stored preferences for different user accounts on the same device. |
| 4 | **Scoped PDF Storage on Android 10+** | Used `ContentResolver` and `MediaStore.Files` with `RELATIVE_PATH = "Documents/GroceryApp"` to save PDF reports while following Android scoped storage practices. |

---

## 🚀 How to Build & Run

### Prerequisites

- Android Studio Ladybug (2024.2.1) or newer.
- JDK 11 configured for the project.
- Android SDK Platform 36.
- An Android emulator or physical Android device running Android 7.0 (API 24) or later.

### Setup Instructions

1. **Clone the repository:**

   ```bash
   git clone https://github.com/malikawaisabbas7/GroceryBudgetApp.git
   ```

2. **Navigate to the project directory:**

   ```bash
   cd GroceryBudgetApp
   ```

3. Open the project in Android Studio.

4. Allow Gradle to synchronize project dependencies.

5. Connect an Android device or launch an emulator.

6. Run the `app` configuration.

7. Register or log in, configure a monthly budget, and start managing grocery expenses.

---

## 🤝 Need a Custom Android App Built?

I help startups, businesses, and individuals build native Android applications using Kotlin and modern Android development practices.

Whether you need a new application, feature implementation, UI improvements, or help with an existing Android project, feel free to connect.

- 💼 **LinkedIn:** [Awais Abbas](https://www.linkedin.com/in/awaisabbas7/)
- 💻 **GitHub:** [malikawaisabbas7](https://github.com/malikawaisabbas7)
- 🌐 **Portfolio:** [awaisabbas.vercel.app](https://awaisabbas.vercel.app/)

---

<p align="center">
  <b>Built with Kotlin ❤️ to make grocery budgeting simpler and smarter.</b>
</p>
