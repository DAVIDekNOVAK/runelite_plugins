# Repository setup

These settings live in the GitHub web interface, not in the repository. No commit
applies them and no workflow enforces them, so the repository owner has to apply
them by hand. Do not change them with `gh` or the API from an agent session.

## 1. Enable Actions on the fork

A forked repository starts with its workflows disabled. Open the Actions tab and
click "I understand my workflows, go ahead and enable them".

Until that is done no workflow runs: no build, no PR title check, no release. The
build badge in the README stays grey, because GitHub has no status to show.

## 2. Protect the master branch

Settings -> Branches -> Add branch protection rule (or a ruleset with the same
settings):

- Branch name pattern: `master`.
- Require a pull request before merging, with **0 required approvals**. The repository
  has a single maintainer, and GitHub does not let you approve your own pull request,
  so any higher number would block every merge.
- Require status checks to pass before merging, and select `build`, the job from
  `.github/workflows/build.yml`.
- Require branches to be up to date before merging.
- Block force pushes, which covers `git push --force`.
- Block branch deletion.

## 3. Merge settings

Settings -> General -> Pull Requests:

- Allow **squash merging** only.
- Disable merge commits and rebase merging.
- Set the squash commit title to "Pull request title", so the Conventional Commit
  title of the pull request becomes the commit message on `master`.

## 4. Branch cleanup

Settings -> General -> Pull Requests: enable "Automatically delete head branches",
so a merged branch does not pile up after the merge.

## 5. Actions permissions

Settings -> Actions -> General:

- Workflow permissions: read-only by default.
- "Allow GitHub Actions to create and approve pull requests": off.

## 6. Verify

Apply the settings above, then check each row once.

| Check | Expected |
| --- | --- |
| Push to any branch | The `Build` workflow runs and its check appears on the PR |
| Open a PR titled `chore: x` | The `PR title` check passes |
| Open a PR titled `x` | The `PR title` check fails |
| Merge while `build` is red | The merge button is blocked |
| Push to `master` directly | The push is rejected |
