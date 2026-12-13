<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <b>vs. Paid Jars</b> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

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
| TequilaSpigot | $300 | 1.20, 1.21.11, 26.2, 26.3 | Spigot | 24-hour trial |

## Feature by feature

<p align="center"><img src="../assets/paid-jars-chart.svg" alt="Feature chart: Hexa compared with UniverseSpigot, Pufferfish+, FlameMC, EfficiencySpigot, NusaSpigot, Cosmos and TequilaSpigot across performance, gameplay and trust features" width="100%"></p>

<details>
<summary>Text version of the chart</summary>

| Feature | **Hexa** | Universe | Puffer+ | FlameMC | Efficiency | Nusa | Cosmos | Tequila |
|:---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| Async pathfinding | ✅ | ❔ | ✅ | 🟡 | ❔ | ❔ | 🟡 | ❔ |
| Async entity tracker | ✅ | ❔ | ✅ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Multithreading | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | ❔ |
| Entity culling | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ |
| Anti-xray | 🟡 | ✅ | 🟡 | 🟡 | 🟡 | 🟡 | 🟡 | ❔ |
| Packet batching | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ≈ |
| Spread heavy work | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | ≈ |
| Combat | ✅ | ✅ | ❔ | ❔ | ❔ | ❔ | ✅ | ≈ |
| TNT / explosions | ✅ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Redstone | 🟡 | 🟡 | 🟡 | 🟡 | 🟡 | 🟡 | 🟡 | ≈ |
| Falling blocks | ➖ | ❔ | ❔ | ❔ | ❔ | ❔ | ❔ | ✅ |
| Hoppers & block entities | ✅ | ❔ | ❔ | ✅ | ❔ | ❔ | ❔ | ≈ |
| Toggle every change | ✅ | ❔ | ❔ | ✅ | ❔ | ✅ | ❔ | ✅ |
| Self-updating | ✅ | ❔ | 🟡 | ❔ | ❔ | ❔ | ❔ | ❔ |
| Open source | ✅ | ❌ | ❌ | ❔ | ❔ | ❔ | ❔ | ❔ |
| Published benchmarks | ✅ | ➖ | ➖ | 🟡 | ➖ | 🟡 | ➖ | ≈ |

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
- **TNT / explosions:** TNT merging; a chunk with 512+ block changes in one tick gets one chunk resend instead of hundreds of block packets
- **Redstone:** Paper's Alternate Current option (no Hexa patch yet)
- **Falling blocks:** Nothing extra yet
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
- **Redstone:** Paper's option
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
- **Redstone:** Paper's option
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
- **Redstone:** Paper's option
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
- **Redstone:** Paper's option
- **Published benchmarks:** None ("1000+ players in one place" claim)

</details>

<details>
<summary><b>NusaSpigot</b></summary>

- **License:** Paid license
- **Anti-xray:** Paper's built-in
- **TPS / MSPT tools:** `/tps`, spark; live monitoring
- **Toggle every change:** Per-module controls
- **Plugin compatibility:** Paper API
- **Redstone:** Paper's option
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
- **Redstone:** Paper's option
- **Fixes and extras:** Lag watcher and lag analyzer; faster chunks; vanilla gameplay
- **Published benchmarks:** None

</details>

<details>
<summary><b>TequilaSpigot</b></summary>

- **License:** Paid license; 24-hour trial
- **Async entity tracker:** Async entity tracking
- **Entity culling:** ≈ Built-in invisible regions
- **Packet batching:** ≈ Network manager tuned for bursts of cannon packets
- **Spread heavy work:** ≈ Async player file saving
- **TPS / MSPT tools:** `/tps`
- **Toggle every change:** Yes. The listing doesn't say, but we know the owner, golfing, and everything they make is configurable
- **Plugin compatibility:** Spigot API
- **Combat:** ≈ Configurable knockback and armor damage
- **TNT / explosions:** Optimized TNT (WineSpigot techniques), optimized obsidian destroyer, 1.8 or 1.20 cannons
- **Redstone:** ≈ Cached redstone power checks (about 60% fewer dispenser lookups)
- **Falling blocks:** Optimized sand (WineSpigot techniques)
- **Hoppers & block entities:** ≈ Optimized entities and spawners
- **Fixes and extras:** Basic exploit fixes; Log4j patch; WorldEdit/FAWE command crash fixes; freecam fix; ≈ invisible regions, optimized protection blocks, cane script alerts, `caneRandomTickSpeed` gamerule, Forge mod check command, vanilla behavior options
- **Published benchmarks:** ≈ Sister jar WineSpigot (1.12.1) vs. its previous build: cannons −71.7% tick time (15,138 to 4,278 ms across 8 cannons), players −30%, entities −10%

