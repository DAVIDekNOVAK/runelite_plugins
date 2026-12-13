## Summary

<!-- One or two sentences: what changed and why. -->

## Type of change

- [ ] Bug fix
- [ ] New feature
- [ ] Documentation
- [ ] Refactoring or performance
- [ ] CI, build or tooling

The PR title must be a valid Conventional Commit (`type(scope): subject`), because
it becomes the squash commit message on `master` and a workflow checks it. See
[CONTRIBUTING.md](CONTRIBUTING.md).

## Compliance

- [ ] This change does not display anything during combat (docs/compliance.md).
- [ ] I checked the change against docs/compliance.md and it adds no combat aid.
- [ ] No new external dependency was added (or the maintainer approved it).
- [ ] CHANGELOG.md is updated under [Unreleased] (or the change is not user-facing).

## Testing

- [ ] `./gradlew build` passes locally.
- [ ] Verified by hand in the development client (`./gradlew run`).

Describe what you actually observed. A clean client start is not a passing test:
at least one full kill must be observed with nothing displayed during combat, and
the summary must appear only after the kill or trip has ended. See
[CONTRIBUTING.md](CONTRIBUTING.md).

## Screenshots

<!-- Optional. For UI changes, include a before and after image. -->

## Notes for the reviewer

<!-- Optional. What should be reviewed manually, and what is out of scope. -->
