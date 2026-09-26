---
tags: [shimmer, technical]
---

# Tech Stack

**Context:** Android-only for now ([[MVP Scope]]), built by you + Claude Code (see [[Working with Claude Code]]). Optimizing for something a small team (you) can realistically ship and maintain, that also doesn't block the [[AR-VR Wayfinding]] future (which needs ARCore, Android-native).

## Recommended MVP stack

| Layer | Choice | Why |
|---|---|---|
| Language | **Kotlin** | Standard modern Android language; best support in Android Studio and from Claude Code |
| UI toolkit | **Jetpack Compose** | Modern declarative UI, much faster to iterate on than legacy XML views, good camera/permission ecosystem support |
| Camera capture | **CameraX** | Google's recommended camera library; handles device fragmentation well |
| Local database | **Room** (SQLite wrapper) | Matches the [[Data Model]] relational shape directly; supports FTS for search; fully offline, no dependency on network |
| Photo storage | Local app-private storage (filesystem), paths referenced in Room | Keep it simple for MVP — no cloud storage needed yet |
| Search | **SQLite FTS5** via Room | Fast fuzzy/full-text search over item name, tags, category, location without extra infra |
| Architecture pattern | **MVVM** (ViewModel + Repository) | Standard, well-supported pattern for Compose apps, keeps data layer swappable later (e.g. if sync gets added) |

## Multi-user / family access

Since multiple household members will want to log and search items, decide early between:

1. **Shared device(s) only, single local DB** — simplest, zero sync complexity, works day one. Good MVP starting point if most logging happens from 1-2 shared phones/tablets.
2. **Multi-device sync** (e.g. Firebase Firestore, or a lightweight self-hosted sync backend) — needed if each family member wants this on their own phone and expects it to stay in sync.

**Recommendation:** ship MVP as option 1 (local-only) to validate the core flows fast, then evaluate Firestore (or similar) as the sync layer once the app is proven useful — it's a swap-in for the Repository layer, not a rewrite, if MVVM is used from the start.

## Phase 2 addition (when we get there)

- Networking client (e.g. Retrofit or Ktor) to call an identification API — see [[AI-Assisted Identification]]

## Phase 3 addition (when we get there)

- **ARCore** SDK, likely as a separate module/companion app given its different footprint — see [[AR-VR Wayfinding]]

## Explicitly deferred decisions

- Cloud sync provider choice
- CI/CD or Play Store distribution (probably sideload/internal testing only, given this is a family tool, unless that changes)
