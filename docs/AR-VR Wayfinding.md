---
tags: [shimmer, features, phase3, ar, vr]
---

# Phase 3 — AR/VR Wayfinding

**Goal:** point your phone/Android device and get a guided path overlay to (a) where an item is, when retrieving it, or (b) where an item should go, when putting it away.

This is explicitly the long-term, exploratory phase — don't start here, don't let it block Phase 1 or 2 design decisions. Noted now so [[Data Model]] and [[Architecture]] don't paint us into a corner.

## What "AR path guidance" actually requires

1. **A spatial map of the house** — not just "Room → Shelf" labels (fine for search), but actual coordinates/anchors within a room
2. **Device localization** — knowing where the phone/camera currently is within that map, in real time
3. **Path rendering** — drawing a route (arrow, line, breadcrumb trail) over the live camera feed from current position to target location

## Realistic technical building blocks (Android)

| Piece | Likely tool |
|---|---|
| AR camera + tracking | **ARCore** (Google's AR framework for Android) — handles motion tracking, environmental understanding, light estimation |
| Spatial anchors per location | ARCore **Cloud Anchors** or **Geospatial API** — lets you save a real-world point (e.g. "top shelf, hall closet") and re-find it later, even across sessions/devices |
| Path/route rendering | Custom overlay using ARCore's `Anchor` + `Plane` detection, or a game-engine layer (Unity with ARCore XR plugin is a common pattern for this rather than hand-rolling in native Android) |
| Indoor "map" | No true GPS indoors — this is really a set of per-room anchor points + relative paths, not full indoor SLAM mapping (that's a much bigger project) |

**Note on "VR":** true VR (headset, fully virtual environment) isn't quite the right fit for "find a physical object in my actual house" — what's being described is **AR** (augmenting the live camera view), which the phrase "using camera as well" in the original ask confirms. Worth aligning on that terminology early so we're scoping the right technology (ARCore, not a VR headset SDK).

## A realistic MVP-of-this-phase (not full wayfinding)

Rather than jumping straight to live turn-by-turn AR:

1. **Step 1:** When viewing an item's location in the app, show a static photo of that storage spot (taken once when the location was created) — "here's what to look for," zero AR needed
2. **Step 2:** Add a simple **room-level compass/arrow** ("Living Room → 12 ft, bear left") using stored anchor coordinates, no live camera overlay yet
3. **Step 3:** Layer in a live ARCore camera overlay with a path/arrow once Step 2's data model is proven out

## Dependencies before this phase can meaningfully start

- Every [[Data Model|location]] needs real spatial coordinates or at least a per-room anchor, not just text like "hall closet"
- A settled MVP + Phase 2 in daily use, so we know the location data is trustworthy
- A decision on whether this lives in the same app or as a companion app/module (likely companion, given ARCore's different dependency footprint)

## Open questions

- Anchors drift over time — how do we handle re-calibration as ARCore cloud anchors expire or the house layout changes?
- Is this ever worth it for small/frequently-moved items vs. just for big/static storage locations (garage, closets)?
