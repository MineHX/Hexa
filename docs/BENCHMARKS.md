<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <b>Benchmarks</b> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <a href="MINESTOM.md">Minestom</a> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Benchmarks

Every optimization is its own patch, and every build was measured before the next.<br><sub>A build is called <code>pN</code> after its patch count. MSPT is milliseconds per tick: under 50 ms holds 20 TPS. <b>Every run in Latest results held 20 TPS with no kicks.</b></sub>

</div>

## Latest results (build p114)

Host: a [GravelHost](https://gravelhost.com) **Premium** plan in Dallas with 10 GB of RAM, on an **AMD Ryzen 9 5950X** (16 cores / 32 threads) shared with other customers. Hexa ran as a plain `server.jar` with the panel's stock startup flags.

| Test | Average MSPT | Notes |
|---|---:|---|
| 60 players: 21 AFK, 33 walking, 6 fighting | **0.33** | p99 0.71 to 0.88; was 1.18 at the start of this round (p93) |
| 2,000 players in one spot (p108) | **19.4** | p50 17.5, p95 32.3; 0 wrong positions of 3,992,324 player pairs |
| 3,000 players spread over 1,000×1,000 (p114) | **29.6** | p95 about 46 to 56; 0 wrong positions of 2,545,048 tracked pairs |
| 2,000 players spread over 1,000×1,000 (p114) | **17.4** | p95 about 31; 0 wrong positions of 1,166,876 tracked pairs |
| 1,000 players spread over 1,000×1,000 (p114) | **6.9** | p95 about 10; 0 wrong positions |
| 1,000 players in one spot (p83) | **9.4** | opt-in parallel player ticks on 16 threads; 12.9 on one |

## Head-to-head: TequilaSpigot

Both servers on the same laptop, one after the other, **with the configs they ship with**. That's what you get if you download the jar and run it. Tequila is a $300 jar built for cannons, so we expected it to be hard to beat on TNT. It won that test at first. We then worked on our explosions, ran it again, and now Hexa is ahead.

| Test | TequilaSpigot | Hexa | Result |
|---|---:|---:|---|
| One player standing AFK, median tick | 3.6 ms | **1.3 ms** | **Hexa**, 64% lower |
| One player standing AFK, 95th percentile | 4.6 ms | **1.8 ms** | **Hexa**, 61% lower |
| Redstone, 1,600 pistons: CPU per tick | 48.2 ms | **14.8 ms** | **Hexa**, 69% lower |
| Redstone, 1,600 pistons: longest gap between ticks | 313 ms | **56 ms** | **Hexa** |
| Redstone again, with Tequila switched to Alternate Current: CPU per tick | 17.9 ms | **14.8 ms** | **Hexa**, 17% lower |
| 1,200 TNT: CPU per tick | 5.0 ms | **3.0 ms** | **Hexa**, 40% lower |
| 1,200 TNT: CPU per 1,000 blocks broken | 81 ms | **51 ms** | **Hexa**, 37% lower |
| 1,200 TNT, first run after a restart: CPU per tick | **4.6 ms** | 5.4 ms | **Tequila**, 15% lower |
| 1,200 TNT: how many exploded | **1,200** | 1,181 | **Tequila** |
| Empty server, median tick | 0.3 ms | 0.2 to 0.3 ms | Tie |

**Where Tequila wins:** the first TNT run after a restart, before Java has warmed up. It also set off all 1,200 TNT every time, while Hexa left 19 to 25.

### TNT: before and after

Same laptop, same test, the same evening. "Before" is the Hexa build that lost to Tequila; "now" has three new patches.

| 1,200 TNT on Hexa | Before | Now | Change |
|---|---:|---:|---|
| CPU per tick, warm run | 5.6 ms | **3.0 ms** | 47% lower |
| CPU per 1,000 blocks broken, warm run | 105 ms | **51 ms** | 52% lower |
| CPU per tick, first run after a restart | 9.3 ms | **5.4 ms** | 42% lower |
| Against Tequila, warm run, CPU per tick | 12% more | **40% less** | |

We also compared the first two patches on and off in the same build on our Dallas test server, five runs each, alternating: **2.75 ms down to 1.85 ms of CPU per tick, 33% lower**. All five runs with them on beat all five with them off. That's the more careful number.

**What changed:**
- **Faster blasts** (`performance.explosions.fast-rays`): each blast reads the blocks around it once into a flat list, stops following a ray once only open sky is left ahead, and skips the rays when the blast can't get out of the water it's in.
- **Cheaper movement** (`performance.entities.skip-plain-contacts`): TNT, sand and dropped items skip the block contact check when every block around them does nothing on contact.
- **Correct damage from stacked TNT:** Paper's `optimize-explosions`, which Hexa turns on, remembers for the rest of the tick how exposed each entity is. If the first TNT in a stack broke a wall, the next ones still acted as if it was there. Hexa now forgets those answers when a block changes. This is a bug fix, not a speedup.

**Same explosions, just cheaper.** We ran the old and new code side by side with the same random numbers: 1,800 blasts and 27,647 blocks, in open ground, water, slabs, obsidian and around mobs, with no differences. With the stacked TNT fix, all 12,680 checks of how exposed an entity was matched vanilla.

**Where the missing TNT went:** other blasts threw them out of the small area VoxelBench keeps loaded, and they froze there before their fuses ran out. Tequila keeps chunks loaded around cannon TNT by default. Hexa has the same kind of option, `cannons.load-chunks`, but it's off by default because it changes vanilla behavior. We checked on our Dallas test server, three runs each: with it on, all 1,200 exploded every time; with it off, 20 to 28 were left. It cost about 0.2 ms of CPU per tick.

**Why redstone is so far apart:** mostly one setting. Hexa ships with Paper's Alternate Current redstone turned on and Tequila ships with `VANILLA`. Switching it on in Tequila closed about 90% of the gap: 48.2 ms down to 17.9, against Hexa's 14.8. If you run Tequila, or any Paper fork, set `redstone-implementation: ALTERNATE_CURRENT` in `config/paper-world-defaults.yml`.

<details>
<summary>Every run, and how we tested</summary>

<br>

| VoxelBench run | Tequila 1 | Tequila 2 | Hexa 1 | Hexa 2 |
|---|---:|---:|---:|---:|
| **Redstone:** main-thread CPU per tick | 48.6 ms | 48.2 ms | 15.5 ms | 14.8 ms |
| CPU per 8-tick cycle, median | 390.6 ms | 390.6 ms | 125.0 ms | 109.4 ms |
| Gaps between ticks over 100 ms | 51 | 51 | 0 | 0 |
| Average / lowest TPS | 19.2 / 5.3 | 17.0 / 4.9 | 19.0 / 15.8 | 19.8 / 19.5 |
| Piston moves | 78,400 | 78,400 | 78,400 | 78,400 |

| 1,200 TNT run | Tequila 1 | Tequila 2 | Hexa before 1 | Hexa before 2 | Hexa now 1 | Hexa now 2 |
|---|---:|---:|---:|---:|---:|---:|
| Main-thread CPU, whole test | 1,563 ms | 1,703 ms | 3,172 ms | 1,906 ms | 1,844 ms | 1,016 ms |
| CPU per tick | 4.6 ms | 5.0 ms | 9.3 ms | 5.6 ms | 5.4 ms | 3.0 ms |
| CPU per 1,000 blocks broken | 74.6 ms | 81.4 ms | 172.9 ms | 105.1 ms | 97.4 ms | 50.9 ms |
| Average / lowest TPS | 18.8 / 14.7 | 19.8 / 18.7 | 19.0 / 15.9 | 19.8 / 19.5 | 19.7 / 10.7 | 19.8 / 19.5 |
| TNT exploded | 1,200 | 1,200 | 1,180 | 1,180 | 1,175 | 1,181 |
| Blocks destroyed | 20,935 | 20,935 | 18,347 | 18,135 | 18,925 | 19,944 |

- **Redstone with Alternate Current on Tequila:** two runs, 17.7 and 17.9 ms of CPU per tick, 140.6 ms per 8-tick cycle in both, longest gap 67 and 68 ms, no gaps over 100 ms. Everything else stayed at its default.
- **Date and machine:** December 14, 2026. Ryzen AI 7 350 laptop, 32 GB of RAM, Windows 11, Java 25.
- **Builds:** both Minecraft 1.21.11. Tequila `0a95d6a` (its September 9, 2026 release, the latest version we have), Hexa `f4ecfa6` for everything except the new TNT runs, which are the next build with patches 0141 to 0143. View and simulation distance 10 on both.
- **Redstone and TNT:** VoxelBench 3.0.0, `/bench test redstone` and `/bench test explosion 1200`, twice per server. The first run is a warm-up, so the top table uses the second. VoxelBench's own TNT limit was raised from 200 to 1,200 on both.
- **AFK:** one real player, `spark tps` about a minute after joining, 10-second window.
- **Why CPU time and not MSPT:** VoxelBench throws out samples it thinks are noisy. It dropped 40% of them in Tequila's first redstone run and 81% in its second, which moved its average MSPT from 47.5 to 62.2 ms while the CPU time barely changed.
- **Grain of salt:** this is a laptop with other programs open, two runs per test, and each server generated its own world. Tequila's own two TNT runs were 9% apart, and its faster one was the first. Against that one, Hexa's warm run is 35% lower instead of 40%. The new Hexa TNT runs were done about an hour after Tequila's.
- **Not tested against Tequila:** cannons, sand, or more than one player. Tequila has many cannon features this doesn't measure. Our cannon test below is Hexa only.

</details>

## Faction raid: 10 cannons, 604,800 TNT

We wanted to know what it takes to make Hexa choke, so we built a faction base and shot it to pieces. Ten cannons stand 120 blocks from twelve walls. Each has 30 barrels from build height down and fires every 1.5 seconds. One volley from all ten is 9,000 TNT at the walls, plus 16,200 TNT of charge to launch it.

**That's about 16,000 TNT per second**, and about 5,700 of those are shots flying at the walls. The cannons are timed for 16,800 per second at a full 20 TPS.

**Hexa holds 19 TPS, and all 604,800 TNT explode.** The first time we ran this, one tick froze for 1.6 seconds. We fixed that, and the slowest tick is now 0.37 seconds. This is Hexa only: we haven't run it on TequilaSpigot or any other jar.

| 10 cannons, 24 volleys, Ryzen 9 5950X | Before | Now | Change |
|---|---:|---:|---|
| Slowest tick | 1,582 ms | **369 ms** | **77% shorter** |
| CPU per tick | 45.5 ms | **35.2 ms** | **23% lower** |
| TPS | 17.2 | **19.3** | |
| TNT per second | about 14,000 | **about 16,000** | |
| TNT exploded | 604,800 of 604,800 | 604,800 of 604,800 | same |
| Shots that reached the base | 99% | 99% | same |
| Dispensers lost | 0 | 0 | same |

**What caused the freeze:** a blast follows 1,352 rays to see which blocks break. The TNT of a cannon shot all explodes in exactly the same spot, and we followed every ray again for each one.

**What we changed** (`performance.explosions.reuse-rays`, on by default): from the second blast on a spot, Hexa knows how much power each ray needs to break something and skips the ones that are too weak. When a block changes, only the rays that went through it are checked again. Checking what shields an entity from a blast is cheaper too.

**Same explosions, just cheaper.** We compared 140,000 blasts with the plain vanilla calculation, using the same random numbers: in this raid, and in random terrain with slabs, fences, lava, mobs and plugins that protect blocks. Every blast broke the same blocks in the same order.

**What's left:** 0.37 seconds is still a hitch players can notice. Most of it now comes from launching the cannons, when 16,200 TNT of charge explodes at once.

**What ten cannons did to the base** (share of each wall destroyed in front of the cannons):

| Wall | Destroyed |
|---|---:|
| 1. Cobblestone | 96% |
| 2. Cobblestone behind water | 41% |
| 3. Sand | 99% |
| 4. Regen wall (lava and water) | 44% |
| 5. Cobblestone | 15% |
| 6. Gravel | 45% |
| 7 to 12 | 0% |

> [!TIP]
> **Running factions? Raise `max-tnt-per-tick` in `spigot.yml`.** Spigot only ticks 100 TNT per world each tick by default. Big cannons fire far more, so the rest freezes in the air and the cannon blows itself up. Restart afterwards: `/spigot reload` doesn't change worlds that are already loaded.

<details>
<summary><b>Setup and caveats</b></summary>

- **Date and machine:** December 15, 2026. GravelHost Premium plan in Dallas, Ryzen 9 5950X, 10 GB of RAM. Before: Hexa `73d8a54`, with patches 0141 to 0143. Now: the same plus patch 0144.
- **Which runs:** the table shows the second run of each, after a warm-up. Now, the first run was 38.5 ms with a slowest tick of 466 ms, and a third was 35.4 ms and 370 ms. One player was watching the "before" runs and nobody the new ones, but that isn't the difference: the old build without players still had a slowest tick of 1,659 ms.
- **One cannon on its own** (old build, first run): 20 TPS, 8.6 ms of CPU per tick, slowest tick 199 ms.
- **Run it yourself:** build the plugin in `bench/host/cannonbench` and run `/cannonbench raid 10 24 3`. The first run is a warm-up. We removed some debug logging from the plugin between the old and the new runs.
- **TNT per second** is worked out, not measured directly: all TNT fired, divided by the time the 24 volleys took at the TPS we measured. It counts the charge too.
- **It's not a pure redstone cannon.** The plugin powers the dispensers (redstone dust carries part of the charge signal), sets the fuses, adds the sand stacks and removes sand that explosions throw away. It also turns off the random nudge new TNT gets and lifts the 100 TNT limit, as factions servers usually do. The dispensers, TNT, water, lava, falling sand and explosions are the server's own.
- **TNT merging does a lot here.** Each barrel stacks its shot in one spot, so Hexa merges it into very few entities. A cannon that spreads its TNT out would cost more per TNT.
- **Player-built cannons don't work properly yet.** We also pasted in three cannons made by sonodio. They fired, but damaged themselves, and only one got any TNT out of the barrel. We don't know yet if that's Hexa's TNT behavior or how we set them up.

</details>

## How we got here

```mermaid
xychart-beta
    title "1,000 players in one spot: 27.5 ms down to 13.0 ms in six builds (laptop)"
    x-axis [p70, p72, p73, p74, p75, p76]
    y-axis "MSPT (lower is better)" 0 --> 30
    bar [27.52, 26.49, 20.29, 15.79, 14.11, 13.00]
```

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

## How we test

> [!NOTE]
> Bots are not real players, and most runs have no plugins listening to events. Real servers will see higher numbers.

> [!IMPORTANT]
> **The bots ran on the same server as Hexa for every result here except the TequilaSpigot head-to-head**, which used one real player. Our bench plugin starts them on the machine itself and pins them to the last third of its cores. They share the CPU's cache and memory with the server and can slow it a little, but they also skip a real network, so treat these numbers as a close guide, not an exact match for your setup.
>
> **We're building a standalone bot client** that runs on its own machine, isn't started by a plugin, and connects over a real network, so future results measure the server alone.


- These apply to our bot tests. The TequilaSpigot head-to-head lists its own setup.
- Players are lightweight bots on the same machine, at simulation distance 6. Runs last 60 to 120 seconds, with a Java Flight Recorder profile of every run.
- After each run the bots check that everyone sees everyone else in the right place ("wrong positions").
- Mob AI is frozen (`ai-mode: frozen`) and the lag shield is off, so the tests measure players, not mobs. The exact `hexa.yml` ships in the bench kit. Parallel player ticks are opt-in and marked where used.
- Results on shared hosts vary by about 20% between runs.

## Benchmark your own server

### Quick check: your live server, real players

No setup needed. These all ship with Hexa:

| Command | What it shows |
|:---|:---|
| `/mspt` | Average milliseconds per tick over the last 5 s, 10 s and 1 min |
| `/tps` | Ticks per second. 20 is perfect |
| `/hexa bar` | A live MSPT bar on your screen while you play |
| `/spark tps` | TPS, MSPT and CPU use in one view |
| `/spark profiler start --timeout 300` | A 5-minute profile with a shareable link, showing exactly what's using your tick |

**How to read it:** under **50 ms** per tick means a steady 20 TPS. Under **25 ms** leaves half of every tick free for spikes and plugins, which is the line our [Hardware](HARDWARE.md) estimates use. If you open an issue about lag, include a spark profile link.

### Full load test: our exact tests, on your machine

This is the harness behind every number on this page. It joins hundreds or thousands of bots, measures for 2 minutes, then checks that every bot saw every other bot in the right place.

> [!WARNING]
> **Only run this on a separate test server, never your live one.** The bots need `online-mode=false`, so block the server's port from the internet while it runs.

**You'll need:** Linux (any VPS, or WSL2 on Windows), JDK 21 or newer, at least 8 CPU threads and 14 GB of free RAM. The server and the bots share the machine, and the bots are pinned to the last third of the cores.

**1. Download the bench kit.** Every [release](https://github.com/MineHX/Hexa/releases/latest) has a **Hexa-Bench** zip next to the server jar: the bench plugins, the bot client, the protocol files they need, and our test settings (`server.properties`, plus a `hexa.yml` that freezes mob AI and turns off the lag shield so the test measures players alone).

**2. Set up a test server.** Put the Hexa jar from the same release in an empty folder, accept the EULA, and unzip the kit into it. The kit's `server.properties` has the settings behind our numbers:

```properties
online-mode=false
allow-flight=true
spawn-protection=0
max-players=5000
view-distance=8
simulation-distance=6
level-seed=8675309
```

<details>
<summary>Or build the kit yourself</summary>

<br>

After building Hexa (see the README), with a JDK on your path:

```sh
bash bench/make-kit.sh hexa-server/build/libs/hexa-bundler-*-mojmap.jar Hexa-Bench.zip
```

It runs Minecraft's data generator on Hexa's bundler jar for the protocol files, then compiles the plugins and bots from `bench/`.

</details>

**3. Run it.** Start the server with a 10 GB heap (`java -Xmx10G -jar hexa.jar`), then type these into the console one at a time, waiting for `DONE <name>` before the next:

```text
hostbench run warm   1000 60  spread
hostbench run m60    60   120 mixed
hostbench run s1000  1000 120 spread
hostbench run s2000  2000 120 spread
hostbench run s3000  3000 120 spread
```

The first run is a warm-up that generates the terrain, so don't count it. The modes are `spread` (players walk out to their own spot), `mixed` (35% AFK, 55% walking, 10% fighting), `crowd` (everyone near spawn, fighting) and `factions` (60% AFK, 30% walking, 10% fighting).

**4. Read the results** in `bench/host.log`:

```text
RESULT s1000 players=1000 avg_mspt=6.88       <- your number
RESULT s1000-jfr players=1000 avg_mspt=7.01   <- second half, with the profiler on (slightly higher)
[verify] pairs=301624 wrong=0 ...              <- 0 wrong positions = every player saw everyone correctly
```

Each run also saves a Java Flight Recorder profile, `bench/<name>.jfr`. Compare your `RESULT` lines with [our results](#latest-results-build-p114) and the [measured machines on the Hardware page](HARDWARE.md). We'd love to see your numbers: post them in [Issues](https://github.com/MineHX/Hexa/issues) along with your CPU and host.

<br>

<div align="center"><sub>Will it run on your machine? <b><a href="HARDWARE.md">See Hardware →</a></b></sub></div>
