<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <b>Minestom</b> &nbsp;·&nbsp; <a href="WHY-FREE.md">Why Free?</a></sub>

# Minestom

Not a jar. A way to build your own server from nothing.<br><sub>Free and open source. Amazing for the right project, and a trap for the wrong one.</sub>

</div>

## What it is

[Minestom](https://github.com/Minestom/Minestom) is not a server jar like Hexa or the paid jars. It's a free, open-source library for writing your own Minecraft server in Java code. Because it starts with nothing, each instance is incredibly cheap. Some minigame networks choose it for their game servers, though it's rarely the first pick. Where it really shines is custom-made projects: things that couldn't be done on Spigot at all, and mainly Hypixel-style networks, where it runs a lot smoother. Done well, it scales to **very large** servers, think 5,000 players on one server at around 10 ms per tick. Yes, really. 😭

## Where it fits

| Game mode | Minestom? |
|:---|:---|
| **Hubs / Lobbies** | ⭐ **The best pick.** A lobby is simple to build, and with enough network it could hold 10,000 players |
| **Practice / Duels** | ⭐ Great fit, and the quickest kind of server to build |
| **Events / Tournaments** | ⭐ Great fit: cheap instances you spin up and tear down |
| **Minigames** (BedWars, SkyWars, Build Battle) | ⭐ Great fit, and what Hypixel-style networks use it for |
| **Parkour / Adventure maps** | ⭐ Good fit: few players, simple rules |
| **SMP, Factions, HCF, Skyblock, UHC, Prison and other survival modes** | ❌ Use a Paper fork. You'd be rebuilding the whole game |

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
