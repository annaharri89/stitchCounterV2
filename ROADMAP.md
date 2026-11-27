# Roadmap

High-level direction for Stitch Counter. Details for toolchain work live in linked docs.

## Now

- Stats screen (usage from Room data)
- Global switch for counter orientation in double counter

## Next

- Predictive back (manifest flag, smoke-test back-to-home, tighten always-on `BackHandler`s / sheets)
- Stash tab — spike whether people with existing Ravelry accounts can download their current stash into local storage. Private stash needs Ravelry OAuth (not an in-app account system). Keep stash usable fully offline after import; signing in would be optional and only for that pull.
- Accessibility polish (TalkBack / font scale gaps)
- AGP 9+ / Play R8 resource shrinking — [docs/agp-9-upgrade.md](docs/agp-9-upgrade.md)

## Later

- Broader Ravelry integration only if the stash spike is worth keeping

## Chores

- Dedupe counter `loadProject` / `ON_RESUME` reload when opening from the library (`BottomSheetManager`)
- Device-test the Compose 1.7 / Material 3 1.3 / `reorderable` 2.4 upgrade and commit it — [docs/compose-upgrade-for-reorderable.md](docs/compose-upgrade-for-reorderable.md)

## Shipped (recent)

- Row and repeat counter
- Haptics
- Dedicated notes tab
