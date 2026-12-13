<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <b>Minestom</b> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Minestom

Not a jar. A way to build your own server from nothing.<br>
<sub>Free and open source. Amazing for the right project, and a trap for the wrong one.</sub>

<br>

<table>
  <tr>
    <td align="center" width="33%"><h2>5,000</h2><sub>players on one server at ~10 ms per tick</sub></td>
    <td align="center" width="33%"><h2>10,000</h2><sub>in a lobby, with enough network</sub></td>
    <td align="center" width="33%"><h2>0</h2><sub>Bukkit plugins or anticheats</sub></td>
  </tr>
</table>

</div>

## What it is

[Minestom](https://github.com/Minestom/Minestom) is a free, open-source library for writing your own Minecraft server in Java. It isn't a server jar like Hexa or the paid jars: it starts with nothing, which is exactly why each instance is so cheap.

Some minigame networks use it for their game servers, though it's rarely the first pick. Where it really shines is **custom-made projects**, things that couldn't be done on Spigot at all, and mainly **Hypixel-style networks**, where it runs a lot smoother.

## Where it fits

| | Game mode | Why |
|:---:|:---|:---|
| ⭐ | **Hubs / Lobbies** | The best pick. Simple to build, and it holds enormous crowds |
| ⭐ | **Practice / Duels** | The quickest kind of server to build |
| ⭐ | **Events / Tournaments** | Cheap instances you spin up and tear down |
| ⭐ | **Minigames** <sub>BedWars, SkyWars, Build Battle</sub> | What Hypixel-style networks use it for |
| ⭐ | **Parkour / Adventure maps** | Few players, simple rules |
| ❌ | **SMP, Factions, HCF, Skyblock, UHC, Prison** | Use a Paper fork. You'd be rebuilding the whole game |

```mermaid
quadrantChart
    title Is Minestom worth it for your game mode?
    x-axis Easy to build --> Hard to build
    y-axis Little gain --> Big gain
    quadrant-1 Only for big teams
    quadrant-2 The sweet spot
    quadrant-3 Fine either way
    quadrant-4 Use a Paper fork
    Hubs: [0.15, 0.92]
    Practice: [0.22, 0.74]
    Events: [0.53, 0.52]
    Minigames: [0.45, 0.8]
    Parkour: [0.16, 0.38]
    Skyblock: [0.74, 0.3]
    Prison: [0.7, 0.24]
    Factions: [0.84, 0.32]
    SMP: [0.8, 0.16]
    UHC: [0.94, 0.12]
```

## It starts with *nothing*

> [!CAUTION]
> **Please read this carefully before choosing Minestom.** When we say it starts with nothing, we mean *nothing*.

| Out of the box | On Minestom |
|:---|:---|
| **Terrain** | No world generation, caves, biomes or trees. Even the flat world in the getting-started guide is code you write |
| **Saving** | Worlds don't save. Everything is gone when the server stops, unless you write it |
| **PvP** | No hit detection, damage, knockback, armor or death. **No enchantments register** |
| **Mobs** | No zombie knows how to be a zombie. Use a spawn egg and **nothing spawns** |
| **Items** | Break a block and nothing drops. Press Q and nothing happens |
| **Commands** | Not `/gamemode`, not `/tp`, not `/give`. You write every one |
| **Survival** | No crafting, furnaces, redstone, hunger, or inventories that work like vanilla |

There's a real community behind Minestom, and libraries to help you start, like ones for PvP or world loading. But for your exact use case, unless someone has already built it, shown it off and open-sourced it, **you're on your own**.

<div align="center">

*Everything you thought was Minecraft was a lie. That was Spigot building it for you. This is Minestom.*

### **YOU'D BE BUILDING MINECRAFT BY HAND, FROM SCRATCH.**

</div>

## How long would it take?

Rough guesses from our own attempts, for a **team of developers**, even with AI writing the code for you:

| Project | Time on Minestom |
|:---|:---|
| Practice server, arena PvP or one simple minigame | **Weeks**, the shortest |
| A polished minigame network | **Months** |
| A Factions server that actually feels right | **Many months** |
| A UHC server | **A very long time.** Survival worldgen, mobs, crafting, enchanting and PvP, all by hand. At that point, **just use a fork of Paper** |

```mermaid
xychart-beta
    title "Rough time to build on Minestom (months, a small team)"
    x-axis ["Practice / 1 minigame", "Minigame network", "Factions", "UHC"]
    y-axis "Months" 0 --> 12
    bar [1, 4, 9, 12]
```

<sub>UHC's bar is capped at 12: past that point you'd be faster on a Paper fork.</sub>

> [!NOTE]
> **We say this from experience.** We built three separate Minestom servers and tried to polish them, and we got this Paper fork fast and stable **a lot** quicker, and better, than any of them. That's not meant to scare anyone off: Minestom is a great project, and building a server from nothing teaches you more about Minecraft than anything else. Just go in knowing what you're signing up for.

> [!WARNING]
> **Minestom does not support Bukkit, Spigot or Paper plugins, and it does not support modern anticheats.** Anticheats are the main concern: there's no Grim, Vulcan or anything like them to drop in, so you either write your own or go without.

<br>

<div align="center"><sub>Running a survival-style server? <b><a href="PAID-JARS.md">Compare Hexa and the paid jars →</a></b></sub></div>
