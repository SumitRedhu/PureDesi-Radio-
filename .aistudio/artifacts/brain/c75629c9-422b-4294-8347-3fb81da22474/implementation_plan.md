# Station Selection Screen Refactoring: Pinned Controls with Nested Weight LazyColumn

Refactored the station selection screen architecture to pin the search bar and filter controls at the top while allocating the entire remaining flexible viewport space to a natively scrollable `LazyColumn` via nested `Modifier.weight(1f)`. This layout maintains instant access to search and filters while ensuring multiple station cards remain visible and fluidly scrollable even under maximum system text scaling.

---

## 1. Architecture Overview

### The Solution: Pinned Controls + Nested Weights
- **Pinned Header & Mode Switcher**:
  - Ultra-compact, single-line header with title and quick actions (Zen Mode, Equalizer, Add Stream).
  - Compact mode segmented tabs ("Library (X)" vs "1,000+ Online").
- **Pinned Search & Filter Component Section**:
  - Curated Library Tab: Compact search field (`singleLine = true`), Filter & Regions trigger button row, and quick regional scrollable chips pinned directly above the list.
  - Online Directory Tab: Online search field, country directory picker, and genre/preset tag chips pinned directly above the list.
- **Nested Weight LazyColumn (`Modifier.weight(1f)`)**:
  - `LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f))` takes up 100% of the remaining flexible vertical space.
  - Ensures a strictly bounded height for Compose's virtualization engine, enabling smooth native fling and momentum scrolling.
  - Padding adjusted from 120dp down to 16dp at the bottom, recovering over 100dp of usable vertical space.
- **Font Scaling Guardrails & Resilient Layouts**:
  - `TarangTheme` clamps font scale (`currentDensity.fontScale.coerceIn(0.85f, 1.25f)`), allowing enlarged accessibility text while preventing UI controls from exceeding standard component bounds.
  - Station card titles and descriptions use `maxLines = 1` with `TextOverflow.Ellipsis`.

---

## 2. Layout Structure

```
Column(modifier = Modifier.fillMaxSize().background(SlateBlack))
│
├── Compact Top Header (34dp icons + title)              [Pinned]
├── Segmented Mode Tabs (Library vs 1,000+ Online)       [Pinned]
│
├── Pinned Controls Column:                              [Pinned]
│   ├── Search OutlinedTextField (single-line)
│   ├── Filter & Regions trigger + Reset button
│   └── Regional Filter Chips (horizontal scroll)
│
└── LazyColumn(Modifier.fillMaxWidth().weight(1f))       [Takes All Flexible Space]
    ├── Station Card 1
    ├── Station Card 2
    ├── Station Card 3
    └── ... (smooth native scrolling)
```

---

## 3. Verification & Results

- **Compilation**: `compile_applet` passed cleanly.
- **Unit & Robolectric Tests**: `gradle :app:testDebugUnitTest` executed with 33 tasks (5 executed, 28 up-to-date, BUILD SUCCESSFUL in 21s). All tests passed.
- **User Experience**: Multiple channel cards are visible at once, search and filters remain immediately accessible at the top, and scrolling is native and fluid even at maximum text scale.
