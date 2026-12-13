<div align="center">

<img src="assets/HEXA%20Neon%20Minecraft%20Performance%20Banner.png" alt="Hexa by MineHX: 2,000 players at 20 TPS, 9.4 ms per tick at 1,000 players, 0.33 ms per tick at 60 players" width="100%">

# Hexa
### High-Performance Minecraft Server Software by MineHX

**Hexa** is a high-performance Minecraft server built to hold large player counts at low tick times. It combines smart packet batching with deep tick-level optimizations: heavy work is spread evenly across ticks, idle players and mobs rest, and worlds, players and pathfinding run in parallel.

[![Website](https://img.shields.io/badge/Website-minehx.com-333333?style=for-the-badge&logo=google-chrome&logoColor=007bff)](https://minehx.com)
[![Build](https://img.shields.io/github/actions/workflow/status/burnet01/Hexa/build.yml?branch=main&style=for-the-badge&label=Build)](https://github.com/burnet01/Hexa/actions/workflows/build.yml)
[![Download](https://img.shields.io/github/v/release/burnet01/Hexa?style=for-the-badge&logo=github&label=Download&color=333333)](https://github.com/burnet01/Hexa/releases/latest)

</div>

## Project Overview

Hexa replaces standard protocol handling with a smart batching system and reworks the server tick so it stays flat under load. Every change from vanilla behavior is on by default and can be turned off in `hexa.yml`.

---

## Server Administrators

Hexa is a drop-in replacement for Purpur. Download the latest JAR from our website and run it just like you would run a standard Purpur server.

**Download Hexa from the [Releases tab](https://github.com/burnet01/Hexa/releases/latest).** Every push to `main` is built and published there automatically as `Hexa-<version>-b<build>.jar`. The newest 5 builds are kept.

Switching from Pulse? Your `pulse.yml` is renamed to `hexa.yml` on first start. The admin command is now `/hexa`, and permissions are `hexa.*`.

---

## Plugin Developers

Hexa provides a specialized API for advanced networking control and virtual entity/block management.

### Maven Repository
The Hexa API is published to a Maven repository on GitHub Pages; no login needed. It also needs PaperMC's repository, which hosts the API's own dependencies, as Paper's API does:

```xml
<repository>
    <id>hexa</id>
    <url>https://burnet01.github.io/Hexa/</url>
</repository>
<repository>
    <id>papermc</id>
    <url>https://repo.papermc.io/repository/maven-public/</url>
</repository>

<dependency>
    <groupId>com.minehx.hexa</groupId>
    <artifactId>hexa-api</artifactId>
    <version>1.21.11-R0.1-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```

### Gradle (Kotlin DSL)
```kotlin
repositories {
    maven("https://burnet01.github.io/Hexa/")
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("com.minehx.hexa:hexa-api:1.21.11-R0.1-SNAPSHOT")
}
```

* The API jar is attached to every [release](https://github.com/burnet01/Hexa/releases). The Maven repository above also has its sources and Javadoc jars.

---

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

---

## Benchmarks

Every optimization in Hexa is its own patch, and every build was measured before the next one. A build is called `pN` after the number of patches in it. MSPT is milliseconds per tick: a server needs under 50 ms to hold 20 TPS, and lower leaves more room for plugins and players. **Every run below held 20 TPS with no kicks.**

### Latest results (build p114)

Host: a [GravelHost](https://gravelhost.com) **Premium** plan in Dallas with 10 GB of RAM, on an **AMD Ryzen 9 5950X** (16 cores / 32 threads) shared with other customers. Hexa ran as a plain `server.jar` with the panel's stock startup flags.

| Test | Average MSPT | Notes |
|---|---:|---|
| 60 players: 21 AFK, 33 walking, 6 fighting | **0.33** | p99 0.71 to 0.88; was 1.18 at the start of this round (p93) |
| 2,000 players in one spot (p108) | **19.4** | p50 17.5, p95 32.3; 0 wrong positions of 3,992,324 player pairs |
| 2,000 players spread over 1,000×1,000 (p114) | **17.4** | p95 about 31; 0 wrong positions of 1,166,876 tracked pairs |
| 1,000 players spread over 1,000×1,000 (p114) | **6.9** | p95 about 10; 0 wrong positions |
| 1,000 players in one spot (p83) | **9.4** | opt-in parallel player ticks on 16 threads; 12.9 on one |

### How we got here

**Stage 1: 100 players** (laptop, Ryzen AI 7 350, 8 cores / 16 threads). We started from the original Pulse build.

| Test | Start | Best | Change |
|---|---:|---:|---|
| Factions (60% idle, 30% walking, 10% PvP) | 11.86 | **4.18** (p37) | 2.8× faster; 3.37 with mob AI frozen (p43) |
| Crowd (everyone moving and attacking every tick) | 9.82 | **4.54** (p34) | 2.2× faster |
| 100 players joining at 50 per second, p99 tick | 46.4 | **25.6** | 45% lower spikes |

**Stage 2: 300 to 500 players** (laptop)

| Test | Result |
|---|---|
| 300 players, factions, mob AI on | 7.01 MSPT |
| 300 players spread over three worlds | 10.60 → **6.80** with parallel world ticking |
| 500 players in one crowd | 14.75 (p53) → 12.74 (p56) → **8.39** (p75) |

**Stage 3: 1,000 players** (laptop)

| Test | First run | Best |
|---|---:|---:|
| 1,000 in one spot | 27.52 (p70) | **13.00** (p76) |
| 1,000 spread over three worlds, mob AI on | 31.43 (p59) | **14.15** (p76) |

**Stage 4: a real shared host** (GravelHost Budget plan, Dallas, 10 GB of RAM, Ryzen 5 5600G, other customers keeping the machine 60%+ busy, stock flags, 1,000 players in one spot)

| Build | Crowd MSPT | When 1,000 players join | When everyone quits |
|---|---:|---|---|
| p76 | 28.5 to 35.8 | not measured | one 2 to 2.7 second freeze |
| p78 | 24.8 | 14.9 TPS | longest tick 65 to 96 ms |
| p80 | 22.5 | **20 TPS** | longest tick **51 ms** |
| p82, parallel player ticks | **16.4** | | |

**Stage 5: moving to a GravelHost Premium plan** (Dallas, 10 GB of RAM, Ryzen 9 5950X). 1,000 players in one spot went from 12.9 MSPT on one player tick thread to **9.4** on sixteen (p83). 300 players flying into new terrain went from 22.8 to **18.9** (p85).

**Stage 6: the lowest possible tick at normal player counts.** With 60 mixed players, the laptop went from 2.22 (p86) to 1.80 (p88). On the 5950X, resting idle players and mobs, spreading heavy work across ticks, and splitting joins took the average from **1.18 (p93) to 0.33 (p114)**. The emptiest ticks now take 0.08 to 0.12 ms.

### How we test

- Players are lightweight bots on the same machine, at simulation distance 6. Runs last 60 to 120 seconds, with a Java Flight Recorder profile of every run.
- After each run the bots check that everyone sees everyone else in the right place ("wrong positions").
- Crowd tests freeze mob AI so they measure players, not mobs; the spread and factions tests keep it on where noted. Parallel player ticks are opt-in and marked where used.
- Bots are not real players, and most runs have no plugins listening to events. Real servers will see higher numbers. Results on shared hosts vary by about 20% between runs.

---

## Recommended Hardware

The Minecraft server runs its main loop on a single core, so **single-core speed matters most**. More cores help Hexa's parallel features (world, player and pathfinding threads), and RAM depends on your world and plugins.

| Server size | CPU | Threads | RAM |
|---|---|---|---|
| Up to 100 players | i7-6700K class or newer (PassMark single-thread 2,500+) | 2+ | 4 to 6 GB |
| 100 to 500 players | Ryzen 5000 / Intel 12th gen or newer (3,200+) | 4+ | 8 to 10 GB |
| 500 to 2,000 players | Ryzen 9 5900X / 5950X or newer (3,400+) | 8+, for parallel player ticks | 10 to 16 GB |

All of our host results used 10 GB of RAM, including the 2,000-player run. Our test worlds are small and the bots carry little, so real servers should plan for more.

### How your CPU compares

The estimates scale our measured 5950X results by each CPU's [PassMark](https://www.cpubenchmark.net) single-thread rating. They are estimates, not measurements. The 1,000-player column uses the single-thread result (12.9 ms), before the opt-in parallel player ticks that bring the 5950X to 9.4 ms.

| CPU | Single-thread rating | 60 players (est. MSPT) | 1,000 in one spot (est. MSPT) |
|---|---:|---:|---:|
| AMD Ryzen 9 9950X | 4,726 | 0.24 | 9.5 |
| Intel Core i9-14900K | 4,690 | 0.24 | 9.6 |
| AMD Ryzen 9 7950X | 4,251 | 0.27 | 10.6 |
| Intel Core i5-12600 | 3,817 | 0.30 | 11.8 |
| AMD Ryzen 7 7800X3D | 3,761 | 0.31 | 11.9 |
| **AMD Ryzen 9 5950X (tested)** | **3,477** | **0.33** | **12.9** |
| AMD Ryzen 9 5900X | 3,465 | 0.33 | 12.9 |
| AMD Ryzen 5 5600G | 3,180 | 0.36 | 14.1 |
| Intel Core i7-6700K | 2,500 | 0.46 | 17.9 |
| Intel Xeon E5-2680 v4 (common on budget hosts) | 1,929 | 0.59 | 23.3 |

Every CPU in the table stays under 50 ms, the limit for 20 TPS, with 1,000 players in one spot.

**A busy shared host matters as much as the chip.** On a GravelHost Budget plan (Ryzen 5 5600G) that other customers kept 60%+ busy, 1,000 players measured 22.3 MSPT, not the estimated 14.1. Ask your host which CPU your plan runs on and how many servers share it. The 7800X3D's large cache often helps Minecraft more than its rating suggests.

---

## Compiling from Source

To compile Hexa, you need JDK 21 and an active internet connection.

1. Clone this repository.
2. Run `./gradlew applyAllPatches`.
3. Run `./gradlew createMojmapPaperclipJar`.

The compiled jar will be located in the `hexa-server/build/libs` directory.

---

Creating Pull Request
------
See [Contributing](CONTRIBUTING.md)

---

## Why TF did we release this for free?!??!??!?

Honestly? A few reasons.

### Where we're coming from

We're not a company at all. MineHX is a team: a few people who have been in the Minecraft server community for a long time, running servers, playing on them and watching them fall over. Every one of us has been there: a crowd shows up for an event, TPS drops, the chat fills with "lag??", and the fix on offer is a better machine or a premium jar.

All we ever wanted was a Minecraft server that didn't run like crap and didn't cost north of $350 for something simple. So we built the thing we wished existed, measured every change, and now it's yours too.

### It's the right thing to do (and the license agrees)

We couldn't sell it as a closed jar even if we wanted to. Hexa is built on Paper and Purpur, which are licensed under the GPLv3. That license says anyone who gets a build also gets the source code. Locking Hexa behind a paywall would break the license of the projects we stand on, and it wouldn't be fair to the people who built them. Hexa only exists because Paper, Purpur, Spigot and Pulse were shared first.

### Hexa vs. the paid jars, side by side

We looked up every paid server jar we could find for Minecraft 1.21.x to 26.x, Folia forks included, like TequilaSpigot by Kore Development ([mckore.com](https://mckore.com)). Everything below comes from each product's own website or marketplace listing as of December 2026. Prices change often and many were on sale. **✅ means it's stated on their website, listing or shipped config; ❔ means they don't say either way**, not that it's missing. Every Paper-based jar has `/tps` and the bundled spark profiler. **≈** means we're assuming it from Kore's other jars by the same team (WindSpigot and WineSpigot); TequilaSpigot's own listing doesn't say.

| | **Hexa** | UniverseSpigot | Pufferfish+ | FlameMC | EfficiencySpigot | NusaSpigot | Cosmos | TequilaSpigot |
|---|---|---|---|---|---|---|---|---|
| **Price** | **Free** | $70 **per major Minecraft version** (1.21.11 and 26.2 = $140); "Plus" $60/month on top; PayPal or crypto | Only with Pufferfish Host plans | $35.99 (sale, from $59.99) | $48.50 (sale, from $97) | $21.99 (sale, from $39.99) | $47.97 | $300 |
| **License** | GPLv3, forever, unlimited servers | Up to 6 server IPs per major version; no trials; buy through a Discord ticket | Hosting customers only | 12-month or permanent | Paid license | Paid license | Paid license | Paid license; 24-hour trial |
| **Source code** | ✅ Open | ❌ Closed (decompiling prohibited) | ❌ Private fork | ❔ | ❔ | ❔ | ❔ | ❔ |
| **Refunds** | Nothing to refund | ❌ No refunds | 24 hours (hosting) | ❔ | ❔ | ❔ | ❔ | ❔ |
| **Minecraft version** | 1.21.11 | 1.20.1, 1.20.2, 1.20.4, 1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.7, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2 | ❔ | 26.3 | 1.21.11, 26.3 | 1.21.11, 26.1.2, 26.2 | 1.21 to 26.x | 1.20, 1.21.11, 26.2, 26.3 |
| **Based on** | Purpur | Paper, with some Pufferfish features | Pufferfish | Canvas (Folia) | Paper | Paper | Leaf | Spigot |
| **Async pathfinding** | ✅ | ❔ | ✅ | Opt-in (`async-pathing`, needs `frozen-phase`) | ❔ | ❔ | Inherited from Leaf | ❔ |
| **Async / multithreaded entity tracker** | ✅ Parallel tracker scans | ❔ | ✅ | ❔ | ❔ | ❔ | ❔ | ✅ Async entity tracking |
| **Multithreading** | ✅ Parallel worlds, players, sensors (opt-in) | ❔ | ❔ | ✅ Folia regions + lane threads for heavy chunks (on) | ❔ | ❔ | ❔ | ❔ |
| **Entity culling** | ✅ Raytraced (opt-in) | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ Built-in invisible regions |
| **Anti-xray** | ✅ Paper's built-in | ✅ Raytraced | Paper's built-in | Paper's built-in | Paper's built-in | Paper's built-in | Paper's built-in | ❔ |
| **Packet batching** | ✅ Smart batching | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ Network manager tuned for bursts of cannon packets |
| **Spread heavy work across ticks** | ✅ Joins, saves, spawns, lightning | ❔ | ❔ | ✅ Per-tick chunk budget skips over-budget chunks (on) | ❔ | ❔ | ❔ | ≈ Async player file saving |
| **TPS / MSPT tools** | ✅ `/tps`, spark, Purpur's `/tpsbar`, plus `/hexa bar` and `/hexa stats` | `/tps`, spark; free spark-based estimate of your gains via a ticket before buying; performance diagnosis (Plus) | `/tps`, spark | `/tps`, spark; thread census report, `/canvas chunkthreads status` | `/tps`, spark | `/tps`, spark; live monitoring | `/tps`, spark; dashboard, lag finder | `/tps` |
| **Toggle each change** | ✅ Every change, in `hexa.yml` | ❔ | ❔ | ✅ Per-module config with kill switches | ❔ | ✅ Per-module controls | ❔ | ✅ Yes. The listing doesn't say, but we know the owner, golfing, and everything they make is configurable |
| **Plugin compatibility** | Full Paper / Purpur API | Paper API; known incompatible: MiniaturePets, ClassGraph, Java agents | Pufferfish API | 114 reviewed plugins (Folia rules) | Paper API | Paper API | Leaf / Paper API | Spigot API |
| **Combat** | ✅ Hit and damage packets skip batching and go out at once; cheaper swing checks | ✅ Fast crystals | ❔ | ❔ | ❔ | ❔ | ✅ 1.8 combat | ≈ Configurable knockback and armor damage |
| **TNT / explosions** | ✅ TNT merging; a chunk with 512+ block changes in one tick gets one chunk resend instead of hundreds of block packets | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ Optimized TNT (WineSpigot techniques), optimized obsidian destroyer, 1.8 or 1.20 cannons |
| **Redstone** | Paper's Alternate Current option (no Hexa patch yet) | Paper's option | Paper's option | Paper's option | Paper's option | Paper's option | Paper's option | ≈ Cached redstone power checks (about 60% fewer dispenser lookups) |
| **Falling blocks (sand, gravel)** | Nothing extra yet | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ Optimized sand (WineSpigot techniques) |
| **Hoppers & block entities** | ✅ Furnaces, smokers, blast furnaces, brewing stands and campfires skip their ticks while not in use; compact ticker lists | ❔ | ❔ | ✅ Furnaces, brewing stands and spawners in heavy chunks tick on lane threads (hoppers stay on the region thread) | ❔ | ❔ | ❔ | ≈ Optimized entities and spawners |
| **Fixes and extras** | ✅ Lag Shield (lowers view and simulation distance during a lag spike, then restores it); SOTW grace period with a bossbar; hub mode; virtual block and entity API; mob AI modes; global spawner values; footstep, leaf decay and advancement toggles; startup config optimizer | ✅ Backported exploit fixes; AntiESP (section culling) | Async pathfinding and entity tracker "and more" | ✅ Compatibility layer for 114 reviewed plugins; thread census report; per-module kill switches | ❔ | ✅ Lag shield and hub mode (Hexa's versions were inspired by these); virtual block and entity API; guided setup | ✅ Lag watcher and lag analyzer; faster chunks; vanilla gameplay | ✅ Basic exploit fixes; Log4j patch; WorldEdit/FAWE command crash fixes; freecam fix; ≈ invisible regions, optimized protection blocks, cane script alerts, `caneRandomTickSpeed` gamerule, Forge mod check command, vanilla behavior options |
| **Higher-tier extras** | None. There's only one tier and it's free | ✅ Plus ($60/month): custom features and patches, private API integrations, dedicated support, in-depth performance diagnosis, "additional performance solutions" | Comes with Pufferfish Host plans | Permanent license instead of 12 months | ❔ | ❔ | ❔ | ❔ |
| **Self-updating** | ✅ `/update` from GitHub | ❔ | Via host panel | ❔ | ❔ | ❔ | ❔ | ❔ |
| **Published benchmarks** | ✅ **2,000 spread: 17.4 ms; 2,000 in one spot: 19.4 ms; 1,000 spread: 6.9 ms; 1,000 in one spot: 9.4 ms; 60 players: 0.33 ms (all 20 TPS)** | None published. We've seen its performance first-hand: it handles about 2,000 players pretty easily | None ("30% more performance" claim) | Claims 1,000 players at 20 TPS with the load split evenly over 16 cores at about 26% use each, "4x more ticks per second", a region tick down from 200 ms to 13 ms | None ("1000+ players in one place" claim) | Claims 1,000 spread: 14.6 ms (19.6–20 TPS); 1,000 in a hub: 40 ms (19.6 TPS); 2,000 spread: 29.7 ms; 2,000 in a hub: 34.8 ms, showing only the nearest 16 players | None | ≈ Sister jar WineSpigot (1.12.1) vs. its previous build: cannons −71.7% tick time (15,138 to 4,278 ms across 8 cannons), players −30%, entities −10% |

Our numbers come with their test setup (a GravelHost Premium plan in Dallas, Ryzen 9 5950X, 10 GB of RAM, bot players) and the full history is in [Benchmarks](#benchmarks). The paid jars' numbers are their own claims, quoted as published; they don't say what hardware they used.

#### The closest head-to-head: NusaSpigot

NusaSpigot is the only paid jar that publishes crowd tests like ours, so here they are together. Lower is better; 50 ms is the limit for 20 TPS.

| Test | Hexa (MSPT) | NusaSpigot (MSPT, claimed) |
|---|---|---|
| 1,000 players in one spot / 40×40 hub | **9.4** | 40 (19.6 TPS) |
| 2,000 players in one spot / 40×40 hub | **19.4** | 34.8 (each player sees only the nearest 16) |
| 1,000 players spread over 1,000×1,000 | **6.9** (20 TPS) | 14.6 |
| 2,000 players spread over 1,000×1,000 | **17.4** (20 TPS) | 29.7 |
| Fixes and extras | Lag Shield, SOTW grace period, hub mode, virtual block and entity API, mob AI modes, global spawner values, footstep / leaf decay / advancement toggles, startup config optimizer, `/update` | A lag shield and hub mode like Hexa's (where we got those ideas), a virtual block and entity API, plus guided setup, live TPS/MSPT monitoring and per-module controls |

Grain of salt: different hardware, different bots, and NusaSpigot's 2,000-player hub only sends each player their 16 nearest neighbours, while Hexa's test checked that every player saw all 1,999 others in the right place. Our spread tests ran on December 13, 2026 on the same 5950X host: bots walked to random spots across a 1,000×1,000 area (the terrain was generated by a warm-up run first), and 0 of 1.17 million tracked player pairs were out of place.


#### Best game modes

Which jar fits which kind of server, going by what each one is built for and what it lists. This is our read, not a promise, and where UniverseSpigot fits it ranks above us. It's the best there is. Any of them can run any game mode, and your plugins and player count matter more than the label.

| Game mode | What it needs most | Best picks, best first |
|---|---|---|
| **SMP / Survival** | Cheap players, chunk loading, mob AI | **UniverseSpigot** › Hexa › Pufferfish+ › NusaSpigot |
| **Lifesteal SMP** | PvP packets on time, crowds at spawn | **UniverseSpigot** › Hexa |
| **Hardcore / UHC** | A fresh world each round, PvP | **UniverseSpigot** › Hexa › Cosmos |
| **Factions** | TNT, sand, explosions, spawners, raids | **TequilaSpigot** › UniverseSpigot › Hexa |
| **HCF** | Cannons, combat tags, SOTW grace period | **TequilaSpigot** › UniverseSpigot › Hexa (built-in SOTW) |
| **Cannon-heavy raiding** | TNT and sand above everything else | **TequilaSpigot** (1.8 or 1.20 cannon mechanics) |
| **Skyblock / OneBlock** | Spawners, farms, hoppers, block entities | **UniverseSpigot** › Hexa (global spawner values, sleeping furnaces) › TequilaSpigot |
| **Prison** | Mines resetting, big block updates, crowds at /warp | **UniverseSpigot** › Hexa (bulk chunk resends) › TequilaSpigot |
| **Gens / Tycoon** | Thousands of block entities and item drops | **UniverseSpigot** › Hexa › TequilaSpigot · *Minestom* (possible, but a LOT of work) |
| **BoxPvP** | Hundreds of players in a small box | **UniverseSpigot** › Hexa (hub mode, crowd tracking) › EfficiencySpigot · *Minestom* (possible, but a LOT of work) |
| **KitPvP / FFA** | Hits and knockback sent instantly | **UniverseSpigot** › Hexa › Cosmos · *Minestom* (possible, but a LOT of work) |
| **Practice / Duels** | Combat feel, with 1.8 or modern 1.21 combat | **Cosmos** (1.8 combat) › TequilaSpigot (configurable knockback) › UniverseSpigot (1.21 combat) › Hexa (1.21 combat) · ⭐ *Minestom* (cheapest instances) |
| **Crystal PvP** | Fast end crystals | **UniverseSpigot** (fast crystals) · *Minestom* (possible, but a LOT of work) |
| **Hubs / Lobbies** | Huge crowds standing in one place | **UniverseSpigot** › Hexa (hub mode) › NusaSpigot (hub mode) › EfficiencySpigot · ⭐ *Minestom* (cheapest instances) |
| **Events / Tournaments** | Mass joins and quits, one crowded spot | **UniverseSpigot** › Hexa (spread joins and quits, lag shield) › EfficiencySpigot · ⭐ *Minestom* (cheapest instances) |
| **Minigames (BedWars, SkyWars, Build Battle)** | Many small worlds, fast resets | **UniverseSpigot** › Hexa (parallel world ticking) · ⭐ *Minestom* (cheapest instances) |
| **Earth / Towny / Nations** | A huge world with players spread far apart | **FlameMC** (Folia regions) › UniverseSpigot › Hexa (cheap spread-out players) |
| **Anarchy** | Endless new chunks, no resets | **FlameMC** › UniverseSpigot › Hexa |
| **Creative / Plots** | Lots of loaded chunks, WorldEdit | **UniverseSpigot** › Hexa › TequilaSpigot (WorldEdit/FAWE crash fixes) |
| **Parkour / Adventure maps** | Few players, low tick time | Any of them · ⭐ *Minestom* (cheap instances) |
| **Modded-style RPG / MMO** | Many custom mobs, plugin-heavy | **UniverseSpigot** › Hexa › Pufferfish+ (async pathfinding) · *Minestom* (possible, but a LOT of work) |

**About Minestom.** [Minestom](https://github.com/Minestom/Minestom) is not a server jar like the others on this page. It's a free, open-source library for writing your own Minecraft server in Java code. Because it starts with nothing, each instance is incredibly cheap. Some minigame networks choose it for their game servers, though it's rarely the first pick. Where it really shines is custom-made projects: things that couldn't be done on Spigot at all, and mainly Hypixel-style networks, where it runs a lot smoother. Done well, it scales to **very large** servers, think around 2,500 players on one server at 20 TPS.

**Please read this carefully before choosing Minestom.** When we say it starts with nothing, we mean *nothing*. Out of the box, a Minestom server has:

- **No terrain.** No world generation, no caves, no biomes, no trees. The flat world in Minestom's own getting-started guide is the "default", and even that is a few lines of code you write. Anything else, you load or generate yourself.
- **Worlds don't save.** Unless you write the saving and loading, everything is gone when the server stops.
- **No PvP.** No hit detection, no damage, no knockback, no armor, no death. **No enchantments register**: Sharpness, Protection and the rest do nothing until you code them.
- **No mobs that act like mobs.** Minestom gives you the building blocks for AI, but no zombie knows how to be a zombie, nothing spawns on its own, and no animal breeds. Use a spawn egg and **nothing spawns**.
- **No item dropping.** Break a block and nothing drops. Press Q and nothing happens.
- **No commands.** Not `/gamemode`, not `/tp`, not `/give`. Every command is one you write.
- **No survival gameplay.** No crafting, no furnaces, no redstone, no hunger, no inventories that work like vanilla.

Every single one of those is something you write yourself, in code. There is a real community behind Minestom, and there are libraries to help you get started, like ones for PvP or world loading. But for your exact use case, unless someone has already built it, shown it off and open-sourced it, **you're on your own**: you put the pieces together and you keep them working.

*Everything you thought was Minecraft was a lie. That was Spigot building it for you. This is Minestom.*

**YOU'D BE BUILDING MINECRAFT BY HAND, FROM SCRATCH.**

**How long would it take?** Rough guesses, from our own attempts:

| Project | Time on Minestom |
|---|---|
| A practice server, arena PvP or one simple minigame | The shortest. Weeks, not months |
| A polished minigame network | Months |
| A Factions server that actually feels right | Many months |
| A UHC server | A **very** long time. You need survival worldgen, mobs, crafting, enchanting, PvP and more, all by hand. **At that point, just use a fork of Paper.** |

We say this from experience. We tried building three separate Minestom servers and polishing them, and we got this Paper fork fast and stable **a lot** quicker, and better, than any of them. That's not meant to scare anyone off learning Minestom: it's a great project, and building a server from nothing teaches you more about Minecraft than anything else. Just go in knowing what you're signing up for.

> [!WARNING]
> **Minestom does not support Bukkit, Spigot or Paper plugins, and it does not support modern anticheats.** Anticheats are the main concern: there's no Grim, Vulcan or anything like them to drop in, so you either write your own or go without.
>
> For anything survival-like (SMP, Factions, Skyblock and so on) that means rebuilding the whole game. It's possible, but it's a LOT of work. It's a job for a **team of developers**, not a weekend: expect a couple of weeks to months of work, even with AI writing the code for you.

### Are paid jars actually worth it?

Honestly? **Sometimes, yes.** A good paid jar is real work by people who know what they're doing, and you're paying for their time, their support and their testing.

**UniverseSpigot** is the best example we know. We've seen it first-hand: it handles around 2,000 players with ease, and it's the jar we measured ourselves against from day one. If you can afford it and you want someone on call, it's a fair buy.

**Paid is worth it when:**

- **You want someone to message.** A paid license usually comes with a Discord ticket and a person who answers it. If you don't have a developer on staff, that's worth a lot.
- **You want it tuned for you.** Drop in the jar and the settings are already aggressive. No reading configs.
- **You need a niche feature.** Fast crystals, 1.8 combat, anti-ESP or switchable cannon mechanics matter a lot to some PvP and factions networks, and the free jars rarely have them.
- **A bad night costs more than the license.** On a big network, one laggy event can cost you more players than the jar costs.

**Reasons that aren't enough on their own:**

- **Word of mouth.** When a big server says "we run X and hold 1,000 players", that carries weight, but ask for the numbers anyway.
- **"Paid must be better."** Sometimes it is. Often it's the same free upstream with a price tag.

Hexa's answer to the first two reasons: open an [issue](https://github.com/burnet01/Hexa/issues) and we'll help, and every optimization we think is important is already turned on by default.

**Free is enough when:**

- You run a small or mid-size server. Hexa, Paper and Purpur all hold 20 TPS well past where most servers ever get.
- You're comfortable reading a config file, or opening an issue and asking.
- You want to see the source, change it, or fix it yourself when something breaks.
- You'd rather spend the money on better hardware. A faster CPU helps every jar, paid or free.

**Before you buy any paid jar, ask:**

- **Can I see numbers?** Ask for MSPT under a player count like yours, or a spark profile. TPS alone tells you little, since every jar reads 20 until it falls over.
- **Is there a trial?** Some offer one (TequilaSpigot has 24 hours), some don't (UniverseSpigot).
- **What's the refund policy?** Several have none at all.
- **How is it licensed?** Look for per-version pricing, IP limits and whether updates to the next Minecraft version cost extra.
- **Do my plugins work?** Ask for their list of known incompatibilities.
- **Will you still be around in a month?** *Hm hm, Diz.* (BeerSpigot's owner disappeared, and even the older versions went with them.) Plenty of paid jars vanish a few weeks after the sales come in, and a closed-source jar nobody updates is stuck on that version forever. Don't count how many updates they've made; look at **how often** they ship. Every week is fine. Every month means that when you hit a bug, you wait a month while they get through everyone else's problems before yours gets fixed.

**What we learned from them:**

Paid jars showed us what was possible. UniverseSpigot proved a single server can hold thousands of players smoothly, and that gave us a bar to chase. The Folia-based jars showed how far threading can go, the factions jars showed that TNT, sand and cannons deserve their own work, and NusaSpigot gave us the ideas behind Hexa's lag shield and hub mode. Hexa wouldn't be what it is without people setting that bar first. Thank you.


#### I-it's not like we wanted to beat UniverseSpigot or anything!

<p align="center"><img src="assets/momo-deviluke-to-love-ru.gif" alt="An anime girl pouting with an angry mark: it's not like we care or anything!" width="220"></p>

Okay, fine. Full disclosure: when we started optimizing, the bar we kept measuring ourselves against was **UniverseSpigot**, the one everyone calls the best of the best. A factions server running it holds 20 TPS at **0.2 ms per tick with 60 players**, and we wanted *that*.

Hexa is at **0.33 ms per tick with 60 players**. So no, we haven't caught it yet. It's a different server with a different workload, so it's not a fair race anyway, and it's not like we keep a sticky note with "0.2" on the monitor. B-baka! 😤

The 0.2 ms target is still open, and we're still going.

### Our promise

- **No paywalled features.** Every feature in Hexa is in the free build. There is no "pro" version.
- **The source stays open.** Every build on the Releases tab is built from this repository by GitHub Actions, in public.
- **No surprises.** Every change from vanilla behavior has its own on/off switch in `hexa.yml`.

### How you can help

- ⭐ **Star the repository** so other server owners can find it.
- 🐛 **Report bugs** in [Issues](https://github.com/burnet01/Hexa/issues), with your `/version` output.
- 📊 **Share a benchmark** from your own hardware and player counts. Real numbers from real servers help everyone.
- 🔧 **Send a pull request.** See [Contributing](CONTRIBUTING.md).
- 💬 **Tell a friend** who's fighting lag on their server.

---

## Credits

Hexa is a fork of [**Pulse**](https://github.com/Pulse-MC/Pulse), created by Tizis and the [Pulse-MC team](https://github.com/Pulse-MC). The packet batching system, virtual block and entity API, and this README's design come from their work. Thank you!

Hexa also builds on [Purpur](https://github.com/PurpurMC/Purpur), [Paper](https://github.com/PaperMC/Paper) and Spigot. See [LICENSE.md](LICENSE.md).

### Using Hexa's code

- **Use it, fork it, change it, run it anywhere.** That's what it's here for.
- **Credit us.** If you use Hexa's code, keep the credits to MineHX, Hexa and Pulse, with a link back to this repository.
- **Don't resell it.** Hexa is free and we want it to stay that way, so please don't take it and sell it as a paid jar. Build on it, share it, just don't put a price tag on our work.

Hexa is GPLv3 like everything it's built on, and the GPL itself is the legal license: anyone who shares a modified Hexa must also share its source under the GPL. The rules above are our terms for MineHX's own patches; see [LICENSE.md](LICENSE.md).

> **MineHX is a team, not a company.** We're a group of people who build this in our spare time. There's no business, no paid tier and nothing for sale.

---

<div align="center">
  <a href="https://minehx.com"><img src="assets/logo.png" alt="MineHX" width="120"></a><br>
  <b>Hexa by <a href="https://minehx.com">MineHX</a></b><br>
  <sub>MineHX is a team, not a company.</sub>
</div>
