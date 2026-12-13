# Compliance

Boss Trip Analyzer follows [Jagex's Third-Party Client
Guidelines](https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1)
and RuneLite's [Rejected or Rolled-Back
Features](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features).
The rules in this file apply to every change, forever, and they are stricter than
"works in game": a feature that is technically possible but forbidden here must
not be written.

## The core rule

> **During combat the plugin may only record silently. Any display is only allowed
> after the kill or trip has ended.**

In practice: the summary may appear the moment a boss kill ends, even when the trip
continues with another kill. It must never appear while the boss you are fighting is
still alive, and never while the trip is in progress without a kill just having ended.

This is the one rule every other rule in this file is built around. It applies to
every future change, every new feature and every refactor. A pull request that
shows anything while combat is in progress is rejected, no matter how useful the
information looks. If a change cannot be implemented without breaking this rule,
the change is not made.

## Forbidden during combat

Nothing below may be shown or computed as a gameplay aid, during or before a
fight:

- Prayer recommendations, or prayer-switch timing.
- Next-attack prediction, including timing or attack style.
- Attack counters.
- Projectile landing or target indicators.
- Guidance on where to stand or not stand (manual tile marking by the user is
  outside the plugin's scope).
- Extra visual or audio indicators of boss mechanics.
- Advance warnings of future hazards (highlighting an active hazard is also not
  part of this plugin).
- Flinch timing helpers.
- NPC focus or target identification.
- Content simulation, such as boss fight simulators.

Post-trip statistics are allowed precisely because they are shown only after the
fight: a summary of damage taken, consumables used, durations and records. Even
then the plugin reports what happened and never tells the player what to do next.

## Forbidden interactions

- No adding, removing or reordering menu entries.
- No sending actions to the server on the player's behalf.
- No input injection, no autotyping, and no modification of outgoing chat.
- No unhiding hidden interface components and no moving or resizing click zones.

## Forbidden language features

- Java 11 compatible code only.
- No reflection.
- No JNI or JNA.
- No native memory access through `Unsafe` or LWJGL.
- No external processes (`Process`, `ProcessBuilder`).
- No downloading or dynamic loading of code, including classloading.
- No runtime code generation.
- No Java serialization.

## Data and privacy

- No player data is sent over HTTP.
- No crowdsourcing of data about other players.
- No credential storage or credential-manager behaviour.

## How we check

Every pull request is reviewed against this file. In a later phase a
`compliance-check` skill automates the mechanical part of that review, and the
pull request template carries a checkbox confirming that the change respects the
post-combat rule. Manual review remains the authority: the skill and the checkbox
support reviewers, they do not replace them.

## When in doubt

Stop and ask the maintainer instead of shipping the feature. If it is unclear
whether something counts as a combat aid, assume it does and leave it out.
