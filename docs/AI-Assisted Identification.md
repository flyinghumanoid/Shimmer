---
tags: [shimmer, features, phase2, ai]
---

# Phase 2 — AI-Assisted Identification

**Goal:** reduce the manual typing in [[MVP Scope]] by having the app suggest a name and category from the photo itself. The person still confirms/edits — this assists, it doesn't replace the human.

## Why this is Phase 2, not MVP

Manual entry is the fastest thing to ship and validates the core loop (capture → categorize → find). AI labeling is a layer on top once we know the data model and flows are right — no point fine-tuning suggestions for a schema that might change.

## Candidate approaches (evaluate when we get here)

| Approach | Pros | Cons |
|---|---|---|
| **On-device ML Kit (Google)** — image labeling / object detection | Free, fast, works offline, privacy-friendly | Generic labels ("bottle", "tool") not household-specific |
| **Cloud vision API (e.g. Claude/Anthropic multimodal, Google Cloud Vision)** | Much better/more specific labels, can reason about context ("this looks like a first aid item") | Needs network, has a per-call cost, sends photos off-device |
| **Custom-trained model on our own item photos** | Most accurate for *our* specific items over time | Requires a training pipeline and enough labeled data — long-term idea, not near-term |

**Likely starting point:** call a multimodal model (e.g. via the Anthropic API, since Claude Code is already in the workflow — see [[Working with Claude Code]]) with the photo, asking it to suggest a short name + best-fit category from our existing category list. Keep it a suggestion, one tap to accept or edit.

## Suggested flow once added

1. User takes photo (same as MVP)
2. App sends photo to identification service in the background
3. While waiting (or once returned), name + category fields are **pre-filled** with suggestions
4. User confirms or overrides — same save flow as before
5. If user overrides, log the correction (useful later for improving prompts/model choice, and possibly for a self-trained model down the line)

## Open questions to revisit here

- Do we ever want this to work fully offline (on-device model) as a fallback, since it's a house-wide utility?
- How do we handle items with no visually distinguishing features (e.g. "AA batteries" vs "AAA batteries")?
- Cost per call if using a paid API — worth capping/budgeting for a household app?

## Dependencies

- Stable [[Data Model]] and category list from MVP usage
- Decide on network dependency tolerance (MVP should already work fully offline — this phase introduces the first real "needs internet" moment, so make it gracefully optional)
