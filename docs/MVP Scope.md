---
tags: [shimmer, features, mvp]
---

# MVP Scope (Phase 1)

**Platform:** Android only
**Identification:** Fully manual — you name and categorize the item yourself. No AI in this phase. See [[AI-Assisted Identification]] for what gets layered on later.

## Core user flows

### 1. Add an item ("put it away")
1. Open app → tap capture
2. Take a photo (CameraX) — optionally take a couple angles
3. Type a **name** (e.g. "Bandaids", "3/8" drill bit set")
4. Pick or create a **category** (e.g. First Aid, Tools, Cleaning Supplies, Project Materials)
5. Pick or create a **location** (e.g. "Hall Closet — top shelf", "Garage — red toolbox")
6. Optional: quantity, notes, tags (e.g. "kids", "kitchen", "camping")
7. Save → item appears in the catalog

### 2. Find an item ("I need it")
1. Open app → tap search
2. Type a query (item name, category, or tag — fuzzy match)
3. Results show photo + name + **location** + last-updated date
4. Tap result for full detail (photo, notes, quantity, history)

### 3. Browse / manage catalog
- Browse by category or by location ("what's in the garage?")
- Edit or delete an item
- Mark an item as "used up" / archive without fully deleting (keeps history)

## MVP data captured per item

See [[Data Model]] for the full schema, but at minimum:

- Photo(s)
- Name
- Category
- Location (structured: Room → Storage unit → optional shelf/bin)
- Quantity (optional, default 1)
- Notes (optional free text)
- Tags (optional, freeform)
- Created/updated timestamps

## Explicitly out of scope for MVP

- AI/ML label or category suggestions
- Barcode/product database lookup
- AR/VR wayfinding
- Multi-user real-time sync conflict handling (single shared DB is fine to start — see [[Tech Stack]])
- Notifications/reminders (e.g. low stock)

## Definition of done for MVP

A household member can, without help, log 10 real items in under 3 minutes total, and successfully find 5 of them again by search a day later.
