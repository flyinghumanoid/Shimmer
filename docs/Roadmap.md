---
tags: [shimmer, roadmap]
---

# Roadmap

## Phase 1 — MVP (Android, manual entry) ✅ complete
Reference: [[MVP Scope]], [[Data Model]], [[Tech Stack]], [[Architecture]]

- [x] Scaffold Android project (Kotlin + Compose + Room + CameraX)
- [x] Define Room entities/DAOs for Item, Category, Location
- [x] Build Capture flow (photo → name → category → location → save)
- [x] Build Search flow (in-memory search → results list → detail view)
- [x] Build Catalog browse (by room, by category)
- [x] Seed a starter category list
- [x] Build in Android Studio and fix any compile errors
- [x] Run `./gradlew test` (search unit tests)
- [x] Test camera capture on a real phone
- [x] Internal dogfood: log 20-30 real household items
- [x] Fix friction points found during dogfooding. Biggest one left, typing item names, moves to Phase 2
- [x] **Milestone: daily-usable MVP**

## Container Tags (NFC), in progress
Reference: [[Container Tags]]

- [x] Confirm the stickers are NFC (13.56 MHz), not UHF RFID
- [ ] Location screen: items in a location, edit location
- [ ] Schema v2: `tagId` on Location + migration + backup field
- [ ] Link a tag; tap a tag to open the box's contents
- [ ] Write a Shimmer record to tags so a tap opens the app from anywhere
- [ ] Tap a tag in the add/edit form to fill in the location
- [ ] **Milestone: tap a box, see what's inside without opening it**

## Phase 2 — AI-Assisted Identification
Reference: [[AI-Assisted Identification]]

- [ ] Decide identification approach (on-device vs. cloud API)
- [ ] Add network layer + suggestion call after photo capture
- [ ] Pre-fill name/category fields with suggestion, confirm/edit UX
- [ ] Log correction data (suggested vs. confirmed) for future tuning
- [ ] **Milestone: suggestions save meaningful typing time without getting in the way**

## Phase 3 — AR/VR Wayfinding
Reference: [[AR-VR Wayfinding]]

- [ ] Add `reference_photo_uri` usage to location detail (static photo of the spot) — no AR yet
- [ ] Prototype ARCore integration in a standalone test module
- [ ] Add anchor coordinates to Location model, capture during location creation
- [ ] Simple compass/arrow guidance (non-live-camera)
- [ ] Live AR camera overlay with path rendering
- [ ] **Milestone: point phone at a room, get a path to the item**

## Cross-cutting / revisit periodically

- [ ] Multi-device sync decision (see [[Tech Stack]]) — revisit once MVP is proven useful across more than one device
- [x] Backup/export of the catalog: manual export/import of a .zip (catalog.json + photos) via the system file picker; import merges, never deletes
- [ ] Automatic backups (e.g. scheduled export to a folder or a machine on the home network): revisit after dogfooding
- [ ] Notifications (e.g. "you archived Bandaids as used up — restock?") — not scoped yet, park it here

## Sequencing notes

- Don't start Phase 2 until Phase 1's data model has survived real usage — categories and location structure will likely need adjusting after dogfooding
- Don't start Phase 3 hardware/SDK work until Phase 2 is stable — ARCore is a big enough lift that it deserves undivided attention
