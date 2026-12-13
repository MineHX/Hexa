# Hexa bench kit

The load test behind every number at https://github.com/MineHX/Hexa/blob/main/docs/BENCHMARKS.md.
It joins hundreds or thousands of bots, measures for 2 minutes, then checks that every bot saw
every other bot in the right place.

**Only use this on a separate test server, never your live one.** The bots need `online-mode=false`,
so block the server's port from the internet while it runs.

You'll need Linux (any VPS, or WSL2 on Windows), Java 21 or newer, at least 8 CPU threads and 14 GB of free RAM.
The server and the bots share the machine; the bots are pinned to the last third of the cores. That's how all our
published numbers were made too. We're building a standalone bot client that runs on its own machine.

## 1. Set up

1. Put the Hexa jar from the same release in an empty folder and accept the EULA (`eula=true` in `eula.txt`).
2. Unzip this kit into that folder. It adds `plugins/`, `bench/`, and the `server.properties` and `hexa.yml` behind
   our numbers. Our `hexa.yml` freezes mob AI and turns off the lag shield, so the test measures players alone.
   Delete it to test Hexa's defaults instead, but then your numbers won't line up with ours.
3. Start the server with a 10 GB heap: `java -Xmx10G -jar Hexa-*.jar nogui`

## 2. Run

Type these into the console one at a time. Wait for `DONE <name>` before the next one.

    hostbench run warm   1000 60  spread
    hostbench run m60    60   120 mixed
    hostbench run s1000  1000 120 spread
    hostbench run s2000  2000 120 spread
    hostbench run s3000  3000 120 spread

The first run is a warm-up that generates the terrain, so don't count it.

Modes: `spread` (players walk out to their own spot over 1,000x1,000 blocks), `mixed` (35% AFK, 55% walking,
10% fighting), `crowd` (everyone near spawn, fighting), `factions` (60% AFK, 30% walking, 10% fighting).

## 3. Read the results

Everything goes to `bench/host.log`:

    RESULT s1000 players=1000 avg_mspt=6.88       <- your number: milliseconds per tick, lower is better
    RESULT s1000-jfr players=1000 avg_mspt=7.01   <- second half, with the profiler on (slightly higher)
    [verify] pairs=301624 wrong=0 ...              <- 0 wrong = every player saw everyone correctly

Under 50 ms per tick is a steady 20 TPS. Each run also saves a Java Flight Recorder profile, `bench/<name>.jfr`.

Compare with our results and measured machines:
https://github.com/MineHX/Hexa/blob/main/docs/HARDWARE.md

We'd love to see your numbers: post them in https://github.com/MineHX/Hexa/issues with your CPU and host.
