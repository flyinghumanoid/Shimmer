---
tags: [shimmer, workflow, claude-code]
---

# Working with Claude Code

You're building Shimmer yourself with Claude Code as a pair-programmer. This vault is the source of truth for *what* to build — Claude Code is the tool for *how* to build it. Keep them in sync: when a decision changes in here, update the doc before the next coding session.

## Suggested workflow

1. **Start each work session by pointing Claude Code at the relevant note(s)** in this vault (e.g. "read Data Model.md and Tech Stack.md, then scaffold the Room entities described there"). Claude Code can read local files directly, so keep this vault in (or synced to) the same machine you're coding on.
2. **Work phase by phase**, matching [[Roadmap]] — don't ask Claude Code to build Phase 2/3 features while Phase 1 is still unstable.
3. **Update the docs when reality changes the plan.** If dogfooding MVP reveals the category list needs restructuring, update [[Data Model]] first, *then* have Claude Code make the corresponding code change — keeps the vault trustworthy as documentation, not just an initial plan that goes stale.

## Good first prompts to Claude Code (once repo exists)

- "Set up a new Android project: Kotlin, Jetpack Compose, Room, CameraX, MVVM architecture, per Tech Stack.md and Architecture.md in this repo's /docs folder."
- "Create the Room entities and DAOs for Item, Category, and Location as described in Data Model.md."
- "Build the Capture screen: camera preview → photo taken → form for name/category/location → save via ItemRepository."
- "Add SQLite FTS5 search over Item name/tags/category/location and wire up a Search screen."

## Keeping docs and code in the same place

Consider copying this vault's key docs into the Android repo itself, e.g. under `/docs`, so Claude Code has direct file access to them during sessions (rather than you pasting content in each time). Obsidian can still point at that same folder if it's on your local filesystem — one set of files, two ways to view them.

## When to update this vault vs. just talk to Claude Code

| Situation | Action |
|---|---|
| Decision changes the *what* (new feature, changed data model, changed priority) | Update the relevant note here first |
| Pure implementation detail (variable naming, which Compose component to use for a button) | Just handle it in the Claude Code session, no doc update needed |
| A Phase 2/3 idea comes up while working on Phase 1 | Add it to the relevant future-phase note or [[Roadmap]] "cross-cutting" list — don't let it derail current work |
