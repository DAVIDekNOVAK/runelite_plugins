# Architecture

Boss Trip Analyzer is a RuneLite plugin that records combat data silently while a
boss trip is in progress and presents a summary only once a kill has ended or the trip
is over. The
design is deliberately small: a plugin entry point subscribes to RuneLite events,
a set of handlers converts those events into plain data in a `TripStats`
instance, and a `PluginPanel` renders that data once a kill has ended or the trip is
over. No overlay
or panel is visible during combat, and no code path sends actions to the server.

```text
+----------------------+      +----------------------+      +------------+
| RuneLite game events | ---> | recording handlers   | ---> | TripStats  |
| (hitsplats, deaths,  |      | (silent, accumulate  |      | (data      |
| chat, ticks, items)  |      |  in memory only)     |      |  model)    |
+----------------------+      +----------------------+      +------------+
                                                                  |
                                     trip ends (kill / death /   |
                                     trip boundary detected)      |
                                                                  v
                                                     +----------------------+
                                                     | TripSummaryPanel     |
                                                     | (shown after a kill  |
                                                     |  or the trip ends)   |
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

Small, single-purpose handlers that translate RuneLite events into `TripStats`
updates: hitsplat classification, kill and death detection, chat message
filtering, tick-based timing, and inventory diffing for consumables. They run on
the client thread, do no I/O and produce no visual output. Their only job is to
keep the data model current while the trip is active.

### `TripStats`

The in-memory data model for one trip. It is a plain Java object (Lombok data
class) with no RuneLite dependencies beyond the values it stores, which keeps it
easy to unit test. It tracks the fields listed under [Data model](#data-model)
and is replaced with a fresh instance when a new trip starts.

### `TripSummaryPanel`

A `PluginPanel` that renders a finished `TripStats` instance: damage by attack
type, consumables, durations and personal records. It is registered as a sidebar
navigation button in `startUp()` and removed in `shutDown()`. It is opened once a kill has
ended or the trip is over, and blanks its numbers on the first tick where the player
is interacting with an NPC and on any damage splat, so nothing stays readable during
combat. An overlay is optional; if one is added
later it must obey the same post-combat rule and stay hidden while the trip is
active.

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
| `damageTakenOther` | `int` | Damage taken that could not be classified. |
| `foodEaten` | `int` | Food items consumed during the trip. |
| `potionsDrunk` | `int` | Potion doses consumed during the trip, prayer potions included. |
| `personalRecords` | `Map<String, BossRecord>` | Per-boss best duration and lowest damage taken. |
| `active` | `boolean` | Whether the trip is still in progress. |

`BossRecord` stores the boss name, the best kill duration and the
lowest damage taken for that boss.

## RuneLite events used

| Event | What is read | Notes |
| --- | --- | --- |
| `HitsplatApplied` | Hitsplat amount on the local player and its `HitsplatType`, mapped to melee, ranged, magic or other. | Recorded silently; nothing is drawn. |
| `ActorDeath` | Death of the local player (trip ends) and of the boss NPC (kill counted, kill timer stopped). | Used only as a trip-end and kill heuristic. |
| `ChatMessage` | Loot and trip boundary messages, plus the local player's own death message. | Filtered by message type; nothing is displayed. |
| `GameTick` | Tick timestamps for durations and idle detection. | Only the tick number is read; no scene scanning. |
| `ItemContainerChanged` | Inventory changes used to count food eaten and prayer potions drunk. | Diffed between events; no I/O. |

Every handler records silently. No event handler opens a panel, draws an overlay or
plays a sound, and the only chat write the plugin will ever do is the optional local
message after a kill that the config enables.

## State machine

```text
IDLE --(trip starts / first combat)--> ACTIVE
ACTIVE --(boss kill ends, or player death)--> SUMMARY
SUMMARY --(next boss alive)--> ACTIVE
SUMMARY --(panel closed / trip over)--> IDLE
```

- `IDLE`: no trip in progress, nothing recorded, nothing shown. A trip starts with the
  first hitsplat on the local player, which is the simplest signal that combat began;
  detecting a boss area would need a per-boss list and is deliberately avoided.
- `ACTIVE`: a trip is in progress; events are recorded silently and no UI is
  displayed.
- `SUMMARY`: a kill just ended or the trip is over and `TripSummaryPanel` may be
  shown; entering combat with another boss returns to `ACTIVE` and hides it.
- Returning to `IDLE` discards the transient trip state after the summary has
  been presented.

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
| `BossTripAnalyzerPlugin` | Plugin entry point and event subscriptions. |
| `BossTripAnalyzerConfig` | Configuration interface. |
| `TripStats` | Trip data model. |
| `TripSummaryPanel` | Post-trip Swing summary. |
| Event subscriptions | Silent recording of hitsplats, deaths, chat, ticks and items; they live in `BossTripAnalyzerPlugin` until they grow. |

A manual development launcher, `BossTripAnalyzerPluginTest`, lives under
`src/test/java/com/bosstripanalyzer/` and is used only by `./gradlew run`; it is
not part of the shipped plugin.
