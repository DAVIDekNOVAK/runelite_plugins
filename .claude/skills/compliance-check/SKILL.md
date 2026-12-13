---
name: compliance-check
description: Review a branch diff against docs/compliance.md and AGENTS.md and report every risky change with a PASS, PARTIAL or FAIL verdict. Use it before requesting review or before merging any change to Boss Trip Analyzer.
---

This skill is read-only. It edits nothing, stages nothing, commits nothing and
creates no branches or tags.

## Steps

1. Read the rules: all of `docs/compliance.md` and the "Plugin Rules &
   Restrictions" section of `AGENTS.md`.

2. Collect the diff of the branch against the default branch, plus uncommitted work.

   ```bash
   git status --short
   git diff --stat master...HEAD
   git diff master...HEAD
   ```

3. Walk every changed line and classify each real finding by these categories. Do not
   invent findings, but do not skip a hit because "it is probably fine".

   - **display during combat** - overlay, panel, widget, `Graphics`, `Perspective` or
     `DrawManager` calls, sounds, chat writes, `client.addChatMessage`.
   - **combat aid** - prayer recommendation or switching, attack timing or style
     prediction, attack counters, projectile landing, tile or standing guidance, boss
     mechanic indicators, hazard warnings, flinch timers, NPC target identification,
     simulation.
   - **interaction** - menu entry changes, `MenuEntry` or `MenuOptionClicked`
     manipulation, `clientThread.invoke` sending actions, input injection,
     autotyping, outgoing chat edits.
   - **interface** - unhiding widgets, moving or resizing click zones.
   - **language/platform** - reflection, JNI/JNA, `Unsafe`, LWJGL memory,
     `Process`/`ProcessBuilder`, classloading, runtime code generation, Java
     serialization, `java.io.Object*`.
   - **data/privacy** - HTTP calls carrying player data, crowdsourcing, credentials.
   - **dependencies** - anything in `build.gradle` beyond `net.runelite:client`,
     Lombok and the RuneLite test runtime.
   - **config** - a renamed config key or config group without a migration.

4. Record each finding as `file:line`, the category, and one sentence on why it is
   risky.

5. Give the verdict: `PASS` when there are no findings, `PARTIAL` when the only
   findings are documentation-level or low risk, `FAIL` for any display during
   combat, any combat aid, any forbidden interaction or language feature, and any
   secret.

6. On `FAIL`, state the smallest change that would make the diff compliant and
   recommend reverting or reworking it. Never suggest merging a change that failed.

## Report format

```text
file:line | category | risk
```

Followed by the verdict line, for example `VERDICT: FAIL - 1 combat aid in
TripOverlay.java`, and for a `FAIL` the minimal fix.

## Hard rules

- Read-only: do not edit, format, stage, commit or revert anything.
- Judge only what the diff shows; when a change is ambiguous, report it as a finding
  instead of assuming the best case.
- This review supports manual review, it does not replace it. A `PASS` is not an
  approval to merge and is no statement about behaviour in the game client.
