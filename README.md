# 💸 Personal Expense Tracker by SasmitaDn

A modern, lightweight Android application designed to track personal expenses efficiently. This project demonstrates code structure, technical decision-making, and Android development best practices.

## 🎯 Core Features
- **Add Expenses:** Easily record new expenses with a title, amount, and date.
- **Expense Dashboard:** View a complete, chronological list of all recorded expenses.
- **Offline-First Persistence:** Data safely survives app restarts and works completely offline.
- **State Management:** Graceful handling of empty states (no data) and input validation.

## 🛠️ Tech Stack & Architecture
The application is built using modern Android development standards:
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose
- **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
- **Local Database:** Room Database
- **Asynchronous/Reactive:** Coroutines & StateFlow

## 🧠 Technical Decisions & Trade-offs
- **Jetpack Compose:** Chosen for its declarative paradigm. It significantly reduces UI boilerplate, makes state synchronization seamless, and represents the current industry standard for Android UI.
- **Room over DataStore/SharedPreferences:** Since expenses are structured, relational data that will likely require querying (e.g., filtering by date or category in the future), Room provides a robust abstraction layer over SQLite with compile-time query verification.
- **MVVM + Repository:** This isolates the UI from data fetching mechanisms. The UI strictly observes state (`StateFlow`), the ViewModel handles business logic and state mutation, and the Repository manages database operations.
- **Reactive Data Stream:** The local database acts as the single source of truth. Room returns a `Flow<List<TransactionEntity>>` which is collected by the ViewModel, ensuring the UI always reflects the latest database state without manual refreshes.

## 🔮 Future Enhancements
While this project focuses on the core requirements, future iterations would include:
- **Dependency Injection:** Implementing Hilt to manage dependencies as the app scales.
- **Categories:** Allowing users to tag expenses (e.g., Food, Transport).
- **Unit Testing:** Adding basic test coverage for the ViewModel logic and Repository using JUnit and MockK.
- **Financial Summaries:** A dashboard calculating total spending based on filter.

---
**Developer:** [sasmitadn](https://sasmitadn.com)