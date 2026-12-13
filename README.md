<div align="center">

<img src="assets/HEXA%20Neon%20Minecraft%20Performance%20Banner.png" alt="Hexa by MineHX: 2,000 players at 20 TPS, 9.4 ms per tick at 1,000 players, 0.33 ms per tick at 60 players" width="100%">

# Hexa
### High-Performance Minecraft Server Software by MineHX

**Hexa** is a high-performance Minecraft server built to hold large player counts at low tick times. It combines smart packet batching with deep tick-level optimizations: heavy work is spread evenly across ticks, idle players and mobs rest, and worlds, players and pathfinding run in parallel.

[![Website](https://img.shields.io/badge/Website-minehx.com-333333?style=for-the-badge&logo=google-chrome&logoColor=007bff)](https://minehx.com)
[![Build](https://img.shields.io/github/actions/workflow/status/burnet01/Hexa/build.yml?branch=main&style=for-the-badge&label=Build)](https://github.com/burnet01/Hexa/actions/workflows/build.yml)
[![Download](https://img.shields.io/github/v/release/burnet01/Hexa?style=for-the-badge&logo=github&label=Download&color=333333)](https://github.com/burnet01/Hexa/releases/latest)

</div>


## Download

Hexa is a drop-in replacement for Purpur: **grab the latest jar from the [Releases tab](https://github.com/burnet01/Hexa/releases/latest)** and run it like any Purpur server. Every push to `main` is built and released automatically, and `/update` in-game fetches the newest build for you.

Every change from vanilla behavior can be turned off in `hexa.yml`. Coming from Pulse? Your `pulse.yml` becomes `hexa.yml` on first start, and the command is now `/hexa`.

## Performance Innovations

| Feature | Description |
| :--- | :--- |
| **Logical Batching** | Groups packets within a tick to prevent network congestion. |
| **Virtual Blocks** | Persistent client-side blocks that survive chunk updates. |
| **Smart Throttling** | Prioritizes combat and critical data over background updates. |
| **Spread Ticks** | Joins, chunk saves, spawning and other heavy work are split across ticks instead of spiking one. |
| **Resting Entities** | Idle players, mobs, minecarts and block entities skip work until something changes. |
| **Parallel Ticking** | Worlds, players, sensors, tracker scans and pathfinding run on worker threads. |
| **Hub Mode** | Holds large crowds in one place by limiting who each player sees. |

## Benchmarks

GravelHost Premium plan, Dallas, Ryzen 9 5950X, 10 GB of RAM, stock flags. Every run held **20 TPS**.

| Test | MSPT |
|---|---:|
| 60 players (AFK, walking, fighting) | **0.33** |
| 1,000 players spread over 1,000×1,000 | **6.9** |
| 1,000 players in one spot | **9.4** |
| 2,000 players spread over 1,000×1,000 | **17.4** |
| 2,000 players in one spot | **19.4** |

📊 **[Full benchmarks, our progress over 114 builds, and recommended hardware →](docs/BENCHMARKS.md)**

## Why is this free?

MineHX is a team, not a company: server owners who wanted a server that didn't run like crap or cost north of $350. Hexa is GPLv3 like Paper and Purpur, so a closed paid jar was never on the table anyway. No paywalled features, ever.

- 💬 **[Why TF did we release this for free?!??!??!?](docs/WHY-FREE.md)**
- ⚔️ **[Hexa vs. the paid jars](docs/PAID-JARS.md)**: a side-by-side of every paid jar we could find, best game modes, and whether paid is worth it.

## Plugin developers

The API is on a Maven repository hosted on GitHub Pages (no login), next to PaperMC's:

```kotlin
repositories {
    maven("https://burnet01.github.io/Hexa/")
    maven("https://repo.papermc.io/repository/maven-public/")
}
dependencies {
    compileOnly("com.minehx.hexa:hexa-api:1.21.11-R0.1-SNAPSHOT")
}
```

## Building

JDK 21, then `./gradlew applyAllPatches createMojmapPaperclipJar`. The jar lands in `hexa-server/build/libs`. Pull requests welcome: see [Contributing](CONTRIBUTING.md).

## Credits

Hexa is a fork of [**Pulse**](https://github.com/Pulse-MC/Pulse) by Tizis and the [Pulse-MC team](https://github.com/Pulse-MC), who built the packet batching, the virtual block and entity API, and this README's design. Thank you! Hexa also builds on [Purpur](https://github.com/PurpurMC/Purpur), [Paper](https://github.com/PaperMC/Paper) and Spigot.

Use it, fork it, change it. Just **credit MineHX, Hexa and Pulse** with a link back, and **please don't resell it**. Details in [LICENSE.md](LICENSE.md).

---

<div align="center">
  <a href="https://minehx.com"><img src="assets/logo.png" alt="MineHX" width="120"></a><br>
  <b>Hexa by <a href="https://minehx.com">MineHX</a></b><br>
  <sub>MineHX is a team, not a company.</sub>
</div>
