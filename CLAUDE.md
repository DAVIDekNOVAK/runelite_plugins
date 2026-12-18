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

- Package `com.bosstripanalyzer`; the template's `com.example` code is gone.
- `BossTripAnalyzerPlugin` - `@PluginDescriptor`, lifecycle, subscriptions.
- `BossTripAnalyzerConfig` - config items, group `bosstripanalyzer`.
- `TripStats` - trip data collected during combat.
- `TripSummaryPanel` - `PluginPanel` shown once a kill has ended or the trip is over.
- `BossTripAnalyzerPluginTest` - manual dev-client launcher with `main()`.
- Read [docs/architecture.md](docs/architecture.md) and
  [docs/roadmap.md](docs/roadmap.md) before implementing a feature.

## Build

Java 11 + Gradle: `./gradlew build`, `./gradlew run`, `./gradlew shadowJar`. There is no
JDK on this machine: never claim a build or a test passed, ask the user to run it.

## Work

- The default branch is `master`. Never commit or push to it directly; work on
  `feat/...`, `fix/...`, `docs/...`, `ci/...` or `chore/...` instead.
- Small commits, one logical change each, Conventional Commits, imperative subject
  under ~72 characters, body explains why.
- Commit and push with the `commit-push` skill.
- Merge a pull request only when the user explicitly asks for that specific PR (for
  example `merge PR #3`). Before merging, confirm the checks are green with
  `gh pr checks` and use a squash merge. Without that instruction, open the PR and
  stop.
- If a command is rejected by the permission layer, stop and ask the user. Never
  bypass it with an absolute path, an alias or another tool.
- Do not add external dependencies without asking the user first.
- Unit tests: write the test first, then change the code until it passes. Never
  weaken, delete or rewrite a test so code fits it; fix the code, or say why the
  test was wrong.

## Skills

The skills in `.claude/skills/` hold the repeatable procedures; load the one that
applies instead of re-inventing the steps.

- `commit-push` - after every finished, buildable change: runs the build gate,
  commits with Conventional Commits, pushes the branch and opens or refreshes the PR.
- `new-feature` - to implement the next unchecked item in
  [docs/roadmap.md](docs/roadmap.md) step by step.
- `release` - to cut a SemVer release: bump, `vX.Y.Z` tag and the Plugin Hub
  commit-hash text.
- `compliance-check` - before asking for review, or on any diff that touches combat
  data: reports PASS, PARTIAL or FAIL against [docs/compliance.md](docs/compliance.md).
