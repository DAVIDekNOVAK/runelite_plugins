# Contributing to Boss Trip Analyzer

Thanks for your interest in Boss Trip Analyzer. Contributions of all sizes are
welcome: bug reports, documentation fixes, tests and features.

Two documents are binding for every contribution. Read them before you start:

- [AGENTS.md](AGENTS.md) - the RuneLite plugin development rules this repository
  follows (logging, threading, API usage, packaging, forbidden language features).
- [docs/compliance.md](docs/compliance.md) - the Jagex Third-Party Client
  Guidelines and RuneLite rules that this plugin must never break.

If a contribution conflicts with either document, it cannot be merged.

## Compliance first, always

> **During combat the plugin may only record silently. Any display is only
> allowed after the kill or trip has ended.**

This is the one rule that defines the project. It is not a default that a config
option can turn off, and it is not negotiable for "just one small overlay".

- Review every change against [docs/compliance.md](docs/compliance.md), including
  changes that only touch documentation or configuration.
- A feature that is forbidden there is rejected regardless of how small it is,
  how useful it looks, or how many users ask for it.
- When you are unsure whether something is allowed, stop and ask the maintainer
  before writing the code. An unanswered question is not permission.

## Workflow

1. The default branch is `master`; branch off it and never commit directly to it.
   Use a typed prefix: `feat/...`, `fix/...`, `docs/...`, `ci/...`, `chore/...`
   (for example `docs/compliance-checklist` or `feat/trip-stats`).
2. Commit in small steps. One logical change per commit:
   keep refactoring, formatting and behavior changes in separate commits.
3. Open a pull request that describes the change and its motivation.
4. CI must be green. A red build is not "almost done".
5. Pull requests are squash merged, so the PR title becomes the commit message on
   the default branch.

## Commit messages

This project uses [Conventional Commits](https://www.conventionalcommits.org/).
The allowed types are:

- `feat` - a new user-facing capability
- `fix` - a bug fix
- `docs` - documentation only
- `style` - formatting that does not change behavior
- `refactor` - a change that neither fixes a bug nor adds a feature
- `perf` - a performance improvement
- `test` - adding or fixing tests
- `build` - build system or dependency changes
- `ci` - continuous integration configuration
- `chore` - maintenance that fits nothing above
- `revert` - reverting an earlier commit

Rules for the subject line:

- Imperative mood ("add", not "added" or "adds").
- About 72 characters or fewer.
- An optional scope in parentheses narrows it down, for example
  `feat(tracker): record food eaten`.

Examples:

```
feat(panel): show damage taken by attack type
fix(tracker): reset trip counters on logout
docs: document the post-combat display rule
```

Commit bodies explain *why* the change is needed, not *what* the diff contains.
The diff already shows the what.

## Pull requests

A pull request is ready for review when:

- The PR template is filled in completely.
- The description explains the behavior change and why it is needed, including
  what a reviewer should look at manually.
- The compliance checklist in the template is ticked, and you can explain for
  each item why it still holds.
- There is no unrelated reformatting. Whitespace-only or format-only commits
  mixed into a feature change will be sent back.
- You have not force-pushed to a shared branch (the default branch or a branch
  someone else is working on).
- There are no secrets, tokens or personal data in the diff.
- The PR title is a valid Conventional Commit, because CI checks it and because
  the squash merge uses it as the final commit message.

## Code style

- Java 11 is the target. No newer language features, no preview features.
- Indent Java and Gradle files with tabs. Run `./gradlew build` before pushing so
  compilation problems show up locally.
- Use the `net.runelite.api.gameval` constants (`ItemID`, `ObjectID`, `NpcID`,
  `InterfaceID`, ...) instead of magic numbers or hardcoded IDs.
- Log diagnostics with `log.debug`. Never use `log.info` per frame or per event;
  RuneLite runs at INFO level in production and high-frequency logs pollute the
  user's log file.
- Forbidden by RuneLite, without exception: reflection, JNI/JNA, `Unsafe` or any
  native memory access, starting external processes, downloading or dynamically
  loading code, and Java serialization.
- Use Lombok where it removes real boilerplate, and plain Java where it would
  only hide control flow.
- Do not add external dependencies without asking the maintainer first. The
  plugin depends on `net.runelite:client` and Lombok only.
- Register every listener, overlay and subscription so that `shutDown()` can
  remove it again. Leaked listeners outlive the plugin.

## Building and running

A JDK 11 is required. Check with `java -version` before you start.

```bash
./gradlew build      # compile and run the checks
./gradlew run        # start the development client
./gradlew shadowJar  # build a standalone jar
```

The machine the project was bootstrapped on has no JDK installed, so builds must
be run by the contributor on their own machine. Do not assume a change compiles
because it looks correct.

Logging in to the development client requires the Jagex Accounts setup described
in the RuneLite wiki:
<https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts>.

## Unit tests

- Write the test first. Add a failing unit test for the new behaviour, then change
  the code until the test passes.
- Never bend a test to fit the code. Do not weaken, delete or rewrite an assertion
  so a failing test goes green. If the test itself was wrong, say why in the pull
  request and change it on purpose, in its own commit.
- Test the pure helpers: `KillMessageParser`, `ConsumableCounter`, `TripTracker`
  and `PersonalRecordStore`. Code that needs the client is verified in game, not
  with unit tests.

## Testing in game

A clean JVM start is not a passing test. The development client starting without
an exception only proves that the plugin loaded.

Before you ask for a review, check the behavior you changed by hand in the
development client:

- Do a full kill and confirm that nothing is displayed during combat.
- Confirm that the summary appears only after the kill or the trip has ended.
- Try the edge cases you touched: a trip without any damage taken, a logout in
  the middle of a trip, a world hop, and a second trip in the same session.
- Watch the client log for exceptions at `DEBUG` level.

Then describe what you tested in the pull request and wait for a confirmation
that the behavior was seen in game. "It compiles" and "the client started" are
not confirmations.

## Reporting bugs

Open an issue with:

- the RuneLite client version (the version string in the client title bar),
- the plugin version or commit you were running,
- precise reproduction steps, in order,
- what you expected and what happened instead,
- the relevant part of the client log, with any personal data removed.

Issue templates are added to the repository in a later phase; until they exist,
please include the same information directly in the issue.
