---
tags: [shimmer, technical, data]
---

# Data Model

Designed for the [[MVP Scope]] first, with fields left room to grow into [[AI-Assisted Identification]] and [[AR-VR Wayfinding]] without a schema rewrite.

> **As built (Phase 1):** search is in-memory (`ItemSearch`), not an FTS5 table, so there is no
> `SearchIndex` entity. A household catalog is small enough that filtering in memory is simpler
> and more forgiving (multi-word, punctuation-insensitive). `reference_photo_uri`,
> `anchor_coordinates` and `suggested_name` exist in the schema but are unused.

## Entities

### `Item`
| Field | Type | Notes |
|---|---|---|
| id | UUID | primary key |
| name | text | user-entered (Phase 1) or AI-suggested + confirmed (Phase 2) |
| photo_uris | list\<string\> | local file paths, 1+ photos per item |
| category_id | FK → Category | |
| location_id | FK → Location | |
| quantity | int | default 1 |
| notes | text, nullable | |
| tags | list\<string\>, nullable | freeform |
| status | enum | `active`, `archived` (used up / no longer own) |
| suggested_name | text, nullable | Phase 2: what AI suggested, if different from confirmed name — useful for improving suggestions later |
| created_at / updated_at | timestamp | |

### `Category`
| Field | Type | Notes |
|---|---|---|
| id | UUID | |
| name | text | e.g. "First Aid", "Tools", "Cleaning Supplies", "Project Materials" |
| icon/color | optional | for quick visual scanning in-app |

Seed with a starter list, but always allow creating new categories inline during item capture — don't make people leave the flow.

### `Location`
| Field | Type | Notes |
|---|---|---|
| id | UUID | |
| room | text | e.g. "Garage", "Hall Closet", "Kitchen" |
| storage_unit | text, nullable | e.g. "Red toolbox", "Top shelf", "Pantry — 2nd shelf" |
| detail | text, nullable | e.g. "left bin" |
| reference_photo_uri | string, nullable | photo of the storage spot itself — cheap early step toward [[AR-VR Wayfinding]] |
| anchor_coordinates | struct, nullable | **future field, unused in MVP** — reserved for Phase 3 spatial anchors |

Display as a single human-readable string (e.g. "Garage → Red toolbox → left bin") but keep the parts structured so we can filter/browse by room later.

### `SearchIndex` (derived, not user-facing)
A simple full-text index over `Item.name`, `Item.tags`, `Category.name`, and `Location` fields so search in [[MVP Scope]] is fast and fuzzy-tolerant (e.g. SQLite FTS5 if using Room/SQLite — see [[Tech Stack]]).

## Relationships

```
Category 1---* Item *---1 Location
```

- One category has many items
- One location has many items
- An item belongs to exactly one category and one location (at least in MVP — revisit if "multi-location" items like a shared toolset become common)

## Why this shape

- Keeps `Item` lean — everything AI/AR-related is either nullable or a separate future concern, so Phase 1 ships without carrying weight it doesn't need yet
- `Location` being structured (not just a free-text string) is what makes "browse by room" and eventual AR anchors possible without a migration
