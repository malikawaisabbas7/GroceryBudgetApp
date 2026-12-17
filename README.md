<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png?v=2" width="110" alt="Grocery Budget App Logo"/>
</p>

# 🛒 Grocery List & Budget Management App

[![Android SDK](https://img.shields.io/badge/API-24%2B%20%28Android%207.0%2B%29-brightgreen.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org/)
[![Material Design](https://img.shields.io/badge/UI-Material%20Design%203-blue.svg)](https://m3.material.io/)
[![Target SDK](https://img.shields.io/badge/Target--SDK-36%20%28Android%2016%29-007ACC.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)

An intuitive, offline-first native Android application designed to help users track grocery expenses, manage monthly budget thresholds, receive real-time financial alerts, analyze spending habits through interactive charts, and export detailed expense reports to PDF.

---

## 🎥 Live App Demo

<p align="center">
  <img src="docs/screenshots/demo.gif?v=3" width="260" alt="Grocery List & Budget Management App Live Demo"/>
</p>

---

## 📌 Problem Statement & Solution

### The Problem
* **Impulse Buying & Budget Overruns:** Shoppers frequently exceed their monthly grocery budget due to a lack of real-time price tracking and threshold alerts inside the store.
* **Lack of Item-Level Insights:** Traditional expense trackers only record overall totals, omitting key metrics such as item quantities, computed unit prices, custom categories, and payment channels.
* **Privacy & Connectivity Concerns:** Cloud-dependent finance applications demand persistent internet connectivity and expose sensitive spending data to third-party servers.

### The Solution
* **Real-time Budget Guardrails:** Live spending progress bar, dynamic unit price calculation (`unit_price = total_price / quantity`), and automatic over-budget row highlighting in red.
* **Interactive Analytics:** Generates weekly and monthly bar charts categorized by item types (*Food, Beverages, Household, Personal Care*) and payment methods (*Cash, Card, Easypaisa, JazzCash*).
* **100% Privacy & Offline-First:** Local-first storage (`SharedPreferences` + `Gson`) with per-user grocery list/category isolation (`GroceryPrefs_<email>`), ensuring zero external data transmission.
* **PDF Report Exporter:** Converts shopping lists and budget metrics into a downloadable PDF report saved directly to device storage via Android `MediaStore`.

---

## 🎨 XML Screen Architecture & Comprehensive UI Review

The application's user interface is built using **Material Design 3**, `ConstraintLayout`, `RecyclerView`, and dynamic component layouts. Below is an exhaustive review of all XML screen layouts in the application:

| XML Layout File | Screen / View Name | Detailed Component Review & Purpose |
| :--- | :--- | :--- |
| `activity_main.xml` | **Main Dashboard Screen** | Displays the current month's total budget, spent & remaining balance with `% used`, real-time `LinearProgressIndicator` budget bar, `Set budget` pill button, full-width `+ Add item` CTA, horizontal category filter chips, search bar, swipe-to-delete with Undo, grocery `RecyclerView`, and `BottomNavigationView`. |
| `activity_add_item.xml` | **Add / Edit Item Screen** | Input form containing `TextInputEditText` for item name, price, quantity, dynamic `TextView` displaying real-time **Unit Price** (`price / quantity`), `Spinner` for Payment Mode (*Cash, Card, Easypaisa, JazzCash*), `Spinner` for Category with inline `+ Add Category` popup, and `MaterialButton` to save item. |
| `activity_budget.xml` | **Budget Configuration Screen** | Interface featuring Month and Year `Spinners` (auto-selected to current date), target budget input field, **Save Budget** `MaterialButton`, and link to view past budget history. |
| `activity_reports.xml` | **Visual Analytics Screen** | Analytics dashboard with total spent vs total budget headers, category-wise progress bars, payment channel progress bars, 6-month predictive spending forecast, top habit insights, and two **MPAndroidChart** `BarChart` views (Weekly 4-week trend & Monthly 6-month trend). |
| `activity_pdf.xml` | **PDF Exporter & Preview** | Embedded `WebView` rendering a custom HTML summary table (Budget, Spent, Remaining, Itemized list) with a **Save PDF** FAB (`MediaStore`) and a **Share PDF** toolbar action (`FileProvider`). |
| `activity_settings.xml` | **Settings & Profile Screen** | Profile header displaying user name and email, `SwitchMaterial` for **Dark Mode** toggle (backed by `AppCompatDelegate`), Clear All Data button, PDF report link, About App link, and Logout action. |
| `activity_login.xml` | **Login Screen** | Authentication screen with email and password fields, **Sign In** button, **Forgot Password?** trigger, and navigation link to Registration. |
| `activity_register.xml` | **User Registration Screen** | Onboarding screen with Full Name, Email, Password, and Confirm Password fields with local credential creation. |
| `activity_forgot_password.xml` | **Forgot Password Screen** | Email input triggering local 6-digit OTP generation and firing an Android system `Notification` containing the reset code. |
| `activity_reset_password.xml` | **Reset Password Screen** | OTP verification form validating code expiration (10-minute TTL) and updating local password credentials. |
| `activity_budget_history.xml` | **Budget History Log** | `RecyclerView` list displaying all previously saved monthly budgets with timestamps. |
| `activity_about.xml` | **About Application** | Info screen detailing app version, features overview, developer credits, and system specifications. |

### Item & Row Layouts
* `activity_item_grocery.xml` – Grocery List Item Row featuring a purchased check-off checkbox (with strike-through), category-tinted icon badge, item name, total price formatted in PKR, quantity, calculated unit price, payment mode, category, date timestamp, edit/delete action buttons, and dynamic over-budget background state (`bg_item_overbudget` vs `bg_item_normal`).
* `item_budget_history.xml` – Budget history entry card showing Month/Year, configured budget amount, and entry timestamp.
* `row_report_payment_mode.xml` – Progress row layout for spending breakdowns by category or payment channel.

---

## 📱 App Screenshots & Screen Gallery

### 🔐 Authentication & Onboarding
| Login | Register | Forgot Password |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01_login.png?v=2" width="210"/> | <img src="docs/screenshots/02_register.png?v=2" width="210"/> | <img src="docs/screenshots/03_forgot_password.png?v=2" width="210"/> |

### 🛒 Core Shopping & Budgeting
| Home Dashboard | Add / Edit Item | Set Monthly Budget | Budget History |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_dashboard.png?v=2" width="210"/> | <img src="docs/screenshots/06_add_item.png?v=2" width="210"/> | <img src="docs/screenshots/07_set_budget.png?v=2" width="210"/> | <img src="docs/screenshots/08_budget_history.png?v=2" width="210"/> |

### 📊 Analytics, PDF Export & Settings
| Spending Analytics | PDF Report Preview | Settings & Dark Mode | About App |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/09_reports_analytics.png?v=2" width="210"/> | <img src="docs/screenshots/10_pdf_preview.png?v=2" width="210"/> | <img src="docs/screenshots/11_settings.png?v=2" width="210"/> | <img src="docs/screenshots/12_about.png?v=2" width="210"/> |

---

## ✨ Key Features

### 🔐 Multi-User Local Authentication & Security
- Local registration, login, and password recovery via automated OTP notifications.
- Per-user `SharedPreferences` data isolation (`GroceryPrefs_<email>`).

### 💰 Monthly Budgeting & Threshold Guardrails
- Set monthly budget limits for any Month/Year combination (*e.g., January 2026*).
- Real-time `LinearProgressIndicator` tracking spent balance against limit.
- Low Budget Warning (< 20% remaining) and interactive **Budget Exceeded** alert dialogs offering an instant budget increase path.

### 🛒 Itemized Grocery Tracking
- Record item name, overall price, quantity, category, and payment method.
- Real-time **Unit Price** calculation (`unit_price = price / quantity`).
- Inline custom category creation (`+ Add Category`).
- Visual item tagging: Normal items vs **Over-budget items highlighted in red**.
- Real-time search query filtering and multi-attribute sorting (By Date, Name A-Z, Price Low-High, Price High-Low).

### 📊 Visual Analytics & Predictive Insights
- Integrated **MPAndroidChart** bar graphs for 4-week spending and 6-month historical trends.
- Expenditure distribution by payment channels (*Cash, Card, Easypaisa, JazzCash*).
- Category expenditure distribution.
- Predictive spending forecast based on 6-month historical averages.

### 📄 Export to PDF
- Converts current shopping list, spent metrics, and remaining balance into HTML table markup.
- Draws `WebView` canvas onto an Android `PdfDocument` and saves it to `Documents/GroceryApp` via `MediaStore` API.

---

## 🛠️ Tech Stack & Libraries

* **Language:** [Kotlin](https://kotlinlang.org/)
* **Minimum SDK:** API 24 (Android 7.0 Nougat)
* **Target SDK:** API 36 (Android 16)
* **Architecture:** Android MVC with service abstractions (`StorageService`, `AuthManager`, `DateUtils`)
* **UI Framework:** Material Design 3, ConstraintLayout, RecyclerView, BottomNavigationView, CoordinatorLayout
* **Charts & Data Visualization:** [MPAndroidChart v3.1.0](https://github.com/PhilJay/MPAndroidChart)
* **Data Serialization:** Google [Gson](https://github.com/google/gson)
* **PDF Exporter:** Android `PdfDocument` Canvas + `WebView` HTML rendering
* **Email & OTP Notifications:** JavaMail API (`com.sun.mail:android-mail`) & Android `NotificationManager`

---

## 🏗️ Architecture & Project Structure

```
com.example.grocerybudgetapp
├── adapter/
│   └── GroceryAdapter.kt               # DiffUtil-backed ListAdapter with badges & purchased state
├── auth/
│   └── AuthManager.kt                 # Local authentication & OTP generation
├── model/
│   ├── GroceryItem.kt                 # Parcelable item model with calculated unit price
│   └── BudgetHistory.kt               # Budget log entity
├── storage/
│   └── StorageService.kt              # SharedPreferences persistence layer per email
├── util/
│   ├── DateUtils.kt                   # Time formatting helpers
│   └── BudgetNotificationHelper.kt    # System notification channel builder
└── UI Activities & Adapters
    ├── MainActivity.kt                # Feed, budget progress, search & sorting
    ├── AddItemActivity.kt             # Add/Edit form with dynamic unit price listener
    ├── BudgetActivity.kt              # Budget limit setup & month/year selector
    ├── BudgetHistoryActivity.kt       # Historical budget log screen
    ├── BudgetHistoryAdapter.kt        # Monthly budget history list adapter
    ├── ReportsActivity.kt             # MPAndroidChart statistics & category breakdown
    ├── PdfActivity.kt                 # HTML summary generator & PDF file exporter
    ├── SettingsActivity.kt            # Dark mode switch, profile, & data purge
    ├── LoginActivity.kt               # Auth entry screen
    ├── RegisterActivity.kt            # Onboarding screen
    ├── ForgotPasswordActivity.kt      # OTP generation screen
    ├── ResetPasswordActivity.kt       # Password reset screen
    └── AboutActivity.kt               # App credits & specifications screen
```

---

## 💡 Technical Challenges Faced & Solutions

| # | Engineering Challenge | Technical Solution Implemented |
|---|------------------------|--------------------------------|
| 1 | **Dynamic Unit Pricing in Form** | Created a Kotlin calculated property `unitPrice = price / quantity` inside `GroceryItem` and wired dual `TextWatcher` listeners on Price & Quantity input fields to instantly update the UI. |
| 2 | **Visual Over-Budget Index Detection** | Developed an index provider `getOverBudgetIndex()` in `MainActivity` that calculates cumulative item costs down the list and flags the threshold index where total cost exceeds budget, rendering red backgrounds (`bg_item_overbudget`). |
| 3 | **Multi-User Account Isolation** | Implemented dynamic SharedPreferences instantiation (`GroceryPrefs_$email`) so multiple users on a single Android device maintain isolated grocery lists without data corruption. |
| 4 | **Scoped PDF Storage on Android 10+** | Utilized `ContentResolver` and `MediaStore.Files` with `RELATIVE_PATH = "Documents/GroceryApp"` to stay fully compliant with Android Scoped Storage policies without requiring legacy permissions. |

---

## ⚙️ How to Build & Run

### Prerequisites
* **Android Studio** Ladybug (2024.2.1) or newer
* **JDK 11** configured in AGP
* Android SDK 36 Installed

### Setup Instructions
1. **Clone the repository:**
   ```bash
   git clone https://github.com/malikawaisabbas7/GroceryBudgetApp.git
   cd GroceryBudgetApp
   ```
2. **Open in Android Studio:**
   Open Android Studio and select `Open an existing project`, then navigate to the cloned directory.
3. **Gradle Sync & Build:**
   Allow Gradle to synchronize and download required dependencies.
4. **Run Application:**
   Connect an Android device or emulator running API 24+ and click **Run (Shift + F10)**.

---

## 🔮 Senior Developer Roadmap

- [ ] **Migrate Persistence to Room DB:** Replace `SharedPreferences` + `Gson` serialization with Room ORM for faster asynchronous queries and live Kotlin `Flow` observations.
- [ ] **MVVM Architecture:** Extract business and state logic from Activities into `ViewModel` classes using `StateFlow`.
- [ ] **Jetpack Compose UI:** Refactor XML View layouts to modern declarative Jetpack Compose UI.
- [ ] **Receipt OCR Scanner:** Integrate Google ML Kit Text Recognition to scan printed grocery receipts and auto-fill items.
- [ ] **Cloud Sync:** Add Firebase Firestore integration for cross-device synchronization.

---

## 📜 License
Distributed under the MIT License. See `LICENSE` for details.
