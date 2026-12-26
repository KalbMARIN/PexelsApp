

https://github.com/user-attachments/assets/77128ba6-1115-47c7-8b31-72c1fa69e473

# 📸 Pexels App

An Android client for the [Pexels](https://www.pexels.com) photo API: browse curated photos, search by keyword or featured collection, view details, download and bookmark photos.

<p align="center">
  <a href="https://github.com/KalbMARIN/PexelsApp/raw/main/.github/media/promo.mp4">
    <img src=".github/media/promo.gif" width="280" alt="Pexels App promo: feed, search, photo details, bookmarks, dark theme and download">
  </a>
  <br>
  <a href="https://github.com/KalbMARIN/PexelsApp/raw/main/.github/media/promo.mp4">▶ Download the video with sound (MP4, 4 MB)</a>
</p>

## 🚀 Key Features

*   **🎨 Modern UI** — Fully built with Jetpack Compose, featuring Edge-to-Edge support and a native Dark Mode.
*   **🔍 Smart Search** — Keyword-based search functionality with dynamic featured collections.
*   **💾 Advanced Caching** — Robust offline support using Room database integrated with Paging 3.
*   **⚡ Performance** — Staggered grid, image zooming and shimmer loading placeholders.

---

## 🛠 Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org), [Coroutines & Flow](https://kotlinlang.org/docs/coroutines-overview.html)
- **UI:** [Jetpack Compose](https://developer.android.com/compose), Material 3
- **Dependency Injection:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- **Networking:** [Retrofit](https://square.github.io/retrofit/) & [Kotlinx Serialization](https://kotlinlang.org/docs/serialization.html)
- **Local Database:** [Room](https://developer.android.com/training/data-storage/room)
- **Pagination:** [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview)
- **Image Loading:** [Coil 3](https://coil-kt.github.io/coil/)
- **Testing:** JUnit 4, [kotlinx-coroutines-test](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/), hand-written fakes

---

## 🏗 Architecture

Clean Architecture split into three layers, with dependencies pointing inwards:

- **domain** — `Photo` entity, `PhotosRepository` interface and use cases. Pure Kotlin, no Android or Compose dependencies.
- **data** — Retrofit API, Room DAO, `PagingSource`, DTO/entity mappers and `PhotosRepositoryImpl`.
- **presentation** — Compose screens, ViewModels, UI models and the domain → UI mappers.

The presentation layer follows **MVVM with unidirectional data flow**: each screen sends
user intents to its ViewModel as a sealed `Command` (`HomeCommand`, `DetailsCommand`),
and the ViewModel exposes immutable state through `StateFlow`.

---

## 🧪 Tests

Unit tests cover the main logic:

- `HomeViewModel` — search debounce, switching between curated and search feeds, category ordering
- `DetailsViewModel` — loading from bookmarks vs. network, error state, bookmark toggling
- `PhotosRepositoryImpl` — featured collections cache TTL and fallback to cache when offline

```bash
./gradlew testDebugUnitTest
```

---

## 📸 Screenshots

| Home Screen | Search & Categories | Details Screen | Bookmarks |
| :---: | :---: | :---: | :---: |
| <img src="https://github.com/user-attachments/assets/2a75f54a-5ae8-41db-9932-141bcf8d7b82" width="200"> | <img src="https://github.com/user-attachments/assets/a0630315-5f18-4787-b0e4-49c275a12163" width="200"> | <img src="https://github.com/user-attachments/assets/97a97b6a-a730-480e-82f9-e622220e6aa1" width="200"> | <img src="https://github.com/user-attachments/assets/e7a3f2d5-fd3b-41f0-b600-6315abb92ab2" width="200"> |

---

## ⚙️ Installation

1. Clone the repository
2. Get a free [Pexels API key](https://www.pexels.com/api/) and add it to `local.properties` in the project root:
   ```properties
   PEXELS_API_KEY=your_api_key_here
   ```
3. Build and run.
