# Shimmer: guidance for Claude Code

Android household-inventory app for an ADHD-friendly family. Read `docs/` for the product intent before changing behavior.

## Principles

- **Friction is the enemy.** Logging an item should take ~10 seconds. Prefer prefilled defaults and one-tap chips over extra fields or dialogs.
- **Offline-first.** MVP must work with no network. Nothing in Phase 1 may require internet.
- **ViewModels talk to repository interfaces only** (`data/repository`), never to Room/DAOs directly. Phase 2 (AI suggestions) and any sync layer plug in at the repository.
- Photos are files under `filesDir/photos` (`PhotoStorage`), referenced by path. Never store image bytes in the database.

## Stack

Kotlin, Jetpack Compose (Material 3), Room, CameraX, Navigation Compose, Hilt. MVVM. AGP 9 compiles Kotlin itself, so there is no `kotlin-android` plugin. Photos are decoded by `ui/components/PhotoImage` (no image library).

## Scope

- Phase 1 (current): manual entry, search, browse. See `docs/MVP Scope.md`.
- Phase 2: AI-suggested name/category (`ItemEntity.suggestedName` is reserved). Don't start until Phase 1 is dogfooded.
- Phase 3: ARCore wayfinding (`LocationEntity.referencePhotoUri` and `anchorCoordinates` are reserved).

## Conventions

- Room schema is exported to `app/schemas/` and committed. Any entity change bumps the database version and needs a migration; commit the new schema JSON with it.
- Search is in-memory (`ItemSearch`); keep it pure and covered by `ItemSearchTest`.
- When a product decision changes, update the matching note in `docs/` (and the Obsidian vault) in the same change.
