---
name: new-feature
description: Implement the next unchecked roadmap item as a compliant, reviewable change, one branch per item and one commit per step. Use it when asked to build the next feature, or a named feature, of Boss Trip Analyzer.
---

## Steps

1. Pick the work: the first unchecked `- [ ]` item in the earliest version section of
   `docs/roadmap.md` (v0.1 first, then v0.2, and so on).

   ```bash
   grep -n '^- \[ \]' docs/roadmap.md
   ```

   If the user named a feature, use that instead of the roadmap pick. One roadmap item
   per run.

2. Read `docs/compliance.md`, `docs/architecture.md` and `AGENTS.md` before writing
   any code. State in one line how the new behaviour respects the post-combat rule:
   during combat the plugin records silently, and any display happens only after the
   kill or trip has ended.

3. Stop on a conflict. If the feature would display, warn about or compute anything
   during combat, or appears in a forbidden list of `docs/compliance.md`, stop and ask
   the user. Do not implement it, and do not implement "just the data part" of it.

4. Create the branch from an up-to-date `master`.

   ```bash
   git checkout master && git pull --ff-only
   git checkout -b feat/<short-kebab-name>
   ```

5. Plan the feature as 2-6 small, independently committable steps and write them down
   before coding. When a step has pure logic (`KillMessageParser`, `ConsumableCounter`,
   `TripTracker`, `PersonalRecordStore`), write the failing unit test first, then
   change the code until it passes; never rewrite the test to fit the code. Implement
   one step at a time and run the `commit-push` skill after each one.

6. Keep the plugin silent during combat: data capture only. No overlay, no panel, no
   sound, no chat write, no `client.addChatMessage`. A summary may render only after
   the kill or the trip has ended, and it reports what happened without advising the
   player.

7. Update `CHANGELOG.md` under `## [Unreleased]` using the Added, Changed and Fixed
   headings, in the same branch and in its own `docs:` commit.

8. Tick the roadmap checkbox for the item you completed, in a separate `docs:` commit.

9. Verify. Check `java -version` first, then `./gradlew build` when a JDK is
   available; if it is not, say so and never claim a build passed. Finish by telling
   the user what to test in the development client: a full kill with nothing shown
   while a boss is alive, the summary appearing once the kill ends, a logout mid-trip, a
   world hop and a second trip in the same session. A clean client start is not a
   passing test.

## Hard rules

- One roadmap item per run; no scope creep into the next item.
- No new external dependencies without asking. The plugin depends on
  `net.runelite:client` and Lombok only.
- No reflection, JNI/JNA, `Unsafe`, classloading, runtime code generation, external
  processes or Java serialization.
- Java 11 compatible code only, Java and Gradle files indented with tabs.
- Never commit to `master`; every commit goes through the `commit-push` skill.
