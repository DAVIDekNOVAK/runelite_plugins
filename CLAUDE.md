@AGENTS.md

# Boss Trip Analyzer — session brief

RuneLite plugin that summarizes a boss trip **after** it has ended: damage taken by
attack type, food and prayer potions used, kill and trip duration, personal records.
A review tool, not a combat helper. `AGENTS.md` holds the upstream rules.

## The one hard rule

During combat the plugin only records silently. Any display - overlay, panel, chat,
sound - is allowed only after the kill or the trip has ended. Never add prayer,
timing, counter or where-to-stand indicators; read
[docs/compliance.md](docs/compliance.md) before touching combat data.

## Layout

- Package `com.bosstripanalyzer`; the `com.example` code is a fork leftover.
- `BossTripAnalyzerPlugin` - `@PluginDescriptor`, lifecycle, subscriptions.
- `BossTripAnalyzerConfig` - config items, group `boss-trip-analyzer`.
- `TripStats` - trip data collected during combat.
- `TripSummaryPanel` - Swing panel shown after the trip; overlay optional.
- `BossTripAnalyzerPluginTest` - manual dev-client launcher with `main()`.
- Read [docs/architecture.md](docs/architecture.md) and
  [docs/roadmap.md](docs/roadmap.md) before implementing a feature.

## Build

Java 11 + Gradle: `./gradlew build`, `./gradlew run`, `./gradlew shadowJar`. There is no
JDK on this machine: never claim a build or a test passed, ask the user to run it.

## Work

- Never commit to the default branch (main/master); use `feat/...`, `fix/...`,
  `docs/...`, `ci/...` or `chore/...`.
- Small commits, one logical change each, Conventional Commits, imperative subject
  under ~72 characters, body explains why.
- Commit and push with the `commit-push` skill (added in a later phase; until then
  follow [CONTRIBUTING.md](CONTRIBUTING.md) by hand).
- Do not add external dependencies without asking the user first.
