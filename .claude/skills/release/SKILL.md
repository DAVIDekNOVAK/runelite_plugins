---
name: release
description: Cut a SemVer release of Boss Trip Analyzer and prepare the RuneLite Plugin Hub update text. Use it when the Unreleased changelog section is ready to ship as a version.
---

## Steps

1. Check the preconditions. Refuse to release if `## [Unreleased]` has no entries or
   if the working tree is dirty.

   ```bash
   sed -n '/^## \[Unreleased\]/,/^## \[/p' CHANGELOG.md
   git status --short
   ```

2. Pick the next version with SemVer and ask the user to confirm the number before
   continuing. A breaking change is a major bump, except that before 1.0 the project
   stays on `0.x` and a breaking change bumps the minor. A `feat` is a minor bump.
   Only `fix`, `chore` or `docs` entries make a patch release.

3. Create the release branch.

   ```bash
   git checkout master && git pull --ff-only
   git checkout -b chore/release-vX.Y.Z
   ```

4. Restructure the changelog. Move every entry out of `## [Unreleased]` into a new
   `## [X.Y.Z] - YYYY-MM-DD` section directly below it, using the date from
   `date +%F`, leave `[Unreleased]` empty, and update the compare links at the bottom
   of the file to point from the new tag to `HEAD`.

5. Bump the version. Set `version=X.Y.Z` in `runelite-plugin.properties`, and set the
   project version in `build.gradle` only if a version field already exists there.

   ```bash
   grep -n '^version' runelite-plugin.properties build.gradle
   ```

6. Commit through the `commit-push` skill with the message
   `chore(release): vX.Y.Z`, open the pull request and let the user merge it. Never
   merge it yourself.

7. Tag only after the release commit is on `master`.

   ```bash
   git checkout master && git pull --ff-only
   git tag -a vX.Y.Z -m "vX.Y.Z"
   git push origin vX.Y.Z
   ```

8. Verify the release workflow. `release.yml` builds the JAR and creates the GitHub
   Release from the changelog section for the tag; confirm the run succeeded and
   report the release URL.

   ```bash
   gh run list --repo DAVIDekNOVAK/runelite_plugins
   gh release view vX.Y.Z --repo DAVIDekNOVAK/runelite_plugins
   ```

   If the workflow is missing or failed, report that instead of retagging.

9. Prepare the Plugin Hub update text for the `runelite/plugin-hub` pull request and
   show it to the user as a code block: the new commit hash, a one-line summary and
   the required attribution footer.

   ```bash
   git rev-parse master
   ```

   ```text
   Commit: <hash>
   Summary: <one line on what the plugin now does>

   Generated-by: Claude Code
   ```

   Never push to the plugin-hub repository without the user's explicit request.

## Hard rules

- No tag on a dirty tree; no tag on a feature branch; no release from a feature
  branch at all.
- No force-push, and never move or delete a published tag.
- Never reuse or renumber a version that already exists.
- Never merge the release pull request yourself, and never claim a workflow passed
  without seeing its run.
