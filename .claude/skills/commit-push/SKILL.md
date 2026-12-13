---
name: commit-push
description: Commit one finished, buildable change with a Conventional Commit, push the branch and open or update its pull request. Use it after one logical change is complete and again after each further change while a task is in progress, never for half-finished work.
---

## When to use

- After one logical change is finished: it compiles and belongs together.
- Again after every further change while a task is in progress.
- Not for half-finished work, experiments or debugging leftovers.

## Steps

1. Inspect the change set; it must be exactly one logical change.
   ```bash
   git status --short
   git diff
   git diff --staged
   ```
   If it mixes refactoring, formatting and behaviour, split it with `git add -p` or
   stop and split the work.

2. Confirm the file set. Allowed: source, tests, docs, config and workflow files that
   belong to the change. Not allowed: secrets (`.env`, keys, tokens, credentials),
   build output (`build/`, `.gradle/`, `*.class`), `.agent/`, editor droppings
   (`.idea/`, `.DS_Store`, `*.iml`). Stage explicit paths only:
   ```bash
   git add -- path/to/File.java docs/roadmap.md
   ```
   Never `git add -A`, never `git add .`.

3. Build gate. If `./gradlew` exists and `java -version` works, run the build.
   ```bash
   java -version
   ./gradlew build
   ```
   - Build fails: do not commit; paste the compiler output and stop.
   - No JDK available: say so explicitly, do not claim the build passed, and commit
     only with the user's explicit consent.

4. Confirm the branch is not `master`.
   ```bash
   git rev-parse --abbrev-ref HEAD
   ```
   If it is `master`, create a typed branch first (`feat/...`, `fix/...`, `docs/...`,
   `ci/...`, `chore/...`, `refactor/...`):
   ```bash
   git checkout -b feat/short-kebab-name
   ```

5. Commit with a Conventional Commit. Allowed types are listed in `CONTRIBUTING.md`.
   ```bash
   git commit -m "type(scope): imperative subject" -m "Why this change is needed."
   ```
   Subject in imperative mood, about 72 characters or fewer; the body explains why.

6. Push, setting the upstream.
   ```bash
   git push -u origin <branch>
   ```

7. Open a pull request if the branch has none; check with
   `gh pr list --repo DAVIDekNOVAK/runelite_plugins --head <branch>` first.
   ```bash
   gh pr create --repo DAVIDekNOVAK/runelite_plugins --base master --head <branch> \
     --title "<Conventional Commit title>" \
     --body "<what changed and what the reviewer should check by hand>"
   ```
   If a pull request exists, do not duplicate it; optionally `gh pr edit` its body.
   Always pass `--repo DAVIDekNOVAK/runelite_plugins`, because a fork otherwise
   resolves the parent repository.

## Hard rules

- Never `--force` or `-f` on a shared branch; never amend a pushed commit.
- Never commit to `master`; never commit secrets, tokens or personal data.
- Never merge a pull request on your own initiative. Merge only when the user
  explicitly asks for that specific PR (for example "merge PR #3"), and never a PR
  that was not named. Before merging, verify the checks are green with
  `gh pr checks --repo DAVIDekNOVAK/runelite_plugins <number>`, then merge with
  `gh pr merge --squash`. Without that instruction, open the PR and stop.
- If the permission layer denies a command, stop and ask the user. Do not work around
  it with absolute paths, alternative commands or other tools.

## Output

Report the commit hash, the pushed branch and the pull request URL (new or existing).
