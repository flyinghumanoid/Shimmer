---
tags: [shimmer, technical]
---

# Architecture Overview

High-level shape of the app, per [[Tech Stack]]. Kept intentionally simple for MVP.

```
┌─────────────────────────────┐
│           UI Layer          │   Jetpack Compose screens:
│  Capture / Catalog / Search │   - CaptureScreen
│                              │   - ItemDetailScreen
│                              │   - SearchScreen
│                              │   - CatalogBrowseScreen (by room/category)
└──────────────┬───────────────┘
               │ observes
┌──────────────▼───────────────┐
│         ViewModels            │   One per screen, holds UI state,
│                                │   talks only to the Repository layer
└──────────────┬───────────────┘
               │ calls
┌──────────────▼───────────────┐
│          Repository           │   Single source of truth API:
│  ItemRepository, LocationRepo,│   addItem(), findItems(query),
│  CategoryRepo                 │   getByLocation(), etc.
└──────────────┬───────────────┘
               │ reads/writes
┌──────────────▼───────────────┐
│         Room Database          │   Item / Category / Location tables
│         + FTS index            │   + local filesystem for photos
└────────────────────────────────┘
```

## Why Repository sits in the middle

This is the seam where Phase 2 (AI suggestions) and a future sync backend both plug in without touching UI code:

- **Phase 2:** `ItemRepository.suggestLabel(photo)` calls out to an identification service, returns a suggestion the ViewModel pre-fills — UI layer doesn't need to know or care whether that suggestion came from ML Kit, a cloud API, or a hardcoded guess
- **Sync backend (if added):** Repository implementation swaps from "talk to Room only" to "talk to Room + push/pull from Firestore" — ViewModels and UI are unaffected

## Folder structure (suggested starting point)

```
app/
  src/main/java/com/yourhousehold/shimmer/
    ui/
      capture/
      catalog/
      search/
      detail/
      theme/
    viewmodel/
    data/
      local/          # Room entities, DAOs, database
      repository/
      model/          # domain models used by UI/ViewModel
    di/                # dependency injection setup (e.g. Hilt)
```

## Key architectural decisions to lock in early

1. **Offline-first.** MVP must work with zero network connection — this is a house-wide utility, don't make it depend on wifi.
2. **Repository interfaces, not concrete classes**, in ViewModels — this is what makes Phase 2/3 additive instead of a rewrite.
3. **Photos stored locally, referenced by path** — don't put binary blobs in the database.

See [[Working with Claude Code]] for how to actually get this scaffolded.
