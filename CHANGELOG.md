# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Unit tests for the pure helpers: kill message parser, consumable classifier, trip
  tracker and personal record keys and formatting.
- Plugin skeleton in `com.bosstripanalyzer` with the plugin, config, trip model and an
  empty summary panel; no functionality yet.
- `KillMessageParser` recognises the boss kill count and fight duration messages and
  logs them at debug level.
- `TripTracker` keeps the current trip: it starts with the first damage taken by the
  player and ends on logout or when the trip is reset from the config.
- Damage taken is summed per kill and per trip, and a kill message increments the kill
  count.
- Food eaten and potion doses drunk are counted from the eat and drink messages.
- A sidebar panel shows the trip totals after a kill; it opens after the kill and blanks
  itself while the player is fighting, so no numbers are readable during combat.
- The fastest kill per boss is stored through the config manager, marked in the panel
  and optionally announced in chat after the kill when enabled.
- Project documentation: README, architecture, compliance, roadmap, contributing.
- Repository tooling: continuous integration, issue and pull request templates, and
  agent skills.

## [0.1.0] - 2026-12-13

### Added

- Initial project state, forked from `runelite/example-plugin`, as the starting
  point of the Boss Trip Analyzer plugin.

[Unreleased]: https://github.com/DAVIDekNOVAK/runelite_plugins/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/DAVIDekNOVAK/runelite_plugins/compare/...v0.1.0