</details>

Our numbers come with their test setup (a GravelHost Premium plan in Dallas, Ryzen 9 5950X, 10 GB of RAM, bot players) and the full history is in [Benchmarks](BENCHMARKS.md). The paid jars' numbers are their own claims, quoted as published; they don't say what hardware they used.

## The closest head-to-head: NusaSpigot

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
| **Practice / Duels** | Combat feel, with 1.8 or modern 1.21 combat | **Cosmos** (1.8 combat) › TequilaSpigot (configurable knockback) › UniverseSpigot (1.21 combat) › Hexa (1.21 combat) · ⭐ *Minestom* (cheapest instances) |
| **Crystal PvP** | Fast end crystals | **UniverseSpigot** (fast crystals) |
| **Hubs / Lobbies** | Huge crowds standing in one place | ⭐ **Minestom** (a lobby is simple to build, and with enough network it could hold 10,000 players) › UniverseSpigot › Hexa (hub mode) › NusaSpigot (hub mode) › EfficiencySpigot |
| **Events / Tournaments** | Mass joins and quits, one crowded spot | **UniverseSpigot** › Hexa (spread joins and quits, lag shield) › EfficiencySpigot · ⭐ *Minestom* (cheapest instances) |
| **Minigames (BedWars, SkyWars, Build Battle)** | Many small worlds, fast resets | **UniverseSpigot** › Hexa (parallel world ticking) · ⭐ *Minestom* (cheapest instances) |
| **Earth / Towny / Nations** | A huge world with players spread far apart | **FlameMC** (Folia regions) › UniverseSpigot › Hexa (cheap spread-out players) |
| **Anarchy** | Endless new chunks, no resets | **FlameMC** › UniverseSpigot › Hexa |
| **Creative / Plots** | Lots of loaded chunks, WorldEdit | **UniverseSpigot** › Hexa › TequilaSpigot (WorldEdit/FAWE crash fixes) |
| **Parkour / Adventure maps** | Few players, low tick time | Any of them · ⭐ *Minestom* (cheap instances) |
| **Modded-style RPG / MMO** | Many custom mobs, plugin-heavy | **UniverseSpigot** › Hexa › Pufferfish+ (async pathfinding) |

**About Minestom.** [Minestom](https://github.com/Minestom/Minestom) is not a server jar like the others on this page. It's a free, open-source library for writing your own Minecraft server in Java code. Because it starts with nothing, each instance is incredibly cheap. Some minigame networks choose it for their game servers, though it's rarely the first pick. Where it really shines is custom-made projects: things that couldn't be done on Spigot at all, and mainly Hypixel-style networks, where it runs a lot smoother. Done well, it scales to **very large** servers, think 5,000 players on one server at around 10 ms per tick. Yes, really. 😭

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


## I-it's not like we wanted to beat UniverseSpigot or anything!

<p align="center"><img src="../assets/momo-deviluke-to-love-ru.gif" alt="An anime girl pouting with an angry mark: it's not like we care or anything!" width="220"></p>

Okay, fine. Full disclosure: when we started optimizing, the bar we kept measuring ourselves against was **UniverseSpigot**, the one everyone calls the best of the best. A factions server running it holds 20 TPS at **0.2 ms per tick with 60 players**, and we wanted *that*.

Hexa is at **0.33 ms per tick with 60 players**. So no, we haven't caught it yet. It's a different server with a different workload, so it's not a fair race anyway, and it's not like we keep a sticky note with "0.2" on the monitor. B-baka! 😤

The 0.2 ms target is still open, and we're still going.

<br>

<div align="center"><sub>Want the story behind Hexa being free? <b><a href="WHY-FREE.md">Why Free? →</a></b></sub></div>
