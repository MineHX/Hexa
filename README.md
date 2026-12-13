<div align="center">

<img src="assets/banner.png" alt="Hexa Banner" width="100%">

# Hexa
### High-Performance Minecraft Server Software by MineHX

**Hexa** is a high-performance Minecraft server built to hold large player counts at low tick times. It combines smart packet batching with deep tick-level optimizations: heavy work is spread evenly across ticks, idle players and mobs rest, and worlds, players and pathfinding run in parallel.

[![Website](https://img.shields.io/badge/Website-minehx.com-333333?style=for-the-badge&logo=google-chrome&logoColor=007bff)](https://minehx.com)
[![Documentation](https://img.shields.io/badge/Java-Docs-333333?style=for-the-badge&logo=openjdk&logoColor=white&labelColor=ED8B00)](https://jd.minehx.com)

</div>

## Project Overview

Hexa replaces standard protocol handling with a smart batching system and reworks the server tick so it stays flat under load. Every change from vanilla behavior is on by default and can be turned off in `hexa.yml`.

---

## Server Administrators

Hexa is a drop-in replacement for Purpur. Download the latest JAR from our website and run it just like you would run a standard Purpur server.

* Latest Builds: [minehx.com](https://minehx.com)

Switching from Pulse? Your `pulse.yml` is renamed to `hexa.yml` on first start. The admin command is now `/hexa`, and permissions are `hexa.*`.

---

## Plugin Developers

Hexa provides a specialized API for advanced networking control and virtual entity/block management.

### Maven Repository
Add this to your project to access the Hexa API:

```xml
<repository>
    <id>minehx-repo</id>
    <url>https://maven.minehx.com/snapshots</url>
</repository>

<dependency>
    <groupId>com.minehx.hexa</groupId>
    <artifactId>hexa-api</artifactId>
    <version>1.21.11-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```

### Gradle (Kotlin DSL)
```kotlin
repositories {
    maven("https://maven.minehx.com/snapshots")
}

dependencies {
    compileOnly("com.minehx.hexa:hexa-api:1.21.11-SNAPSHOT")
}
```

* API Javadocs: [jd.minehx.com](https://jd.minehx.com)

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

## Credits

Hexa is a fork of [**Pulse**](https://github.com/Pulse-MC/Pulse), created by Tizis and the [Pulse-MC team](https://github.com/Pulse-MC). The packet batching system, virtual block and entity API, and this README's design come from their work. Thank you!

Hexa also builds on [Purpur](https://github.com/PurpurMC/Purpur), [Paper](https://github.com/PaperMC/Paper) and Spigot. See [LICENSE.md](LICENSE.md).

---

<div align="center">
  <a href="https://minehx.com"><img src="assets/logo.png" alt="MineHX" width="120"></a><br>
  <b>Hexa by <a href="https://minehx.com">MineHX</a></b>
</div>
