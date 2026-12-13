<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <b>Hardware</b> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <a href="MINESTOM.md">Minestom</a> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Hardware

How many players your machine can hold on Hexa.<br><sub>Minecraft runs its main loop on one core, so <b>single-core speed matters most</b>. Extra cores help Hexa's parallel features.</sub>

</div>

## Recommended hardware

The player counts below leave **about half of every tick free for your plugins**, so they assume plugins that are reasonably well written. Lighter plugins mean more room; heavy or badly written ones mean less.

| Server size | CPU | Threads | RAM |
|:---|:---|:---|:---|
| **Up to 1,500 players** | Intel i7-6700K class or newer<br><sub>PassMark single-thread 2,500+</sub> | 4+ | 8 to 10 GB |
| **Up to 2,500 players** | Ryzen 5000 / Intel 12th gen or newer<br><sub>3,200+</sub> | 8+ | 10 to 16 GB |
| **2,500 to 3,000+ players** | Ryzen 9 5950X, Ryzen 7000 / 9000, Intel 14th gen<br><sub>3,400+</sub> | 16+, for parallel player ticks | 16 GB+ |

> [!NOTE]
> Our own Ryzen 9 5950X held **3,000 players at 29.6 ms per tick** and stayed at 20 TPS, with 2,000 at 17.4 ms. The estimates below predicted 29.8 ms for 3,000 before we ran it, so they hold up. Counts above 3,000 are still estimates.

## How your CPU compares

Estimates, not measurements: each CPU is scaled from our measured 5950X results by its [PassMark](https://www.cpubenchmark.net) single-thread rating, using 1,000 and 2,000 players spread over a 1,000×1,000 area, and checked against a real 3,000-player run. The last column is how many players fit while keeping the tick under 25 ms, half of the 50 ms limit, so plugins get the other half.

| CPU | Single-thread | 1,000 players<br><sub>est. MSPT</sub> | 2,000 players<br><sub>est. MSPT</sub> | Players with room for plugins<br><sub>estimate</sub> |
|:---|---:|---:|---:|---:|
| AMD Ryzen 9 9950X | 4,726 | 5.1 | 12.8 | **~3,300** |
| Intel Core i9-14900K | 4,690 | 5.1 | 12.9 | **~3,300** |
| AMD Ryzen 9 7950X | 4,251 | 5.6 | 14.2 | **~3,100** |
| Intel Core i5-12600 | 3,817 | 6.3 | 15.9 | **~2,800** |
| AMD Ryzen 7 7800X3D | 3,761 | 6.4 | 16.1 | **~2,800** |
| **AMD Ryzen 9 5950X** <sub>(tested)</sub> | **3,477** | **6.9** | **17.4** | **~2,600** |
| AMD Ryzen 9 5900X | 3,465 | 6.9 | 17.5 | **~2,600** |
| AMD Ryzen 5 5600G | 3,180 | 7.5 | 19.0 | **~2,500** |
| Intel Core i7-6700K | 2,500 | 9.6 | 24.2 | **~2,000** |
| Intel Xeon E5-2680 v4 <sub>(common on budget hosts)</sub> | 1,929 | 12.4 | 31.4 | **~1,700** |

<sub>Tick time grows a little faster than player count (about 2.5× the time for 2× the players in our runs), so the estimates bend the curve the same way. Crowds packed into one spot cost a bit more than spread-out players.</sub>

## Your host matters as much as your CPU

> [!WARNING]
> **A busy shared host can cost you more than a slower chip.** On a GravelHost Budget plan (Ryzen 5 5600G) that other customers kept 60%+ busy, 1,000 players in one spot measured **22.3 ms**, about 60% slower than the same CPU manages on a quiet machine.

- **Ask your host** which CPU your plan runs on and how many servers share it.
- **Cache helps.** The 7800X3D's large cache often helps Minecraft more than its rating suggests.
- **RAM** depends on your world and plugins more than player count. All of our tests used 10 GB, including 2,000 players, but our worlds are small and our bots carry nothing. Real servers should plan for more.

<br>

<div align="center"><sub>See the measurements behind these estimates in <b><a href="BENCHMARKS.md">Benchmarks →</a></b></sub></div>
