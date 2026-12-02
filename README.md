[![Build](https://github.com/sifrex19-blip/skyblock-qol-fabric/actions/workflows/build.yml/badge.svg)](https://github.com/sifrex19-blip/skyblock-qol-fabric/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/sifrex19-blip/skyblock-qol-fabric?label=release)](https://github.com/sifrex19-blip/skyblock-qol-fabric/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

# Skyblock QoL — Holographic 3D Interface

A **client-side** Fabric mod for Hypixel Skyblock that replaces ordinary mod menus with
**floating holographic panels rendered as real geometry inside the Minecraft world**.
Panels have physical depth and thickness, glow, animate, and are operated with your
crosshair — walk around them, look at them from any angle, and click their 3D buttons.

> **Philosophy:** information and convenience only. No automation, no macros, no packets —
> everything is rendered and resolved on your own client, so it is multiplayer-safe.

---

## Features

### 🌐 Holographic 3D interface
- **Real world-space geometry** — panels are submitted into the world render pipeline
  (`LevelRenderEvents.COLLECT_SUBMITS`), not drawn as a 2D screen overlay. They occlude and
  are occluded by world geometry, have extruded side walls, and hold up under perspective.
- **Crosshair interaction** — aim to hover components (glow + sound feedback), left-click to
  press, toggle switches, and drag sliders. Clicks only win when the panel is closer than
  the vanilla raycast target, so you can still mine the block behind a panel.
- **Animations** — eased open/close with scaling, pulsing glow, hover lift on buttons,
  sliding toggle knobs, and a slowly sweeping scanline across the glass.
- **Multiple simultaneous panels** — a console that follows you plus world-anchored panels
  placed in slots around it; panels face the player, render back-to-front, and never fight
  over draw order.
- **Modular by design** — the renderer never touches UI logic and components never touch
  the GPU: both sides meet at a tiny `HoloDraw` contract.

### 🎛️ Panels (all toggled from the console)
- **QoL Console** (`H`) — timer shortcuts, a button for every panel, theme/profile
  controls, the chat-rule master switch and opacity / glow / hue sliders.
- **Skill Stats** (`O`) — live skill, level progress, XP rate, ETA and wheat/hour.
- **Dashboard** — XP-per-minute bar chart, session XP + rate, FPS/ping, level progress and
  slayer/fishing/sea-creature session counters.
- **Daily Tasks** — an 8-item daily/weekly checklist that resets itself when the day or
  ISO week rolls over; persisted between sessions.
- **Radar** — heading-up mini radar of entities within 32 blocks, colour-coded by type.
- **Waypoints** — save up to 7 waypoints with live distance readouts; one click to add one
  at your feet.
- **Roster** — every listed online player with live latency, yourself highlighted.
- **Bazaar Prices** — instant-sell values for your nine hotbar stacks (optional Hypixel
  API key), with manual/automatic refresh.
- **Performance** — FPS, frame time (with a load gauge), ping, memory and entity count.

### 🔔 Live information
- **Holographic toasts** — camera-anchored world-space cards for chat-rule matches,
  skill level-ups, theme/profile changes and more (max 4, deduplicated).
- **Session summary on join** — after at least a minute in a world, rejoining shows how
  long you played, how much XP you earned and your slayer/fishing/sea-creature counts.
- **Bazaar tooltip enrichment** — item tooltips show live buy/sell prices once prices
  have been fetched.

### ⚙️ Config, themes & profiles
- **Theme presets + hue** — CYAN / MAGENTA / AMBER / GREEN presets and a free hue slider
  that recolors the whole interface live (labels included).
- **Panel profiles** — save the current look + open-panel layout under DEFAULT, FARMING
  or DUNGEON and cycle them with one click.
- **Everything persists** — settings, open panels, waypoints, checklist state and the
  last-session summary are stored as pretty JSON in `config/skyblock-qol.json`.
- **ModMenu settings screen** — sliders, toggles and the Hypixel API key from the mods
  list, without entering a world.
- **Localization** — English, German, Czech and Simplified Chinese.

### 📊 QoL tools
- **Skill tracker + HUD** — live XP, rate (XP/h), level progress and ETA per skill, with an
  animated in-world skill panel while you gain XP.
- **Timer board** — start 5/30-minute timers from the console; they tick down and expire.
- **Chat rules** — keyword rules (e.g. `sea creature`, `slayer`) that count matches from
  chat, toast on every hit, and have a master switch on the console.

---

## Controls

| Input | Action |
|-------|--------|
| **H** | Toggle the holographic **QoL Console** (all panel toggles + settings) |
| **O** | Toggle the holographic **Skill Stats** panel (world-anchored where you opened it) |
| **Crosshair + Left click** | Interact with buttons, toggles and sliders |
| **Hold Left click on a slider** | Drag the value |
| Look-away / close panel | Panels animate out and stop rendering |

Both keybinds are rebindable in *Options → Controls → Skyblock QoL*.
Every other panel opens from the console buttons.

---

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) ≥ 0.19.5 for Minecraft **26.3**
2. Install [Fabric API](https://modrinth.com/mod/fabric-api) into your `mods/` folder
3. Optional: [ModMenu](https://modrinth.com/mod/modmenu) for the settings screen
4. Drop `skyblock-qol-0.2.0.jar` (from the [latest release](https://github.com/sifrex19-blip/skyblock-qol-fabric/releases)) into `mods/`
5. Launch — press **H** in a world to open the console

To enable bazaar prices, put your (optional, free) Hypixel API key into the ModMenu
settings screen or `config/skyblock-qol.json`.

---

## Building

Requires **JDK 25**.

```bash
./gradlew build        # Windows: gradlew.bat build
```

The mod jar lands in `build/libs/skyblock-qol-0.2.0.jar`.

> The Gradle Wrapper is pinned to **9.9.2** because Fabric Loom `1.20.0-alpha.31`
> requires Gradle ≥ 9.9.0. GitHub Actions builds with Temurin 25 and the wrapper,
> so CI matches local builds exactly.

---

## Project structure

```
src/client/java/com/skyblockqol/
├── SkyblockQolClient.java      # entrypoint: config, panel registry, tick, join/leave
├── SkillTracker.java           # XP parsing, rates, ETA, level-up toasts
├── TimerBoard.java             # countdown timers
├── ChatRules.java              # keyword rules from chat
├── config/                     # ModMenu integration + settings screen
├── holo/                       # holographic interface (client-side, no packets)
│   ├── HoloManager.java        # panel registry, lifecycle, interaction, profiles
│   ├── HoloLang.java           # i18n helper (assets/.../lang/*.json)
│   ├── HoloStyle.java          # palette (hue/theme aware), sizes, timing
│   ├── HoloDraw.java           # the contract between UI logic and the renderer
│   ├── toast/                  # ToastManager (world-anchored toast cards)
│   ├── chart/                  # XpChart (per-minute XP buckets)
│   ├── config/                 # HoloConfig (JSON persistence)
│   ├── price/                  # PriceService (background bazaar lookups)
│   ├── session/                # SessionTracker (slayer/fishing counters)
│   ├── render/                 # HoloRenderer (world submission), HoloGeometry, HoloText
│   └── ui/                     # HoloPanel + components + the8 feature panels
└── mixin/                      # HudMixin, ChatMixin, MinecraftMixin (input routing)
```

**Adding a new panel** is three steps: subclass `HoloPanel`, lay out components in the
constructor, and register it in `SkyblockQolClient` via `HOLO.register(id, Factory)` —
the console button and persistence come for free. Adding a new component type means
implementing `render(HoloDraw, HoloFrame)` — geometry and text both come for free.

---

## Roadmap

- [x] Holo **toast notifications** when a chat rule matches (animated cards flying in)
- [x] **Theme presets** (cyan / amber / magenta / green) + free hue slider, persisted JSON config
- [x] **Panel profiles** — save & restore layouts (default, farming, dungeon)
- [x] **World waypoint markers** with distance labels
- [x] **XP/hour bar chart** widget on the dashboard
- [x] **ModMenu** integration for an in-game settings screen
- [x] More languages (English, German, Czech, Chinese)
- [x] **Mini radar** with heading-up entity pips
- [x] **Daily/weekly checklist** with automatic reset
- [x] **Roster panel** (tab list + latency)
- [x] **Bazaar price panel** + tooltip price enrichment
- [x] **Milestone toasts** (skill level-ups)
- [x] **Session summary on join** with slayer/fishing/sea counters
- [x] **Performance gauge** (FPS, frame time, ping, memory)
- [x] **Full persistence** (panels, waypoints, checklist, settings)

---

## License

[MIT](LICENSE)
