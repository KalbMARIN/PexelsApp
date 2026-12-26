# Pexels App

An unofficial Android client for the [Pexels](https://www.pexels.com) photo API: browse curated photos, search by keyword or featured collection, view details, download and bookmark photos.

<table align="center"><tr><td>

https://github.com/user-attachments/assets/ccaba147-6f5d-43dc-9059-614b1af65c7f

</td></tr></table>

## Screenshots

<table>
  <tr>
    <th width="25%">Search</th>
    <th width="25%">Details</th>
    <th width="25%">Dark theme</th>
    <th width="25%">Bookmarks</th>
  </tr>
  <tr>
    <td><img src=".github/images/search-light.jpg" alt="Search results for hot air balloons in the light theme"></td>
    <td><img src=".github/images/details-light.jpg" alt="Photo of a raccoon with the Download and bookmark buttons"></td>
    <td><img src=".github/images/search-dark.jpg" alt="Search results for northern lights in the dark theme"></td>
    <td><img src=".github/images/bookmarks-dark.jpg" alt="Bookmarked photos in the dark theme"></td>
  </tr>
</table>

## Features

- Endless feed of curated photos in a staggered grid, with shimmer placeholders while it loads
- Search as you type, or in one tap by featured collection
- Photo details with pinch to zoom
- Download to the gallery with an animated progress button
- Bookmarks stored on the device
- Light and dark themes

## Tech stack

| Area | Tools |
| :--- | :--- |
| **Language** | Kotlin, Coroutines, Flow |
| **UI** | Jetpack Compose, Material 3, Navigation Compose |
| **Data** | Retrofit, Kotlinx Serialization, Room, Paging 3 |
| **DI** | Hilt |
| **Images** | Coil 3 |
| **Tests** | JUnit 4, kotlinx-coroutines-test, hand-written fakes |

## Architecture

Clean Architecture in three layers, with dependencies pointing inwards:

- **domain**: the `Photo` entity, the `PhotosRepository` interface and use cases. No Android framework or Compose code. The one deliberate compromise is `PagingData` from AndroidX Paging in the repository interface, which saves wrapping pagination in an abstraction of its own.
- **data**: Retrofit API, Room DAO, `PagingSource`, DTO and entity mappers, `PhotosRepositoryImpl`.
- **presentation**: Compose screens, ViewModels, UI models and their mappers.

The presentation layer follows MVVM with unidirectional data flow: the home and details screens send user intents to their ViewModels as sealed commands (`HomeCommand`, `DetailsCommand`) and render the immutable state exposed through `StateFlow`.

## Implementation notes

- **Search without wasted requests.** The query is debounced by 500 ms, and `flatMapLatest` drops the previous search as soon as a new one starts, so stale results never replace fresh ones.
- **What works offline.** The first page of the curated feed is cached in Room and shown when the network fails, for up to an hour. Featured collections are also refreshed at most once an hour, and any saved copy is used when offline. Search needs a connection.
- **Bookmarks open from Room.** The details screen looks for a saved photo first and calls the API only if there is none.
- **The Download button shows the real state.** It switches to "Complete" when `DownloadManager` reports that this particular download has finished, not after a fixed delay.

## Tests

Unit tests cover:

- `HomeViewModel`: search debounce, switching between the curated and search feeds, category order
- `DetailsViewModel`: loading from bookmarks or the network, error state, toggling a bookmark
- `PhotosRepositoryImpl`: collections cache lifetime and the offline fallback
- the domain to UI mapper

```bash
./gradlew testDebugUnitTest
```

## Getting started

Requires JDK 21 and Android SDK 35. The app runs on Android 8.0 (API 26) and newer.

1. Clone the repository.
2. Get a free [Pexels API key](https://www.pexels.com/api/) and add it to `local.properties` in the project root:

   ```properties
   PEXELS_API_KEY=your_api_key_here
   ```

3. Run the app from Android Studio, or install it on a connected device:

   ```bash
   ./gradlew installDebug
   ```

## Credits

[Photos provided by Pexels](https://www.pexels.com). This is a personal project, not affiliated with or endorsed by Pexels.
