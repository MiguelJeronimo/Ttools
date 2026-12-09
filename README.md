# TibiaTools 🗡️🛡️

**TibiaTools** is a modern, feature-rich, open-source companion app for players of **Tibia Online**, built with modern Android development best practices.

---

## 📡 Data Source & API

TibiaTools is proudly powered by the **TibiaData API** ([tibiadata.com](https://tibiadata.com/)), which provides reliable, real-time data for Tibia characters, worlds, guilds, houses, highscores, creatures, spells, and news. 
- **API Website**: [tibiadata.com](https://tibiadata.com/)
- **GitHub Organization**: [github.com/TibiaData](https://github.com/TibiaData)

---

## 🚀 Key Features (v3.0.0)

- **🌍 Game Worlds (`WorldsScreen`)**: Real-time status, player online counts, load progress bars, BattlEye protection status, and filtering by PvP type and name/region.
- **🔍 Player Search (`SearchPlayerScreen`)**: Character details, high scores, equipment, account information, recent deaths, and character navigation.
- **🏰 Houses & Owners (`HousesScreen` & `HouseScreen`)**: Explore houses and guildhalls across worlds and towns, view rental details, and directly inspect the house owner's character profile.
- **🛡️ Guilds & Profiles (`GuildsScreen` & `GuildProfile`)**: Browse active guilds, member lists, and guild details.
- **🏆 Highscores (`HighScoresScreen`)**: Filter rankings by world, category, and vocation.
- **📖 Library (`LibraryScreen`)**: Comprehensive database of **Creatures** and **Spells** with detail profile views.
- **🛠️ Utility Tools (`ToolsScreen`)**:
  - **Experience Shared Calculator**: Determine party level sharing ranges.
  - **Stamina Calculator**: Track regen and bonus stamina.
  - **Blessings Calculator**: Check required blessings and cost.
- **🗺️ Tibia Maps (`TibiaMapsScreen`)**: Interactive map exploration features.
- **☕ Support & Donations**: Direct link to support the developer via Ko-fi (`https://ko-fi.com/selursan`).

---

## 🏛️ Architecture & Tech Stack

- **UI Framework**: [Jetpack Compose](https://developer.android.com/compose) with Material 3 (and Material 3 Expressive support).
- **Navigation**: Jetpack [Navigation 3 (`androidx.navigation3`)](https://developer.android.com/guide/navigation/navigation-3) with custom `NavBackStack` and type-safe `@Serializable` / `@Parcelize` routes (`HomeRoutes`).
- **Dependency Injection**: [Koin](https://insert-koin.io/) for Kotlin & Compose.
- **Networking**: [Retrofit 3](https://square.github.io/retrofit/) with Gson converter and Coroutines (`suspend` functions / `StateFlow`).
- **Asynchronous State**: Kotlin Coroutines & `StateFlow` with lifecycle-aware collection (`collectAsStateWithLifecycle`).
- **Image Loading**: [Coil 3](https://coil-kt.github.io/coil/) & Glide.

---

## 📂 Project Structure

```text
com.example.TibiaTools/
├── data/
│   ├── dto/             # Retrofit DTOs (Character, House, World, Creature, Spell, Guild, etc.)
│   ├── mapper/          # Domain model mappers
│   └── retrofit/        # TibiaData API service interfaces
├── domain/
│   ├── model/           # Clean architecture domain models
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Business logic use cases
└── presentation/
    ├── components/      # Reusable Compose UI components (Cards, Chips, Drawers, Fields)
    ├── routes/          # Navigation 3 type-safe routes (HomeRoutes, AppRoute)
    ├── screens/         # Feature screens (Home, Worlds, Library, Houses, Tools, Search, About)
    ├── theme/           # Material 3 Theme & ColorScheme
    └── viewmodel/       # ViewModels managing UIState & StateFlow
```

---

## 🛠️ Build & Run

1. Clone the repository.
2. Open the project in **Android Studio** (Koala or newer recommended).
3. Run Gradle Sync.
4. Run or debug on an emulator or physical device (`app:assembleDebug`).

---

✨ *Tibia is a trademark of CipSoft GmbH. This app is a fan-made companion tool powered by the TibiaData API.*
