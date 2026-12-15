<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <b>vs. Paid Jars</b> &nbsp;·&nbsp; <a href="MINESTOM.md">Minestom</a> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Hexa vs. the Paid Jars

Every paid server jar we could find, side by side, and when paying is actually worth it.<br><sub>Their claims are quoted as they published them. We'd love to see them publish real numbers.</sub>

</div>

Every paid jar we could find for Minecraft 1.21.x to 26.x, Folia forks included, plus TequilaSpigot by Kore Development ([mckore.com](https://mckore.com)). Everything comes from each product's own website, marketplace listing or shipped config, as of December 2026. Prices change often, and many were on sale.

> [!NOTE]
> Every Paper-based jar also has `/tps` and the bundled spark profiler. ❔ means a jar doesn't say either way, which isn't the same as not having it.

## At a glance

| | Price | Minecraft | Based on | Trial / refunds |
|:---|:---|:---|:---|:---|
| **Hexa** | **Free** | 1.21.11 | Purpur | Nothing to pay |
| UniverseSpigot | $70 per major version, Plus $60/mo | 1.20.1 to 26.2 (selected) | Paper, with some Pufferfish features | No trial, no refunds |
| Pufferfish+ | Only with Pufferfish Host plans | ❔ | Pufferfish | 24-hour refunds (hosting) |
| FlameMC | $35.99 (sale, from $59.99) | 26.3 | Canvas (Folia) | ❔ |
| EfficiencySpigot | $48.50 (sale, from $97) | 1.21.11, 26.3 | Paper | ❔ |
| NusaSpigot | $21.99 (sale, from $39.99) | 1.21.11, 26.1.2, 26.2 | Paper | ❔ |
| Cosmos | $47.97 | 1.21 to 26.x | Leaf | ❔ |
| TequilaSpigot | $300 | 1.20, 1.21.11, 26.2, 26.3 | Paper, with some Pufferfish features | 24-hour trial |

## Feature by feature

<p align="center"><img src="../assets/paid-jars-chart.svg" alt="Feature chart: Hexa compared with UniverseSpigot, Pufferfish+, FlameMC, EfficiencySpigot, NusaSpigot, Cosmos and TequilaSpigot across performance, gameplay and trust features" width="100%"></p>

<details>
<summary>Text version of the chart</summary>

| Feature | **Hexa** | Universe | Puffer+ | FlameMC | Efficiency | Nusa | Cosmos | Tequila |
|:---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| Async pathfinding | ✅ | ❔ | ✅ | 🟡 | ❔ | ❔ | 🟡 | ❔ |
| Async entity tracker | ✅ | ❔ | ✅ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Multithreading | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | 🟡 |
| Entity culling | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ |
| Anti-xray | 🟡 | ✅ | 🟡 | 🟡 | 🟡 | 🟡 | 🟡 | ❔ |
| Packet batching | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ |
| Spread heavy work | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | ≈ |
| Combat | ✅ | ✅ | ❔ | ❔ | ❔ | ❔ | ✅ | ✅ |
| TNT / explosions | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Redstone | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Falling blocks | 🟡 | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Hoppers & block entities | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | ≈ |
| Toggle every change | ✅ | ❔ | ❔ | ✅ | ❔ | ✅ | ❔ | ✅ |
| Self-updating | ✅ | ❔ | 🟡 | ❔ | ❔ | ❔ | ❔ | ❔ |
| Open source | ✅ | ❌ | ❌ | ❔ | ❔ | ❔ | ❔ | ❔ |
| Published benchmarks | ✅ | ➖ | ➖ | 🟡 | ➖ | 🟡 | ➖ | 🟡 |

<sub>✅ they state it &nbsp;·&nbsp; 🟡 inherited, opt-in or a claim without a test setup &nbsp;·&nbsp; ≈ assumed from Kore's other jars &nbsp;·&nbsp; ➖ not there &nbsp;·&nbsp; ❔ they don't say</sub>

</details>

## The details

Click a jar to see exactly what each cell above stands for, in their words.

<details>
<summary><b>Hexa</b> (us)</summary>

- **License:** GPLv3, forever, unlimited servers
- **Async pathfinding:** Yes
- **Async entity tracker:** Parallel tracker scans
- **Multithreading:** Parallel worlds, players, sensors (opt-in)
- **Entity culling:** Raytraced (opt-in)
- **Anti-xray:** Paper's built-in
- **Packet batching:** Smart batching
- **Spread heavy work:** Joins, saves, spawns, lightning
- **TPS / MSPT tools:** `/tps`, spark, Purpur's `/tpsbar`, plus `/hexa bar` and `/hexa stats`
- **Toggle every change:** Every change, in `hexa.yml`
- **Plugin compatibility:** Full Paper / Purpur API
- **Combat:** Hit and damage packets skip batching and go out at once; cheaper swing checks
- **TNT / explosions:** Blasts use [40% less CPU than TequilaSpigot](#hexa-vs-tequilaspigot) in a 1,200 TNT test, 47% less than Hexa before we worked on it, and break exactly the same blocks as before. Identical TNT merges (from an upstream patch we've tweaked), and a chunk with 512+ block changes in one tick gets one resend instead of hundreds of block packets. This is about speed: there are no cannon modes or obsidian durability. In our own [10-cannon raid test](BENCHMARKS.md#faction-raid-10-cannons-604800-tnt) it holds 19 TPS at about 16,000 TNT per second (604,800 in total), with a slowest tick of 0.37 seconds
- **Redstone:** Optimized out of the box: 69% less CPU than TequilaSpigot in a 1,600-piston test on default configs, and [17% less with the same redstone engine on both](#hexa-vs-tequilaspigot). Most of that is Paper's Alternate Current, which we turn on by default and every Paper fork has. Block updates that would do nothing are also skipped. We also made wire lookups cheaper, which showed no measurable gain on its own
- **Falling blocks:** Skips block checks in empty air (no measurable gain in our test yet). Optional `cannons.load-chunks` keeps chunks loaded around TNT and falling blocks, off by default
- **Hoppers & block entities:** Furnaces, smokers, blast furnaces, brewing stands and campfires skip their ticks while not in use; compact ticker lists
- **Fixes and extras:** Lag Shield (lowers view and simulation distance during a lag spike, then restores it); SOTW grace period with a bossbar; hub mode; virtual block and entity API; mob AI modes; global spawner values; footstep, leaf decay and advancement toggles; startup config optimizer
- **Higher-tier extras:** None. There's only one tier and it's free
- **Self-updating:** `/update` from GitHub
- **Published benchmarks:** **3,000 spread: 29.6 ms; 2,000 spread: 17.4 ms; 2,000 in one spot: 19.4 ms; 1,000 spread: 6.9 ms; 1,000 in one spot: 9.4 ms; 60 players: 0.33 ms (all 20 TPS)**

</details>

<details>
<summary><b>UniverseSpigot</b></summary>

- **License:** Up to 6 server IPs per major version; no trials; buy through a Discord ticket
- **Anti-xray:** Raytraced
- **TPS / MSPT tools:** `/tps`, spark; free spark-based estimate of your gains via a ticket before buying; performance diagnosis (Plus)
- **Plugin compatibility:** Paper API; known incompatible: MiniaturePets, ClassGraph, Java agents
- **Combat:** Fast crystals
- **Fixes and extras:** Backported exploit fixes; AntiESP (section culling)
- **Higher-tier extras:** Plus ($60/month): custom features and patches, private API integrations, dedicated support, in-depth performance diagnosis, "additional performance solutions"
- **Published benchmarks:** None published. We've seen its performance first-hand: it handles about 2,000 players pretty easily

</details>

<details>
<summary><b>Pufferfish+</b></summary>

- **License:** Hosting customers only
- **Async pathfinding:** Yes
- **Async entity tracker:** Yes
- **Anti-xray:** Paper's built-in
- **TPS / MSPT tools:** `/tps`, spark
- **Plugin compatibility:** Pufferfish API
- **Fixes and extras:** Async pathfinding and entity tracker "and more"
- **Higher-tier extras:** Comes with Pufferfish Host plans
- **Self-updating:** Via host panel
- **Published benchmarks:** None ("30% more performance" claim)

</details>

<details>
<summary><b>FlameMC</b></summary>

- **License:** 12-month or permanent
- **Async pathfinding:** Opt-in (`async-pathing`, needs `frozen-phase`)
- **Multithreading:** Folia regions + lane threads for heavy chunks (on)
- **Anti-xray:** Paper's built-in
- **Spread heavy work:** Per-tick chunk budget skips over-budget chunks (on)
- **TPS / MSPT tools:** `/tps`, spark; thread census report, `/canvas chunkthreads status`
- **Toggle every change:** Per-module config with kill switches
- **Plugin compatibility:** 114 reviewed plugins (Folia rules)
- **Hoppers & block entities:** Furnaces, brewing stands and spawners in heavy chunks tick on lane threads (hoppers stay on the region thread)
- **Fixes and extras:** Compatibility layer for 114 reviewed plugins; thread census report; per-module kill switches
- **Higher-tier extras:** Permanent license instead of 12 months
- **Published benchmarks:** Claims 1,000 players at 20 TPS with the load split evenly over 16 cores at about 26% use each, "4x more ticks per second", a region tick down from 200 ms to 13 ms

</details>

<details>
<summary><b>EfficiencySpigot</b></summary>

- **License:** Paid license
- **Anti-xray:** Paper's built-in
- **TPS / MSPT tools:** `/tps`, spark
- **Plugin compatibility:** Paper API
- **Published benchmarks:** None ("1000+ players in one place" claim)

</details>

<details>
<summary><b>NusaSpigot</b></summary>

- **License:** Paid license
- **Anti-xray:** Paper's built-in
- **TPS / MSPT tools:** `/tps`, spark; live monitoring
- **Toggle every change:** Per-module controls
- **Plugin compatibility:** Paper API
- **Fixes and extras:** Lag shield and hub mode (Hexa's versions were inspired by these); virtual block and entity API; guided setup
- **Published benchmarks:** Claims 1,000 spread: 14.6 ms (19.6–20 TPS); 1,000 in a hub: 40 ms (19.6 TPS); 2,000 spread: 29.7 ms; 2,000 in a hub: 34.8 ms, showing only the nearest 16 players

</details>

<details>
<summary><b>Cosmos</b></summary>

- **License:** Paid license
- **Async pathfinding:** Inherited from Leaf
- **Anti-xray:** Paper's built-in
- **TPS / MSPT tools:** `/tps`, spark; dashboard, lag finder
- **Plugin compatibility:** Leaf / Paper API
- **Combat:** 1.8 combat
- **Fixes and extras:** Lag watcher and lag analyzer; faster chunks; vanilla gameplay
- **Published benchmarks:** None

</details>

<details>
<summary><b>TequilaSpigot</b></summary>

- **License:** Paid license; 24-hour trial
- **Async entity tracker:** Async entity tracking, "near complete" by their changelog
- **Multithreading:** Async mob spawning, from Pufferfish
- **Entity culling:** ≈ Built-in invisible regions
- **Packet batching:** ≈ Network manager tuned for bursts of cannon packets
- **Spread heavy work:** ≈ Async player file saving
- **TPS / MSPT tools:** `/tps`, spark
- **Toggle every change:** Yes, in `tequila.yml`. Combat and some other options can be set per world
- **Plugin compatibility:** Paper API, plus an API for changing cannon settings in an area
- **Combat:** Per-world knockback tuning (ground, air, sprint, backstab), 1.8 knockback, armor, sharpness and regen options, sword blocking, bow boosting
- **TNT / explosions:** TNT merging, fewer and faster explosion rays, optional fixed blast size, movement shortcuts for cannon TNT and sand, cannons that keep chunks loaded, a per-block obsidian destroyer, and cannon behavior you can pick from 1.8 up to 1.21.10
- **Redstone:** Yes, it comes with their cannon work; ≈ cached redstone power checks (about 60% fewer dispenser lookups)
- **Falling blocks:** Optimized sand movement, optional instant fall, and a limit that removes falling-sand lag machines
- **Hoppers & block entities:** ≈ Optimized entities and spawners; global spawner settings
- **Fixes and extras:** Basic exploit fixes; Log4j patch; WorldEdit/FAWE command crash fixes; freecam fix; ≈ invisible regions, optimized protection blocks, cane script alerts, `caneRandomTickSpeed` gamerule, Forge mod check command, vanilla behavior options
- **Other additions:** Only tick held items (from UniverseSpigot, with permission), custom stack sizes and mob health, ender pearl limits, recent trident and bundle dupe fixes
- **Published benchmarks:** −25% average tick time for cannons vs. its own previous version, across eight cannons (redstone, pistons, dispensers, TNT, sand and chunk loading together). No hardware given. [We also tested it against Hexa](BENCHMARKS.md#head-to-head-tequilaspigot). Sister jar WineSpigot (1.12.1) vs. its previous build: cannons −71.7% tick time (15,138 to 4,278 ms across 8 cannons), players −30%, entities −10%

</details>

Our numbers come with their test setup (a GravelHost Premium plan in Dallas, Ryzen 9 5950X, 10 GB of RAM, bot players) and the full history is in [Benchmarks](BENCHMARKS.md). The paid jars' numbers are their own claims, quoted as published; they don't say what hardware they used. The one exception is [TequilaSpigot](#hexa-vs-tequilaspigot), which we ran ourselves.

## Hexa vs. TequilaSpigot

TequilaSpigot is the only paid jar here that we've run ourselves (its September 9, 2026 release, the latest version we have). **The short version: on default settings, Hexa used far less CPU with a player online and in the redstone test, though one setting brings Tequila's redstone close. Tequila won TNT at first; after three new patches Hexa uses 40% less CPU there too. Tequila is still the better jar for cannons.**

### What we measured

Same laptop, Minecraft 1.21.11 and the default configs on both, because that's what you get when you download a jar and run it. The one row with a changed setting says so. Lower is better.

| Test | Hexa | TequilaSpigot | Winner |
|---|---:|---:|---|
| One player AFK, median tick | **1.3 ms** | 3.6 ms | **Hexa**, 64% lower |
| One player AFK, 95th percentile | **1.8 ms** | 4.6 ms | **Hexa**, 61% lower |
| Redstone, 1,600 pistons: CPU per tick | **14.8 ms** | 48.2 ms | **Hexa**, 69% lower |
| Redstone: longest gap between ticks | **56 ms** | 313 ms | **Hexa** |
| Redstone, Tequila switched to Alternate Current: CPU per tick | **14.8 ms** | 17.9 ms | **Hexa**, 17% lower |
| 1,200 TNT: CPU per tick | **3.0 ms** (was 5.6) | 5.0 ms | **Hexa**, 40% lower |
| 1,200 TNT: CPU per 1,000 blocks broken | **51 ms** (was 105) | 81 ms | **Hexa**, 37% lower |
| 1,200 TNT, first run after a restart: CPU per tick | 5.4 ms (was 9.3) | **4.6 ms** | **Tequila**, 15% lower |
| 1,200 TNT: how many exploded | 1,181 | **1,200** | **Tequila** |
| Empty server, median tick | 0.2 to 0.3 ms | 0.3 ms | Tie |

### EZ. Sit. (it's 2026 and we just got off the cannon)

<p align="center"><img src="../assets/anime-searching.gif" alt="An anime girl making binoculars with her hands, searching for TequilaSpigot's TNT lead" width="150"></p>

<p align="center"><i>us looking for Tequila's TNT lead</i></p>

> **WE FUCKING BEAT THEM LMFAOOOO**
>
> $300 cannon jar btw. THREE HUNDRED DOLLARS. Lost a TNT test to a FREE jar. Imagine.
>
> 40% less CPU. ez. sit. ur walls are dirt and ur jar is mid. `/f disband`
>
> "b-but the first run after a restart" ok and?? the raid doesn't end on the first shot kid
>
> "you left 19 TNT unexploded" those were warning shots
>
> gg no re. f top 1. don't @ us, we're already in ur base

*We're kidding. It was three patches and one good evening, and Tequila is a seriously good jar that still knows more about cannons than we do. Now back to being fair:*

### What these results don't prove

- **We lost TNT the first time, so we fixed it and tested again.** Tequila didn't get a second round, and the new runs were about an hour later. [Before and after](BENCHMARKS.md#tnt-before-and-after) has both sets of numbers.
- **Not all of our TNT goes off.** Hexa left 19 to 25 of the 1,200 TNT unexploded. Blasts threw them out of the loaded area, where they froze. Tequila keeps chunks loaded around cannon TNT by default, and Hexa doesn't. Turn on `cannons.load-chunks` in `hexa.yml` and all 1,200 explode, which we confirmed in three runs on our test server. Factions servers should turn it on.
- **Hexa is still slower on the first run.** Right after a restart its TNT test used 18% more CPU than Tequila's (1,844 vs. 1,563 ms). It used to be twice as much. The other TNT rows use each server's second run.
- **Most of the redstone win is one setting.** Hexa turns on Paper's Alternate Current by default and Tequila ships with `VANILLA`. Switching it on in Tequila closed about 90% of the gap. Hexa was still 17% lower, but if you own Tequila, change that one line and redstone stops being a reason to switch.
- **At one player, you wouldn't feel the difference.** 1.3 ms and 3.6 ms are both far below the 50 ms limit. We haven't compared them with a full server.
- **We haven't compared cannons.** The head-to-head sets off plain TNT. Sand, cannon timing, and shots that cross chunks are what Tequila is built for. We've since run a [10-cannon raid](BENCHMARKS.md#faction-raid-10-cannons-604800-tnt), but only on Hexa, and the three player-built cannons we tried there damaged themselves.
- **It's a small test, and we made one of the jars.** Two benchmark runs per server on a laptop, each with its own generated world. Run it yourself if you can: the steps and every run are in [Benchmarks](BENCHMARKS.md#head-to-head-tequilaspigot).

### What you get

| | Hexa | TequilaSpigot |
|:---|:---|:---|
| **Price** | Free | $300, with a 24-hour trial |
| **Source code** | Open, GPLv3 | Not stated |
| **Minecraft** | 1.21.11 only | 1.20, 1.21.11, 26.2, 26.3 |
| **Based on** | Purpur | Paper, with some Pufferfish features |
| **Cannon behavior** | Vanilla 1.21.11 | Pick from 1.8 up to 1.21.10 |
| **TNT** | Merges identical TNT, faster rays with the same result as vanilla, cheaper movement for TNT and sand | Merges TNT, fewer and faster rays, optional fixed blast size, movement shortcuts for TNT and sand |
| **Cannons without players nearby** | Optional, off by default | On by default |
| **Obsidian durability** | Needs a plugin | Built in, set per block |
| **Combat** | Modern 1.21, with hits sent right away | 1.8 or modern, with knockback tuned per world |
| **Large player counts** | Tested with up to 3,000 bots | No numbers published |
| **Lag tools** | Lag Shield, `/hexa bar`, `/hexa stats`, spark | spark |
| **Updating** | `/update` | Download each new jar |
| **Their own benchmarks** | [Published with the setup and test kit](BENCHMARKS.md) | −25% cannon tick time vs. their previous version, no hardware given |

### Which one should you pick?

- **Pick TequilaSpigot** if cannons are the point of your server: factions or raiding where players expect 1.8-style shots, obsidian durability and tuned knockback. It's also the one to get if you need Minecraft 26.x.
- **Pick Hexa** for almost everything else: survival, hubs, events, redstone-heavy servers or big crowds, or if $300 isn't in the budget.
- **Running factions and not sure?** Use Tequila's 24-hour trial, fire your own cannons on both, and go with what you see. That tells you more than our TNT test can.

## The closest crowd comparison: NusaSpigot

NusaSpigot is the only paid jar that publishes crowd tests like ours, so here they are together. Lower is better; 50 ms is the limit for 20 TPS.

| Test | Hexa (MSPT) | NusaSpigot (MSPT, claimed) |
|---|---|---|
| 1,000 players in one spot / 40×40 hub | **9.4** | 40 (19.6 TPS) |
| 2,000 players in one spot / 40×40 hub | **19.4** | 34.8 (each player sees only the nearest 16) |
| 1,000 players spread over 1,000×1,000 | **6.9** (20 TPS) | 14.6 |
| 2,000 players spread over 1,000×1,000 | **17.4** (20 TPS) | 29.7 |
| Fixes and extras | Lag Shield, SOTW grace period, hub mode, virtual block and entity API, mob AI modes, global spawner values, footstep / leaf decay / advancement toggles, startup config optimizer, `/update` | A lag shield and hub mode like Hexa's (where we got those ideas), a virtual block and entity API, plus guided setup, live TPS/MSPT monitoring and per-module controls |

Grain of salt: different hardware, different bots, and NusaSpigot's 2,000-player hub only sends each player their 16 nearest neighbours, while Hexa's test checked that every player saw all 1,999 others in the right place. Our spread tests ran on December 13, 2026 on the same 5950X host: bots walked to random spots across a 1,000×1,000 area (the terrain was generated by a warm-up run first), and 0 of 1.17 million tracked player pairs were out of place.


## Best game modes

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
| **Gens / Tycoon** | Thousands of block entities and item drops | **UniverseSpigot** › Hexa › TequilaSpigot |
| **BoxPvP** | Hundreds of players in a small box | **UniverseSpigot** › Hexa (hub mode, crowd tracking) › EfficiencySpigot |
| **KitPvP / FFA** | Hits and knockback sent instantly | **UniverseSpigot** › Hexa › Cosmos |
| **Practice / Duels** | Combat feel, with 1.8 or modern 1.21 combat | **Cosmos** (1.8 combat) › TequilaSpigot (configurable knockback) › UniverseSpigot (1.21 combat) › Hexa (1.21 combat) · ⭐ *[Minestom](MINESTOM.md)* (cheapest instances) |
| **Crystal PvP** | Fast end crystals | **UniverseSpigot** (fast crystals) |
| **Hubs / Lobbies** | Huge crowds standing in one place | ⭐ **[Minestom](MINESTOM.md)** (a lobby is simple to build, and with enough network it could hold 10,000 players) › UniverseSpigot › Hexa (hub mode) › NusaSpigot (hub mode) › EfficiencySpigot |
| **Events / Tournaments** | Mass joins and quits, one crowded spot | **UniverseSpigot** › Hexa (spread joins and quits, lag shield) › EfficiencySpigot · ⭐ *[Minestom](MINESTOM.md)* (cheapest instances) |
| **Minigames (BedWars, SkyWars, Build Battle)** | Many small worlds, fast resets | **UniverseSpigot** › Hexa (parallel world ticking) · ⭐ *[Minestom](MINESTOM.md)* (cheapest instances) |
| **Earth / Towny / Nations** | A huge world with players spread far apart | **FlameMC** (Folia regions) › UniverseSpigot › Hexa (cheap spread-out players) |
| **Anarchy** | Endless new chunks, no resets | **FlameMC** › UniverseSpigot › Hexa |
| **Creative / Plots** | Lots of loaded chunks, WorldEdit | **UniverseSpigot** › Hexa › TequilaSpigot (WorldEdit/FAWE crash fixes) |
| **Parkour / Adventure maps** | Few players, low tick time | Any of them · ⭐ *[Minestom](MINESTOM.md)* (cheap instances) |
| **Modded-style RPG / MMO** | Many custom mobs, plugin-heavy | **UniverseSpigot** › Hexa › Pufferfish+ (async pathfinding) |

> [!TIP]
> Building something custom, like a lobby, practice server or minigame? It might not need a Paper fork at all. See **[Minestom](MINESTOM.md)**, and read the warnings first.

## Are paid jars actually worth it?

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

Hexa's answer to the first two reasons: open an [issue](https://github.com/MineHX/Hexa/issues) and we'll help, and every optimization we think is important is already turned on by default.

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


## I-it's not like we wanted to beat UniverseSpigot or anything!

<p align="center"><img src="../assets/momo-deviluke-to-love-ru.gif" alt="An anime girl pouting with an angry mark: it's not like we care or anything!" width="220"></p>

Okay, fine. Full disclosure: when we started optimizing, the bar we kept measuring ourselves against was **UniverseSpigot**, the one everyone calls the best of the best. A factions server running it holds 20 TPS at **0.2 ms per tick with 60 players**, and we wanted *that*.

Hexa is at **0.33 ms per tick with 60 players**. So no, we haven't caught it yet. It's a different server with a different workload, so it's not a fair race anyway, and it's not like we keep a sticky note with "0.2" on the monitor. B-baka! 😤

The 0.2 ms target is still open, and we're still going.

<br>

<div align="center"><sub>Want the story behind Hexa being free? <b><a href="WHY-FREE.md">Why Free? →</a></b></sub></div>
