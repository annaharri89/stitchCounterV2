# Compose upgrade for drag-to-reorder

Status: applied in the working tree (uncommitted), pending device testing.

## Why

Dragging a library card to the top (or any card at the top edge of the viewport) made the displaced
card jump: to the right position, back up, then settle. Confirmed by disabling the item placement
animation: without it the card snapped once and stayed, so the animation started from a jumped position.

## Cause

- `LazyColumn` / `LazyVerticalGrid` keep their first visible item in place by key when items reorder.
- `sh.calvin.reorderable` 2.2.0 cancelled that with a forced `scrollToItem(...)` whenever the dragged
  item or its target was the first visible item (library issue #4). Placement animation then started
  from the jumped position.
- `sh.calvin.reorderable` 2.4.0 uses `requestScrollToItem(...)` instead (verified in its source).

## What changed

- `gradle/libs.versions.toml`: Compose BOM 2024.04.01 -> 2024.09.03 (foundation 1.7.3, Material 3 1.3.0),
  `reorderable` 2.2.0 -> 2.4.0. Kotlin stays 2.0.21 (2.4.0 depends on kotlin-stdlib 2.0.21).
- `LibraryProjectRow.kt`, `NoteRowComponents.kt`: `AnchoredDraggableState` now takes `snapAnimationSpec` +
  `decayAnimationSpec` (`rememberSplineBasedDecay`).
- Same files: `currentValue` -> `settledValue`. In foundation 1.7 `currentValue` changes as soon as a drag
  passes an anchor, so using it would flip the delete guard and tap-to-reset mid-swipe.
- A zero-height "anchor" item workaround was tried first and dropped once the upgrade made it unnecessary.

## Restoring the Material 3 1.2 look

Material 3 1.3 changed default colors and stopped tinting components with tonal elevation, which
changed backgrounds, cards, the tab bar and progress bars. Measured from before/after screenshots:
page/sheet `#FFFBFE` -> `#FDF8FF`, light card `#F2F1F2` -> flat, tab bar `#F0EFEF` -> lavender.

- `ui/theme/Material12Surfaces.kt`: `withMaterial12Surfaces` pins the 1.2 surface/background/outline/inverse
  roles and sets `surfaceContainerLow/Container/High` to the old tonal elevation tints (1/3/6dp) and
  `surfaceContainerHighest` to `surfaceVariant`. Applied once in `StitchCounterV3Theme`.
- `elevatedCardContainerColor()` restores the card tint for cards that use `surface` with 2dp elevation
  (`Card` ignores tonal elevation in 1.3): library project row, note row, unselected theme option card.
- `StitchLinearProgressIndicator`: no gap, no end dot, butt caps, `surfaceVariant` track (1.3 defaults changed).
- `Material12SurfacesTest` checks the restored colors against the values measured in the screenshots.
- Not verified on screen: dialogs, dropdown menu, snackbar, bottom sheets in dark theme, other themes.
- To adopt the 1.3 look later: delete `withMaterial12Surfaces`, the two card helpers and the progress wrapper.

## Device test checklist

Reorder
- Drag a card to the very top: displaced card must not bounce.
- Drag mid-list so the card at the top edge of the viewport is involved: no bounce.
- Repeat in landscape (grid), Ascending/Descending/Custom, and drag the same card repeatedly.
- Undo snackbar still appears on the auto-switch to Custom.

Swipe (behaviour changed in foundation 1.7)
- Library and Notes: swipe to reveal delete, tap delete, tap row while revealed (resets), swipe back,
  fling quickly, enter multi-select.

Material 3 1.3 visual changes (compare against v-previous build)
- Backgrounds/cards/drag strip in every theme, light and dark (surface defaults changed).
- Delete and new-project dialogs, bottom tab bar / side rail, sort menu, settings switches,
  row progress bars and loading spinner (new gap + stop indicator), note text field.

## If the jump is still there

Check `moveItems` in the `reorderable` 2.4.0 source and consider a zero-height non-reorderable first
list item so no project is ever the first visible item at the top.
