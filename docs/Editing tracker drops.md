# Editing tracker drops

## Table of contents

- [Intro](#intro)
- [Command](#command)
- [Examples](#examples)

## Intro

The **Rare drops tracker** shows **rare drops statistics** alongside sea creature catch stats - when was the last drop and how many you got overall. Only drops relevant to your current world/area are shown (e.g. Titanoboa Shed in Backwater Bayou, Radioactive Vial in Crimson Isle).

You can use `/feeshSetTrackerDrops` chat command to initialize drop count, sea creatures since last drop, and the last drop date.

Each drop line in the tracker typically shows:

- Total drop count (e.g. `Titanoboa Sheds: 5`)
- Last drop time (e.g. `Last on: 7h 15m ago`)
- Sea creatures caught since last drop (e.g. `Last on: 30 Titanoboas ago`)

Make sure the Rare drops tracker is **enabled** and **visible** to verify the result.

## Command

```
/feeshSetTrackerDrops <DROP_ID> <DROP_COUNT> <SC_COUNT_SINCE_LAST> [LAST_ON_DATE]
```

| Argument | Required | Description |
|----------|----------|-------------|
| `DROP_ID` | Yes | Item identifier (see below) |
| `DROP_COUNT` | Yes | Total number of drops you have. Must be **> 0** |
| `SC_COUNT_SINCE_LAST` | Yes | Sea creatures caught since the last drop. Must be **>= 0** |
| `LAST_ON_DATE` | No | When the last drop happened. Format: `YYYY-MM-DD hh:mm:ss`. Cannot be in the future. |

`DROP_ID` should be one of the following:

| Area | Drop | `DROP_ID` |
|------|------|-----------|
| Backwater Bayou | Titanoboa Shed | `TITANOBOA_SHED` |
| Backwater Bayou | Snake Eyes | `SNAKE_EYES` |
| Water Hotspots | Tiki Mask | `TIKI_MASK` |
| Crimson Isle | Radioactive Vial | `RADIOACTIVE_VIAL` |
| Lotus Atoll | Prince's Crown Jewel | `PRINCE_CROWN_JEWEL` |

## Examples

```text
/feeshSetTrackerDrops TITANOBOA_SHED 5 30 2025-05-30 23:59:00
/feeshSetTrackerDrops RADIOACTIVE_VIAL 2 30
/feeshSetTrackerDrops SNAKE_EYES 2 1500 2024-03-18 14:05:00
/feeshSetTrackerDrops TIKI_MASK 5 500
/feeshSetTrackerDrops PRINCE_CROWN_JEWEL 2 0 2025-01-01 12:00:00
```
