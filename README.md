# Shimmer

> Never lose the bandaids, the tape measure, or your sanity again.

Shimmer is a household inventory app: photograph an item, tag where it lives, and search for it
later instead of tearing the house apart. Android-only for the MVP, built with Kotlin, Jetpack
Compose, Room, and CameraX.

## Status

Phase 1 features are built and running; next is dogfooding with real household items:

- **Add item**: the camera opens first, then name, category, room, shelf/bin, quantity, tags and
  notes. Category, room and shelf default to the last ones used, and typing a new one creates it
  on save.
- **Search**: multi-word and punctuation-insensitive (`band aid`, `bandaids` and `Band-Aids` all
  match), across name, category, location, tags and notes.
- **Browse**: filter chips by category and by room, on the same home screen as search.
- **Detail**: photos, where it lives, edit, "Used up" (archive, keeps history), delete.
- **Backup**: ⋮ menu on the home screen exports the whole catalog and photos to a `.zip`
  (`catalog.json` + `photos/`) anywhere the system file picker can save, and imports one back.
  Import merges and never deletes: categories and locations match by name, and the most recently
  edited copy of an item wins.

## Stack

See [docs/Tech Stack.md](docs/Tech%20Stack.md) and [docs/Architecture.md](docs/Architecture.md)
for the full rationale.

- Kotlin + Jetpack Compose (Material 3)
- Room (SQLite) for local storage, CameraX for capture
- MVVM with a Repository layer (`data/repository`) sitting between ViewModels and Room — this is
  the seam Phase 2 (AI-assisted ID) and any future sync backend plug into
- Hilt for dependency injection

## Project layout

```
app/src/main/java/com/flyinghumanoids/shimmer/
  ui/            Compose screens (home = search + browse, editor + camera, detail), theme, nav host
  data/
    local/       Room entities, DAOs, database, type converters
    repository/  Repository interfaces + impl, ItemSearch (pure, unit-tested)
    photo/       Photo file storage (filesDir/photos)
    backup/      Export/import (.zip), BackupMerge (pure, unit-tested)
    model/       Domain models used by UI/ViewModel, entity<->domain mappers
  di/            Hilt modules
```

## Docs

`/docs` is a snapshot of the planning notes from the Obsidian vault (`Projects/Shimmer/...`) —
Data Model, Architecture, Roadmap, MVP Scope, etc. The vault stays the source of truth; when a
decision changes there, re-sync the relevant file here. See
[docs/Working with Claude Code.md](docs/Working%20with%20Claude%20Code.md) for the intended
workflow.

## Building

```
./gradlew assembleDebug
./gradlew test
```

Requires JDK 17+ and the Android SDK (compileSdk/targetSdk 37, minSdk 26). Open in Android Studio
for the easiest first run.

## License

[MIT](LICENSE) © 2026 flyinghumanoid
