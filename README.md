# HostelManager — Hostel Room & Resident Allocation App

Offline Android app built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room SQLite**, **MVVM**, and **Type-Safe Navigation Compose**.

---

## Question-by-Question File Map & Changes Made

### **a) Project Setup, Gradle Sync & File Architecture**

- **a.i) App Name (`HostelManager`) in `strings.xml` / `AndroidManifest.xml` (2 Marks)**
  - **Files:**
    - `app/src/main/res/values/strings.xml` — defines `<string name="app_name">HostelManager</string>`.
    - `app/src/main/AndroidManifest.xml` — references `@string/app_name` on `<application>` and `MainActivity`.
  - **Changes made:** Verified already correct (no changes needed).

- **a.ii) Configure `libs.versions.toml` & `build.gradle.kts` (Navigation Compose, Serialization, KSP, Room: runtime, ktx, compiler) (2 Marks)**
  - **Files changed:**
    - `gradle/libs.versions.toml` — Fixed invalid Kotlin DSL lines (`alias(...) apply false`) that were inside `[plugins]`, properly declared `ksp` and `kotlin-serialization` plugins, and added `kotlinx-serialization-json` and `androidx-lifecycle-viewmodel-compose`.
    - `build.gradle.kts` — Registered `alias(libs.plugins.ksp) apply false` and `alias(libs.plugins.kotlin.serialization) apply false`.
    - `app/build.gradle.kts` — Added missing `libs.androidx.room.runtime`, `ksp(libs.androidx.room.compiler)`, `libs.kotlinx.serialization.json`, and `libs.androidx.lifecycle.viewmodel.compose`; replaced hardcoded `navigation-compose:2.8.5` with `libs.androidx.navigation.compose`.
    - `.gitignore` — Added `.kotlin` so local Kotlin compiler caches are ignored.

- **a.iii) Package Organization: `data/`, `viewmodel/`, `navigation/`, `screens/` (1 Mark)**
  - **Packages:**
    - `com.example.hostelmanager.data`
    - `com.example.hostelmanager.viewmodel`
    - `com.example.hostelmanager.navigation`
    - `com.example.hostelmanager.screens`
  - **Changes made:** Verified structure already matches the rubric.

---

### **b) Room SQLite Database & MVVM Layer**

- **b.i) `@Entity` (`HostelRoom.kt`) (2 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/data/HostelRoom.kt` — Verified `hostel_room_table` with `id: Int = 0` (`@PrimaryKey(autoGenerate = true)`), `roomNumber`, `residentName`, `monthlyRent: Double`, `roomType`, and `isOccupied: Boolean = true`. Added explanatory comments.

- **b.ii) `@Dao` (`RoomDao.kt`) (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/data/RoomDao.kt` — Verified `suspend` `insertRoom`, `updateRoom`, `deleteRoom`, and `getAllRooms(): Flow<List<HostelRoom>>` ordered by `id DESC`. Standardized SQL casing (`ORDER BY id DESC`) and added explanatory comments.

- **b.iii) `@Database` (`HostelDatabase.kt`) (2 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/data/HostelDatabase.kt` — Verified thread-safe Singleton (`@Volatile` + `synchronized` double-checked locking) `RoomDatabase`. Added explanatory comments.

- **b.iv) `ViewModel` (`HostelViewModel.kt`) (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/viewmodel/HostelViewModel.kt` — Fixed `SharingStarted.WhileSubscribed(5)` → `SharingStarted.WhileSubscribed(5000)` (5 seconds) for `allRooms: StateFlow<List<HostelRoom>>`; verified `addRoom`, `toggleOccupancy`, and `deleteRoom` use `viewModelScope.launch`; added explanatory comments.
    - `app/src/main/java/com/example/hostelmanager/viewmodel/HostelViewModelFactory.kt` — Added explanatory comments for manual `RoomDao` injection.

---

### **c) Type-Safe Navigation & Bottom Navigation Bar**

- **c.i) `NavRoutes.kt` (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/navigation/NavRoutes.kt` — Verified `@Serializable sealed class NavRoutes` with `Rooms`, `Allocate`, and `data class RoomDetail(val roomId: Int)`. Added explanatory comments.

- **c.ii) `NavGraph.kt` (4 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/navigation/NavGraph.kt` — Removed old commented-out placeholder code, added `launchSingleTop = true` when navigating to `RoomDetail(roomId)`, verified `toRoute<NavRoutes.RoomDetail>()` extraction, and added explanatory comments.
    - `app/src/main/java/com/example/hostelmanager/MainActivity.kt` — Added `popUpTo<NavRoutes.Rooms> { saveState = true }`, `launchSingleTop = true`, and `restoreState = true` on tab navigation.

- **c.iii) Material 3 Bottom `NavigationBar` in `Scaffold` (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/MainActivity.kt` — Removed old commented-out `MainActivity` block at the top of the file; verified `NavigationBar` switches between `Rooms` and `Allocate` and hides cleanly when `currentDestination?.hasRoute<NavRoutes.RoomDetail>() == true`; added explanatory comments.

---

### **d) Jetpack Compose UI, Form Validation & Persistence**

- **d.i) `RoomListScreen` (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/screens/RoomListScreen.kt` — Wrapped **Total Rooms & Occupied Count** in a Material 3 **Summary `Card`** (previously plain text), verified `LazyColumn` with `collectAsState()` and tap-to-open `RoomDetail(room.id)`, and added explanatory comments.

- **d.ii) `AllocateRoomScreen` (4 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/screens/AllocateRoomScreen.kt` — Verified `OutlinedTextField`s with `isError` / `supportingText` validation (non-empty Room No., Resident Name >= 3 chars, Monthly Rent > 0 with numeric keyboard), `RadioButton` group using `Modifier.selectable`, and Reset / Allocate Room with `Toast` & reset. Added `verticalScroll(rememberScrollState())`, `singleLine = true`, and explanatory comments.

- **d.iii) `RoomDetailScreen` (3 Marks)**
  - **Files changed:**
    - `app/src/main/java/com/example/hostelmanager/screens/RoomDetailScreen.kt` — Wrapped full room details in a Material 3 `Card`, added a `Back` button alongside **Toggle Occupied / Vacant** (updates Room) and **Delete Room** (deletes & navigates back), and added explanatory comments.

---

### **e) Working APK Generation & Emulator Execution**

- **e.i) Build Debug APK (2 Marks)**
  - Run `./gradlew assembleDebug` (or **Build > Build APK(s)** in Android Studio) to generate `app/build/outputs/apk/debug/app-debug.apk`.
- **e.ii) Emulator Execution & Persistence (3 Marks)**
  - Run on Android Emulator (AVD), allocate/toggle/delete rooms, and restart the app to verify Room SQLite persistence across restarts.
