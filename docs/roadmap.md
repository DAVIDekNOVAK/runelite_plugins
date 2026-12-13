# Roadmap

The roadmap is a list of small, separately shippable steps; every step must pass
[docs/compliance.md](docs/compliance.md) before it is merged.

## v0.1 — Skeleton

- [ ] Rename the fork's package from `com.example` to `com.bosstripanalyzer`.
- [ ] Add `BossTripAnalyzerPlugin` with `@PluginDescriptor` and empty `startUp()` / `shutDown()`.
- [ ] Add `BossTripAnalyzerConfig` with a config group of `boss-trip-analyzer`.
- [ ] Update `runelite-plugin.properties` with the plugin display name and main class.

## v0.2 — Damage tracking

- [ ] Add a `HitsplatApplied` subscription that reads only hitsplats on the local player.
- [ ] Classify damage as melee, ranged, magic or other and store the totals in `TripStats`.
- [ ] Add a unit test for the hitsplat classification helper.
- [ ] Verify the plugin draws nothing and prints nothing while a trip is active.

## v0.3 — Consumables

- [ ] Track inventory contents with `ItemContainerChanged` while a trip is active.
- [ ] Count food eaten by diffing food item IDs using gameval constants.
- [ ] Count prayer potions drunk from dose changes.
- [ ] Add unit tests for the inventory diff logic.

## v0.4 — Timing and kills

- [ ] Start the trip timer from the first recorded combat event.
- [ ] Detect boss kills with `ActorDeath` and increment the kill count.
- [ ] End the trip from `ChatMessage` trip boundary messages and from the player's death.
- [ ] Measure kill duration and total trip duration with `GameTick` timestamps.

## v0.5 — Summary panel

- [ ] Add `TripSummaryPanel` that renders damage, consumables and durations from `TripStats`.
- [ ] Keep `TripSummaryPanel` hidden until the trip ends, so it is shown only after the trip ends and never during combat.
- [ ] Marshal all panel updates to the Swing event dispatch thread.
- [ ] Add a setting to open the summary automatically, defaulting to on.
- [ ] Confirm in the development client that no UI appears before the trip ends.

## v0.6 — Personal records

- [ ] Add per-boss records for best kill duration and lowest damage taken.
- [ ] Persist records through RuneLite's config or a local file via `Filepath`.
- [ ] Show the current record next to the latest result in the summary panel.
- [ ] Add unit tests for record comparison and update rules.

## v1.0 — Plugin Hub submission

- [ ] Add README screenshots and a final compliance review pass over the whole plugin.
- [ ] Update `runelite-plugin.properties` version and description for the submission.
- [ ] Submit the plugin to the RuneLite Plugin Hub and address review feedback.
- [ ] Tag the release and update `CHANGELOG.md`.
