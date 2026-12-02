# NightOwl Library

NightOwl Library is an Android app for a library that is open day and night. Students browse the book catalog, discover real books online, keep a personal reading list, see which study zones are quiet or busy, and reserve a seat for a time slot. A night mode shows only what is available from 00:00 to 06:00, and the app reminds students before their reserved seat starts.

## Team members
- **Asselay Kalyk**

## Main features
- **Catalog** with search, book location (aisle and shelf) and availability
- **Book Detail** screen (receives `bookId` through Navigation)
- **Night mode** (00:00 - 06:00) shared across the app
- **Discover**: live search in the Open Library REST API with book covers
- **Loading, Success, Error and Empty** states with a **Retry** button
- **Seat Map**: zones with a quiet-level badge (Silent, Quiet, Moderate, Busy) and free/taken seats
- **Reserve Seat** with validation and conflict check (receives `seatId`, and `reservationId` when editing)
- **Bookings** stored in Room: create, read, edit, cancel, sort by time or zone
- **My reading list** stored in Room: save from Discover, change status, rating and note, delete, filter
- **Settings** stored in DataStore: app theme (System / Light / Dark), reservation sort order, reminders on/off
- **Reservation reminders** with WorkManager: a notification 15 minutes before a reserved seat starts, plus a test reminder
- **Export to CSV**: save the reading list to a file of your choice (file storage)
- Data and preferences stay after the app is closed and reopened

## Technologies
- Kotlin, Jetpack Compose, Material 3
- MVVM: ViewModel + StateFlow, stateful screens with stateless content
- Navigation Compose with arguments (`bookId`, `seatId`, `reservationId`)
- Retrofit + Gson, OkHttp, Coil 3
- Kotlin Coroutines and Flow
- Room (KSP) with two tables: `reservations`, `saved_books`
- DataStore Preferences
- WorkManager (`CoroutineWorker`, unique one-time requests)
- Storage Access Framework (`CreateDocument`) for CSV export
- Compose Previews (light and dark)

## Architecture
```
UI (Compose screens) ──▶ ViewModel (StateFlow) ──▶ Repository ──▶ Retrofit API / Room / DataStore
                                                     └─▶ ReminderScheduler ──▶ WorkManager ──▶ ReservationReminderWorker ──▶ Notification
```
- `data/model` domain models
- `data/remote` Retrofit interface, JSON DTOs, Retrofit client
- `data/local` Room entities, DAOs, database
- `data/preferences` DataStore repository
- `data/files` CSV exporter
- `data/repository` repositories for the API, Room and static library data
- `work` WorkManager worker and scheduler
- `notifications` notification channel and helper
- `di` AppContainer that creates repositories once
- `viewmodel` UI state and logic exposed with StateFlow
- `ui` screens, reusable components, theme, navigation

## External API
- Open Library Search API: `https://openlibrary.org/search.json?q=...`
- Covers: `https://covers.openlibrary.org/b/id/{cover_i}-M.jpg`

## Screenshots
<table>
  <tr>
    <th>Catalog</th>
    <th>Book detail</th>
    <th>Discover</th>
    <th>Discover error</th>
  </tr>
  <tr>
    <td><img src="screenshots/catalog.png" width="200" alt="Catalog"></td>
    <td><img src="screenshots/book_detail.png" width="200" alt="Book detail"></td>
    <td><img src="screenshots/discover.png" width="200" alt="Discover"></td>
    <td><img src="screenshots/discover_error.png" width="200" alt="Discover error"></td>
  </tr>
  <tr>
    <th>Zones</th>
    <th>Reserve seat</th>
    <th>Bookings</th>
    <th>My list</th>
  </tr>
  <tr>
    <td><img src="screenshots/zones.png" width="200" alt="Zones"></td>
    <td><img src="screenshots/reserve.png" width="200" alt="Reserve seat"></td>
    <td><img src="screenshots/bookings.png" width="200" alt="Bookings"></td>
    <td><img src="screenshots/my_list.png" width="200" alt="My list"></td>
  </tr>
  <tr>
    <th>Settings</th>
    <th>Reminder</th>
    <th>Dark theme</th>
    <th></th>
  </tr>
  <tr>
    <td><img src="screenshots/settings.png" width="200" alt="Settings"></td>
    <td><img src="screenshots/notification.png" width="200" alt="Reminder notification"></td>
    <td><img src="screenshots/dark_theme.png" width="200" alt="Dark theme"></td>
    <td></td>
  </tr>
</table>

## Contributions
**Asselay Kalyk**
- Project setup and MVVM architecture
- Catalog, Book Detail, Seat Map, Reserve Seat and Bookings screens
- Navigation Compose with arguments (`bookId`, `seatId`, `reservationId`)
- Open Library API with Retrofit, Coroutines, StateFlow and Coil
- Room database with CRUD for reservations and the reading list
- DataStore settings (theme, sort order, reminders)
- WorkManager reservation reminders with notifications
- CSV export of the reading list
- README and screenshots

## How to run
1. Clone the repository and open it in Android Studio.
2. Wait for Gradle sync to finish.
3. Run the `app` configuration on an emulator or a phone with Android 7.0 (API 24) or newer.
4. To test reminders: Settings → turn on **Reservation reminders** → allow notifications → **Send test reminder**.

## Assignments
| Week | Requirements | Where |
|---|---|---|
| 12 | 6 & 7: Architecture, UI, Navigation | MVVM, 5 tabs + detail/reserve/settings screens, `bookId`/`seatId` arguments |
| 13 | 8: REST API | Discover tab (Retrofit, Coroutines, StateFlow, Coil, 4 UI states, Retry) |
| 13 | 9: Room & DataStore | Bookings and My list (Room CRUD), Settings (DataStore) |
| 14 | 10: Advanced feature | WorkManager reminders (Option A), CSV export (Option C) |
| 14 | 11: Final integration | All features in one app, README, screenshots, commit history |