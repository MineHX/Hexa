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

## Measured on real servers

We rented nine cloud servers on AWS and ran the exact same test on every one: the same Hexa build, the same settings and world, and the same [bench kit you can download](BENCHMARKS.md#benchmark-your-own-server). Players were spread over 1,000×1,000 blocks. **Every server held 20 TPS through 3,000 players**, with 0 wrong positions.

| Server | CPU | Clock | vCPU | 60 players | 1,000 | 2,000 | 3,000 | Players with room for plugins |
|:---|:---|---:|---:|---:|---:|---:|---:|---:|
| AWS m8azn.3xlarge | AMD EPYC 9R05 (Zen 5) | 5.0 GHz | 12 | 0.25 | **2.2** | **6.2** | **13.5** | **3,000+** |
| AWS c8a.4xlarge | AMD EPYC 9R45 (Zen 5) | 4.5 GHz | 16 | **0.23** | 3.2 | 7.6 | 14.5 | **3,000+** |
| AWS c8a.2xlarge | AMD EPYC 9R45 (Zen 5) | 4.5 GHz | 8 | 0.25 | 2.8 | 8.8 | 16.0 | **3,000+** |
| AWS c8g.4xlarge | AWS Graviton4 (ARM) | 2.8 GHz | 16 | 0.50 | 4.5 | 11.1 | 19.5 | **3,000+** |
| AWS c7a.4xlarge | AMD EPYC 9R14 (Zen 4) | 3.7 GHz | 16 | 0.53 | 4.9 | 10.7 | 20.2 | **3,000+** |
| AWS c8i.4xlarge | Intel Xeon 6975P-C (Granite Rapids) | 3.9 GHz | 16 | 0.37 | 3.8 | 11.9 | 22.6 | **3,000+** |
| AWS c6a.4xlarge | AMD EPYC 7R13 (Zen 3) | 3.6 GHz | 16 | 0.55 | 5.5 | 13.5 | 25.7 | **~2,900** |
| GravelHost Premium <sub>(shared)</sub> | AMD Ryzen 9 5950X (Zen 3) | 4.9 GHz | 32 | 0.33 | 6.9 | 17.4 | 29.6 | **~2,600** |
| AWS m5zn.3xlarge | Intel Xeon 8252C (Cascade Lake) | 4.5 GHz | 12 | 0.49 | 6.2 | 15.9 | 30.9 | **~2,600** |
| AWS z1d.3xlarge | Intel Xeon 8151 (Skylake) | 4.0 GHz | 12 | 0.53 | 6.9 | 17.6 | 33.2 | **~2,500** |

<sub>Milliseconds per tick (MSPT), lower is better; under 50 is a steady 20 TPS. The last column is the most players that keep the tick under 25 ms, leaving half for plugins. "3,000+" means it still had room at 3,000, the most we tested. Clocks are the sustained speeds AWS lists, and the 5950X's is its boost clock. Tested December 2026 on Amazon Corretto 25 with a 10 GB heap, mob AI frozen and the lag shield off, so the test measures players. The bots ran on the same machine, pinned to the last third of its cores, so the server had about two thirds of the vCPU listed.</sub>

> [!IMPORTANT]
> **The bots ran on the same server as Hexa for every result in this table, including the GravelHost one.** Our bench plugin starts them on the machine itself and pins them to the last third of its cores. They share the CPU's cache and memory with the server and can slow it a little, but they also skip a real network, so treat these numbers as a close guide, not an exact match for your setup.
>
> **We're building a standalone bot client** that runs on its own machine, isn't started by a plugin, and connects over a real network, so future results measure the server alone.

**What we learned:**

- **A newer core beats a higher clock.** At the same 4.5 GHz, the Zen 5 c8a ran 3,000 players in less than half the time of the Cascade Lake m5zn. The CPU's generation matters more than the GHz on the box.
- **You don't need many cores.** The 8-vCPU c8a.2xlarge nearly matched the 16-vCPU one, and at 3,000 players the server only kept about one core busy on average. Single-core speed is what counts.
- **ARM is a solid choice.** AWS Graviton4 at 2.8 GHz beat both older Intel chips at every size, and even the 2024 Intel chip at 2,000 and 3,000 players.
- **A quiet server beats a busy fast one.** Our shared 5950X landed beside AWS's older Intel chips, while a dedicated slice of a current chip ran 2 to 3 times faster. Ask your host how busy their machines are (see [below](#your-host-matters-as-much-as-your-cpu)).

## How your CPU compares

The estimates in this table are scaled from our *shared* 5950X, so on a quiet machine expect better than they say.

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
