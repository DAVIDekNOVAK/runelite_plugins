# Roadmap

The roadmap is a list of small, separately shippable steps; every step must pass
[docs/compliance.md](docs/compliance.md) before it is merged.

## v0.1 — Skeleton

- [x] Rename the fork's package from `com.example` to `com.bosstripanalyzer`.
- [x] Add `BossTripAnalyzerPlugin` with `@PluginDescriptor` and empty `startUp()` / `shutDown()`.
- [x] Add `BossTripAnalyzerConfig` with a config group of `bosstripanalyzer`.
- [x] Update `runelite-plugin.properties` with the plugin display name and main class.

## v0.2 — Trip analysis MVP

- [x] Parse `Your <boss> kill count is: N` and `Fight duration: ...` game messages in a
  `KillMessageParser` with no `Client` dependency.
- [x] Track the current trip in a `TripTracker`: start on the first hitsplat on the
  player, end on logout or a manual reset from the config.
- [x] Sum damage taken from the local player's hitsplats, per kill and per trip.
- [x] Count food and potions from the eat and drink messages for the trip; the
  per-kill split is deferred to v0.3.
- [x] Show the summary in the sidebar panel once a kill ends.
- [x] Keep the summary hidden while a boss is alive, and marshal every panel update and
  the panel opening to the Swing event dispatch thread.
- [x] Store the fastest kill per boss through `ConfigManager` and mark a new record in
  the summary.

## v0.3 — Damage by attack type

- [ ] Classify damage as melee, ranged, magic or other and store the totals in `TripStats`.
- [ ] Split the summary into one row per attack type.
- [x] Add unit tests for `KillMessageParser`, `ConsumableCounter`, `TripTracker` and
  `PersonalRecordStore` key and duration formatting.

## v1.0 — Plugin Hub submission

- [ ] Add README screenshots and a final compliance review pass over the whole plugin.
- [ ] Update `runelite-plugin.properties` version and description for the submission.
- [ ] Submit the plugin to the RuneLite Plugin Hub and address review feedback.
- [ ] Tag the release and update `CHANGELOG.md`.
