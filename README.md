# Boss Trip Analyzer

Boss Trip Analyzer is a RuneLite plugin that summarizes a boss trip **after** it
has ended: how much damage you took and from which attack type, how much food and
how many prayer potions you consumed, how long the kills and the whole trip took,
and how that compares to your personal records. It records silently while a boss is
alive and only shows a summary once a kill has ended or the trip is over, so it
works as a learning tool for reviewing your performance, never as a combat helper.

[![Build](https://github.com/DAVIDekNOVAK/runelite_plugins/actions/workflows/build.yml/badge.svg)](https://github.com/DAVIDekNOVAK/runelite_plugins/actions/workflows/build.yml)

CI runs on every push and on every pull request. A fork has Actions disabled until
it is enabled by hand, so the badge above stays grey until you follow
[docs/repo-setup.md](docs/repo-setup.md).

## Features (planned)

- Damage taken broken down by attack type (melee, ranged, magic, other).
- Food eaten and prayer potions consumed per trip.
- Kill duration and total trip duration.
- Per-boss personal records: best kill duration and lowest damage taken.
- A summary panel shown once a kill has ended (and when the trip ends), never while a boss is alive.

Nothing in this list is implemented yet. See [docs/roadmap.md](docs/roadmap.md)
for the planned order of work.

## Compliance

The plugin follows Jagex's Third-Party Client Guidelines and RuneLite's rules.
During combat it only records silently; results are displayed only after the kill
or the trip has ended. Every change must respect that rule, and pull requests that
break it are rejected. The full rule set is in
[docs/compliance.md](docs/compliance.md); the upstream guidelines are at
[Jagex Third-Party Client Guidelines](https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1).

## Screenshots

<!-- Add a screenshot of the summary panel here once the panel exists. -->
_Screenshot of the post-trip summary panel — coming soon._

## Installation

### RuneLite Plugin Hub

Not listed yet. Submission to the Plugin Hub is planned for a later release; see
[docs/roadmap.md](docs/roadmap.md).

### Local development

- JDK 11 is required. No JDK is bundled with this repository and the build has
  not been verified on every platform, so make sure `java -version` reports 11.
- Build the plugin with `./gradlew build`.
- Start the development client with `./gradlew run`. That task runs the manual
  launcher `com.bosstripanalyzer.BossTripAnalyzerPluginTest`, which loads the plugin
  with `ExternalPluginManager.loadBuiltin` and starts RuneLite in developer mode.
  It is a launcher for hand testing, not a unit test.

Logging in to the development client requires the Jagex Accounts instructions at
<https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts>.

## Development

See [CONTRIBUTING.md](CONTRIBUTING.md) for the workflow, commit conventions and
the compliance checklist, and [docs/architecture.md](docs/architecture.md) for the
planned design. Changes are prepared on `docs/...`, `feat/...` or `ci/...`
branches, never on `master`.

## License

BSD 2-Clause. See [LICENSE](LICENSE). This project is based on
[runelite/example-plugin](https://github.com/runelite/example-plugin).
