<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <b>Benchmarks</b> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <a href="MINESTOM.md">Minestom</a> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Benchmarks

Every optimization is its own patch, and every build was measured before the next.<br><sub>A build is called <code>pN</code> after its patch count. MSPT is milliseconds per tick: under 50 ms holds 20 TPS. <b>Every run held 20 TPS with no kicks.</b></sub>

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


- Players are lightweight bots on the same machine, at simulation distance 6. Runs last 60 to 120 seconds, with a Java Flight Recorder profile of every run.
- After each run the bots check that everyone sees everyone else in the right place ("wrong positions").
- Crowd tests freeze mob AI so they measure players, not mobs; the spread and factions tests keep it on where noted. Parallel player ticks are opt-in and marked where used.
- Results on shared hosts vary by about 20% between runs.

<br>

<div align="center"><sub>Will it run on your machine? <b><a href="HARDWARE.md">See Hardware →</a></b></sub></div>
