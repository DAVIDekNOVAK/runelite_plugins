# Architecture

Boss Trip Analyzer is a RuneLite plugin that records combat data silently while a
boss trip is in progress and presents a summary only once a kill message has ended a
kill. The design is deliberately small: a plugin entry point subscribes to RuneLite
events, a set of handlers converts those events into plain data in a `TripStats`
instance, and a `PluginPanel` renders that data after the kill. The panel is blanked
again as soon as combat resumes, and no code path sends actions to the server.

```text
+----------------------+      +----------------------+      +------------+
| RuneLite game events | ---> | recording handlers   | ---> | TripStats  |
| (hitsplats, deaths,  |      | (silent, accumulate  |      | (data      |
| chat, ticks, items)  |      |  in memory only)     |      |  model)    |
+----------------------+      +----------------------+      +------------+
                                                                  |
                                     kill message (kill count or  |
                                     fight duration) arrives      |
                                                                  v
                                                     +----------------------+
                                                     | TripSummaryPanel     |
                                                     | (filled and opened   |
                                                     |  on a kill message)  |
                                                     +----------------------+
```

## Components

### `BossTripAnalyzerPlugin`

The plugin entry point. It carries the `@PluginDescriptor` (display name "Boss
Trip Analyzer", config group `bosstripanalyzer`) and implements `startUp()` and
`shutDown()`. RuneLite registers the `@Subscribe` methods itself, so the class
keeps no subscription list of its own; `shutDown()` releases the plugin state and
stops anything the plugin started. It is the only class that talks to RuneLite's
event bus.

### `BossTripAnalyzerConfig`

The settings interface. It holds user-facing options such as whether the summary
panel opens automatically after a trip. All defaults must be safe: the plugin
records silently and does nothing invasive. Config keys and the config group are
never renamed without a migration.

### Event recording handlers

The `@Subscribe` methods live in `BossTripAnalyzerPlugin`. They translate RuneLite
events into `TripStats` updates through `TripTracker`, the kill message parser and
the consumable counter. They run on the client thread, do no I/O and produce no
visual output except the summary panel that opens after a kill message.

### `TripStats`

The in-memory data model for one trip. It is a plain Java object (Lombok data
class) with no RuneLite dependencies beyond the values it stores, which keeps it
easy to unit test. It tracks the fields listed under [Data model](#data-model)
and is replaced with a fresh instance when a new trip starts.

### `TripTracker`

Owns the current `TripStats`. It starts a trip on the first hitsplat on the local
player, sums damage taken per kill and per trip, counts consumables and kills, and
ends the trip on logout or a config reset. Personal records survive a reset.

### `KillMessageParser` and `ConsumableCounter`

Pure stateless helpers with no client dependency, unit tested in `src/test`. The
parser recognises the kill count and fight duration messages; the counter recognises
the eat and drink messages. Callers strip colour tags first.

### `PersonalRecordStore`

Stores the fastest kill duration per boss through `ConfigManager` under a key derived
from the boss name. A kill is announced in the panel and, if
`chatMessageOnPersonalRecord` is on, in local chat only after the fight and only when
the summary is allowed to appear.

### `TripSummaryPanel`

A `PluginPanel` that renders the trip totals of a finished kill: kills, damage
taken, consumables consumed and the personal best for that boss when it was beaten.
It is registered as a sidebar navigation button in `startUp()` and removed in
`shutDown()`. A kill message fills and opens it; it is blanked on any damage splat on
the local player and on any game tick where the local player is interacting with an
NPC. Those are the two fight signals the plugin has, so in the normal fight nothing
is readable; while the player is neither interacting nor being hit, the previous kill
can stay visible. An overlay is optional; if one is added later it must obey the same
post-combat rule.

## Data model

`TripStats` holds the following fields:

| Field | Type | Meaning |
| --- | --- | --- |
| `tripStart` | `long` (epoch millis) | When the current trip started. |
| `tripEnd` | `long` (epoch millis) | When the trip ended; `0` while it is active. |
| `durationMs` | `long` | Trip duration in milliseconds. |
| `killCount` | `int` | Boss kills recorded during the trip. |
| `damageTakenMelee` | `int` | Damage taken from melee attacks. |
| `damageTakenRanged` | `int` | Damage taken from ranged attacks. |
| `damageTakenMagic` | `int` | Damage taken from magic attacks. |
| `damageTakenOther` | `int` | Damage taken that could not be classified; currently all damage taken. |
| `damageTakenThisKill` | `int` | Damage taken since the last counted kill. |
| `foodEaten` | `int` | Food items consumed during the trip. |
| `potionsDrunk` | `int` | Potion doses consumed during the trip, prayer potions included. |
| `personalRecords` | `Map<String, BossRecord>` | Per-boss best duration and lowest damage taken. |
| `active` | `boolean` | Whether the trip is still in progress. |

`BossRecord` stores the boss name, the best kill duration and the
lowest damage taken for that boss.

## RuneLite events used

| Event | What is read | Notes |
| --- | --- | --- |
| `HitsplatApplied` | The amount of every hitsplat on the local player, skipping heal splats. | Added to the trip and kill totals; blanks the summary panel. Nothing is drawn. |
| `ChatMessage` | Game messages only, with colour tags removed: the kill count message, the fight duration message and the eat and drink messages, all classified by `KillMessageParser` or `ConsumableCounter`. | Kill messages update the kill count, the summary panel and the personal record, and only after a kill message does the panel show data. |
| `GameTick` | Only a tick counter, used to expire kill messages that arrive out of order and to blank the panel while the player is interacting with an NPC. | No scene scanning. |
| `GameStateChanged` | `LOGIN_SCREEN` ends the trip. | Silent bookkeeping. |
| `ConfigChanged` | The `resetTrip` toggle resets the trip and switches itself back off. | Silent bookkeeping. |
| `ActorDeath` | Reserved for a later version. | Subscribed but the handler is empty. |
| `ItemContainerChanged` | Reserved for a later version. | Subscribed but the handler is empty. |

Every handler records silently. The only UI touches are the summary panel that a kill
message fills and opens and the blanking of that panel on hitsplats and ticks; no
handler draws an overlay or plays a sound, and the only chat write the plugin ever
does is the optional local message after a kill that the config enables.

## State machine

```text
IDLE --(first hitsplat on the local player)--> ACTIVE
ACTIVE --(kill count message)--> SUMMARY
SUMMARY --(next boss alive or next damage taken)--> ACTIVE
ACTIVE --(logout)--> IDLE
SUMMARY --(trip reset)--> IDLE
```

- `IDLE`: no trip in progress, nothing recorded, nothing shown. A trip starts with the
  first hitsplat on the local player, which is the simplest signal that combat began;
  detecting a boss area would need a per-boss list and is deliberately avoided.
- `ACTIVE`: a trip is in progress; events are recorded silently and the summary panel
  is blanked. It is blanked on any damage splat and on any game tick where the local
  player is interacting with an NPC. That covers the normal fight; while the player
  is not interacting and takes no damage the previous kill stays readable, which is
  why the summary opens only on a kill message and never fills itself in combat.
- `SUMMARY`: a kill message ended a kill; the summary panel is filled with the trip
  totals and opened, and a beaten personal record is marked. Entering a new fight
  returns to `ACTIVE` and blanks the panel.
- Logging out ends the trip and returns to `IDLE`; the `resetTrip` config toggle does
  the same without logging out.

## Threading and performance

- Event handlers run on the client thread and only touch in-memory data.
- No blocking network or disk I/O anywhere in the plugin; any future persistence
  must use the client's async facilities.
- `TripSummaryPanel` updates are marshalled to the Swing event dispatch thread;
  game events never mutate Swing components directly.
- No per-tick scene scans. The plugin relies on the events above instead of
  polling the scene, and `GameTick` work is limited to timestamp bookkeeping.

## Package layout

All classes live in the `com.bosstripanalyzer` package under
`src/main/java/com/bosstripanalyzer/`:

| Class | Responsibility |
| --- | --- |
| `BossTripAnalyzerPlugin` | Plugin entry point, event subscriptions and wiring. |
| `BossTripAnalyzerConfig` | Configuration interface (group `bosstripanalyzer`). |
| `TripStats` | Trip data model. |
| `TripTracker` | Owns the current trip and its damage, kill and consumable totals. |
| `KillMessageParser` | Pure parser for the kill count and fight duration messages. |
| `ConsumableCounter` | Pure classifier for the eat and drink messages. |
| `BossRecord` | Per-boss record value (boss, best duration, lowest damage taken). |
| `PersonalRecordStore` | Reads and writes the fastest kill per boss through `ConfigManager`. |
| `TripSummaryPanel` | Sidebar panel showing the last finished kill and a new record. |

A manual development launcher, `BossTripAnalyzerPluginTest`, lives under
`src/test/java/com/bosstripanalyzer/` and is used only by `./gradlew run`; it is
not part of the shipped plugin.
