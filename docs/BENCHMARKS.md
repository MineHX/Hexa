[← Back to the README](../README.md)

# Benchmarks

Every optimization in Hexa is its own patch, and every build was measured before the next one. A build is called `pN` after the number of patches in it. MSPT is milliseconds per tick: a server needs under 50 ms to hold 20 TPS, and lower leaves more room for plugins and players. **Every run below held 20 TPS with no kicks.**

## Latest results (build p114)

Host: a [GravelHost](https://gravelhost.com) **Premium** plan in Dallas with 10 GB of RAM, on an **AMD Ryzen 9 5950X** (16 cores / 32 threads) shared with other customers. Hexa ran as a plain `server.jar` with the panel's stock startup flags.

| Test | Average MSPT | Notes |
|---|---:|---|
| 60 players: 21 AFK, 33 walking, 6 fighting | **0.33** | p99 0.71 to 0.88; was 1.18 at the start of this round (p93) |
| 2,000 players in one spot (p108) | **19.4** | p50 17.5, p95 32.3; 0 wrong positions of 3,992,324 player pairs |
| 2,000 players spread over 1,000×1,000 (p114) | **17.4** | p95 about 31; 0 wrong positions of 1,166,876 tracked pairs |
| 1,000 players spread over 1,000×1,000 (p114) | **6.9** | p95 about 10; 0 wrong positions |
| 1,000 players in one spot (p83) | **9.4** | opt-in parallel player ticks on 16 threads; 12.9 on one |

## How we got here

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

- Players are lightweight bots on the same machine, at simulation distance 6. Runs last 60 to 120 seconds, with a Java Flight Recorder profile of every run.
- After each run the bots check that everyone sees everyone else in the right place ("wrong positions").
- Crowd tests freeze mob AI so they measure players, not mobs; the spread and factions tests keep it on where noted. Parallel player ticks are opt-in and marked where used.
- Bots are not real players, and most runs have no plugins listening to events. Real servers will see higher numbers. Results on shared hosts vary by about 20% between runs.

---

## Recommended hardware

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
