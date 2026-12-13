<div align="center">

<img src="assets/HEXA%20Neon%20Minecraft%20Performance%20Banner.png" alt="Hexa by MineHX: 2,000 players at 20 TPS, 9.4 ms per tick at 1,000 players, 0.33 ms per tick at 60 players" width="100%">

# Hexa

**High-performance Minecraft server software by MineHX.**<br>
Built to hold big crowds at low tick times. Free and open source, forever.

[![Download](https://img.shields.io/github/v/release/MineHX/Hexa?style=for-the-badge&logo=github&label=Download&labelColor=0d1117&color=9BE22D)](https://github.com/MineHX/Hexa/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/MineHX/Hexa/build.yml?branch=main&style=for-the-badge&label=Build&labelColor=0d1117&color=9BE22D)](https://github.com/MineHX/Hexa/actions/workflows/build.yml)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-9BE22D?style=for-the-badge&labelColor=0d1117)](https://github.com/MineHX/Hexa/releases/latest)
[![Website](https://img.shields.io/badge/minehx.com-9BE22D?style=for-the-badge&labelColor=0d1117)](https://minehx.com)
[![Servers](https://img.shields.io/bstats/servers/36037?style=for-the-badge&label=Servers&labelColor=0d1117&color=9BE22D)](https://bstats.org/plugin/server-implementation/hexa-paper/36037)
[![Players](https://img.shields.io/bstats/players/36037?style=for-the-badge&label=Players&labelColor=0d1117&color=9BE22D)](https://bstats.org/plugin/server-implementation/hexa-paper/36037)

**[Download](https://github.com/MineHX/Hexa/releases/latest)** &nbsp;·&nbsp;
**[Benchmarks](docs/BENCHMARKS.md)** &nbsp;·&nbsp;
**[Hardware](docs/HARDWARE.md)** &nbsp;·&nbsp;
**[vs. Paid Jars](docs/PAID-JARS.md)** &nbsp;·&nbsp;
**[Minestom](docs/MINESTOM.md)** &nbsp;·&nbsp;
**[Why Free?](docs/WHY-FREE.md)**

<br>

<table>
  <tr>
    <td align="center" width="25%"><h2>3,000</h2><sub>players at 20 TPS</sub></td>
    <td align="center" width="25%"><h2>6.9 ms</h2><sub>per tick, 1,000 players spread out</sub></td>
    <td align="center" width="25%"><h2>0.33 ms</h2><sub>per tick, 60 players</sub></td>
    <td align="center" width="25%"><h2>$0</h2><sub>no paid tier, ever</sub></td>
  </tr>
</table>

</div>

## Get started

Hexa is a drop-in replacement for Purpur. Download the jar from the **[Releases tab](https://github.com/MineHX/Hexa/releases/latest)**, drop it in, and start your server like you always do.

> [!TIP]
> Every push to `main` is built and released automatically. Run **`/update`** in-game and Hexa fetches and verifies the newest build for you.

Hexa starts with stock Paper and Purpur settings. Run **`/optimize`** (ops, or permission `hexa.command.optimize`) to tune `server.properties`, `bukkit.yml`, `spigot.yml`, `paper-world-defaults.yml` and `purpur.yml` for performance, then restart. It only changes settings still at their vanilla default.

Every change from vanilla behavior has its own switch in `hexa.yml`. Coming from Pulse? Your `pulse.yml` becomes `hexa.yml` on first start, and the command is now `/hexa`.

## What's inside

<table>
  <tr>
    <td width="50%" valign="top"><b>Packet batching</b><br><sub>Groups each tick's packets so the network never chokes, while hits and damage go out instantly.</sub></td>
    <td width="50%" valign="top"><b>Spread ticks</b><br><sub>Joins, quits, chunk saves and spawning are split across ticks instead of spiking one.</sub></td>
  </tr>
  <tr>
    <td valign="top"><b>Resting entities</b><br><sub>Idle players, mobs, minecarts, furnaces and brewing stands skip work until something changes.</sub></td>
    <td valign="top"><b>Parallel ticking</b><br><sub>Worlds, players, sensors, tracker scans and pathfinding can run on worker threads.</sub></td>
  </tr>
  <tr>
    <td valign="top"><b>Hub mode & Lag Shield</b><br><sub>Hold huge crowds in one place, and ride out lag spikes by lowering view distance for a moment.</sub></td>
    <td valign="top"><b>Virtual blocks & entities</b><br><sub>A plugin API for client-side blocks and entities that survive chunk updates.</sub></td>
  </tr>
</table>

## Performance

Every run held **20 TPS** with no kicks. GravelHost Premium plan in Dallas, Ryzen 9 5950X, 10 GB of RAM, stock startup flags.

| Test | MSPT |
|:---|---:|
| 60 players: AFK, walking and fighting | **0.33** |
| 1,000 players spread over 1,000×1,000 | **6.9** |
| 1,000 players in one spot | **9.4** |
| 2,000 players spread over 1,000×1,000 | **17.4** |
| 2,000 players in one spot | **19.4** |
| 3,000 players spread over 1,000×1,000 | **29.6** |

<sub>MSPT is milliseconds per tick; under 50 ms holds 20 TPS. Full methodology and 114 builds of progress in <b><a href="docs/BENCHMARKS.md">Benchmarks</a></b>. Will it run on your machine? See <b><a href="docs/HARDWARE.md">Hardware</a></b>.</sub>

## Why is this free?

MineHX is a **team, not a company**: server owners who wanted a server that didn't run like crap or cost north of $350. Hexa is GPLv3 like Paper and Purpur, so a closed paid jar was never on the table anyway.

**[Read the whole story →](docs/WHY-FREE.md)** &nbsp;·&nbsp; **[See how Hexa compares to the paid jars →](docs/PAID-JARS.md)**

## For developers

<details>
<summary><b>Use the Hexa API</b> (Gradle or Maven)</summary>

<br>

The API is published to a Maven repository on GitHub Pages, no login needed. It sits next to PaperMC's repository, which hosts its dependencies.

**Gradle (Kotlin):**

```kotlin
repositories {
    maven("https://minehx.github.io/Hexa/")
    maven("https://repo.papermc.io/repository/maven-public/")
}
dependencies {
    compileOnly("com.minehx.hexa:hexa-api:1.21.11-R0.1-SNAPSHOT")
}
```

**Maven (`pom.xml`):**

```xml
<repositories>
    <repository>
        <id>hexa</id>
        <url>https://minehx.github.io/Hexa/</url>
    </repository>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.minehx.hexa</groupId>
        <artifactId>hexa-api</artifactId>
        <version>1.21.11-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

</details>

<details>
<summary><b>Build from source</b></summary>

<br>

Needs JDK 21.

```sh
./gradlew applyAllPatches createMojmapPaperclipJar
```

The jar lands in `hexa-server/build/libs`. Pull requests are welcome: see [Contributing](CONTRIBUTING.md).

</details>

## Credits

Hexa is a fork of **[Pulse](https://github.com/Pulse-MC/Pulse)** by Tizis and the [Pulse-MC team](https://github.com/Pulse-MC), who built the packet batching, the virtual block and entity API, and this README's original design. Thank you! Hexa also builds on [Purpur](https://github.com/PurpurMC/Purpur), [Paper](https://github.com/PaperMC/Paper) and Spigot.

> [!IMPORTANT]
> Use it, fork it, change it. Just **credit MineHX, Hexa and Pulse** with a link back, and **please don't resell it**. Details in [LICENSE.md](LICENSE.md).

<br>

<div align="center">
  <a href="https://minehx.com"><img src="assets/logo.png" alt="MineHX" width="96"></a><br>
  <b>Hexa by <a href="https://minehx.com">MineHX</a></b><br>
  <sub>MineHX is a team, not a company.</sub>
</div>
