---
tags: [shimmer, features, future, nfc]
status: in progress
---

# Container Tags (RFID/NFC stickers)

**Goal:** stick a tag on a box, bin or drawer, then tap the phone to it to see everything inside without opening it, and tap it while putting something away so the location fills itself in. Builds on [[MVP Scope]] and [[Data Model]]; independent of [[AI-Assisted Identification]].

## First, check which kind of tags these are (confirmed: NFC)

Phones can only read **NFC** tags: 13.56 MHz, usually labeled *NTAG213/215/216*, *MIFARE*, *ISO 14443A* or *"NFC"*. Many stickers sold as "RFID" are actually NFC and will work.

**UHF RFID** stickers (860–960 MHz, often labeled *UHF*, *EPC Gen2* or *ISO 18000-6C*) can't be read by any phone. They need a separate handheld reader. If the stickers are UHF, this plan needs a different design built around an external reader. Check the packaging before any work starts.

The rest of this note assumes NFC.

**What NFC can and can't do:**
- Range is about 1–4 cm. The phone has to touch the tag; it can't scan a room or find a box it isn't touching. "Which box is the drill in?" stays a search question. Tags answer "what's in *this* box?"
- Metal containers and liquids block or weaken the signal. Put tags on cardboard or plastic, or use on-metal tags for toolboxes.
- Tags are cheap and passive, with no battery, so they last as long as the sticker does.

## How it fits the data model

A tagged box is already a **Location** in Shimmer: `room` + `storageUnit` ("Garage → Red toolbox"). Rather than a new Container entity, give Location a tag:

| Field | Type | Notes |
|---|---|---|
| `tagId` | text, nullable, unique | The tag's hardware serial number (UID), hex. Null for untagged locations. |

Why not a separate Container entity:
- Items already belong to one location, so "what's in this box" is the existing items-by-location query.
- **Moving a box** (garage → attic) is one edit to that location's room, and every item inside follows automatically.
- Nested containers (box inside a cabinet) aren't needed yet. Revisit if real use shows they are.

**This is the first schema change since v1**, so per `CLAUDE.md` it needs:
- a Room migration to v2 (`ALTER TABLE locations ADD COLUMN tagId TEXT` plus a unique index)
- the new schema JSON committed
- a migration test

Backups: add `tagId` to locations in `catalog.json`. Older backups lack the field and import with no tags, so the backup format version can stay at 1.

## What gets written to the tag

Two ways to recognize a tag:

1. **UID only:** read the tag's built-in serial number. Works with any tag, including read-only ones, but the phone only notices the tag while Shimmer is open on screen.
2. **Write a Shimmer record to the tag:** a link like `shimmer://location/<id>` plus an Android "open with Shimmer" record. Tapping the box then **opens Shimmer from anywhere**, even with the phone just unlocked on its home screen.

**Recommendation:** do both. Write the Shimmer record so a tap opens the app straight to the box's contents, and store the UID as the database key, since UIDs can't be edited and survive a tag being overwritten by another app. Lock the tag after writing only once linking has proven reliable, because locking is permanent.

## Flows

1. **Look inside a box** (the main one): tap the phone to the box. Shimmer opens a **Location screen** listing what's inside (photos, names, quantities), with Add item and Edit location buttons.
2. **Put something away:** in the add/edit form, tap the box. Room and shelf fill in from the tag, so no typing. Extends the existing one-tap chips.
3. **Link a tag:** tap an unlinked tag. Shimmer asks which location it's for: pick an existing one or create one ("Attic → Christmas box 2"). It then writes the tag and saves the UID. Relinking or unlinking happens from the Location screen.
4. **Unknown tag** (blank, or written by another app): same as linking. Never overwrite a tag that holds another app's data without asking first.

The Location screen also fills a current gap: there's no way yet to see "everything in the red toolbox" except the room filter on the home screen.

## Implementation sketch

- **Android:** `NfcAdapter.enableReaderMode` while Shimmer is in front. An `NDEF_DISCOVERED` intent filter for the `shimmer://` scheme lets taps from outside the app open it. Writing uses `Ndef` / `NdefMessage` (`NdefRecord.createUri` + `NdefRecord.createApplicationRecord`).
- **Manifest:** `android.permission.NFC` (granted automatically, no prompt) and `uses-feature android.hardware.nfc` with `required="false"`, so phones without NFC still install the app and simply don't show tag features.
- **Offline:** fully offline. No network, accounts or cost.
- **Architecture:** NFC events are turned into location ids in one small class; ViewModels go through the location repository like everything else (`LocationRepository.findByTag`, `linkTag`).
- **Testing:**
  - The Android emulator has no NFC, so tag reading and writing must be tested on a real phone with real stickers.
  - Link parsing and the migration can be unit- and instrumentation-tested.

## Rough size and order

Medium: about the same as the backup feature. Suggested order, each step shippable on its own:

1. Location screen (items in a location, edit location). Useful even without tags.
2. Schema v2 with `tagId`, migration and backup field.
3. Link a tag + tap-to-open when Shimmer is in front (UID).
4. Write the Shimmer record so a tap opens the app from anywhere.
5. Tap-to-fill location in the add/edit form.

## Open questions

- ~~Which tags are they?~~ Confirmed NFC.
- How many boxes, and do boxes go inside other boxes? That decides whether a Location tag is enough or nested containers are needed.
- Should tapping a box while it's on screen also offer "mark everything in here as moved to …"? Probably unnecessary, since editing the location's room already does that.
