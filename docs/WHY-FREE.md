<div align="center">

<sub><a href="../README.md">Hexa</a> &nbsp;·&nbsp; <a href="BENCHMARKS.md">Benchmarks</a> &nbsp;·&nbsp; <a href="HARDWARE.md">Hardware</a> &nbsp;·&nbsp; <a href="PAID-JARS.md">vs. Paid Jars</a> &nbsp;·&nbsp; <a href="MINESTOM.md">Minestom</a> &nbsp;·&nbsp; <b>Why Free?</b></sub>

# Why TF did we release this for free?!??!??!?

Honestly? A few reasons.

</div>

## Where we're coming from

We're not a company at all. MineHX is a team, and we've been in the Minecraft server community **since 2017**, back when server.pro was an "okay" host that gave you server credits instead of monthly plans.

Since then we've run, among others:

| Server | When |
|:---|:---|
| **PrimeTiers** | Now |
| **PvPTemple** | 2023 |
| **VeracityMC** | 2021 to 2022 |
| **havocmc.co** | 2021 to 2022 |
| **GalaxyMC** | 2021 to 2022 |
| **OfficialHCF** | 2019 |

…and several others. Every one of us has been there: a crowd shows up for an event, TPS drops, the chat fills with "lag??", and the fix on offer is a better machine or a premium jar.

## The jar we couldn't afford

Here's the honest version.

Back in 2021 and 2022, running GalaxyMC, VeracityMC and havocmc.co, we had **no money**. A real paid jar was out of the question, so we did what a lot of broke server owners did: we downloaded **cracked** copies of BeerSpigot, WineSpigot, StellarSpigot and whatever else was "worth it", rationed through a $10 premium BlackSpigot account and its monthly download limit.

It never worked. No matter what we did, the server crashed. Partly because cracked jars are cracked for a reason and break in ways nobody will ever fix for you, and partly because we simply couldn't afford a jar that would actually hold our player counts.

**Hexa is the jar we needed back then.** The kind of performance people pay hundreds for, built in the open, free, so no other broke server owner has to go hunting for a cracked jar and hope it doesn't take their server down.

## What we've seen go wrong with paid jars

- **They disappear.** *Hm hm, Diz.* BeerSpigot's owner vanished, and even the older versions went with them. Paying customers were left on a jar nobody would ever update again.
- **Cracked copies crash.** And anything downloaded from a cracking forum can carry far worse than bugs. We learned that the hard way.
- **Fixes wait in line.** A jar that updates once a month means your bug waits a month behind everyone else's.
- **The price adds up.** Per-version licenses, monthly "plus" tiers and IP limits turn a $70 jar into hundreds a year.

## Why bother, in 2026?

We know Minecraft isn't in its golden age anymore. The days of **2,000 to 4,000 players on a single Factions server** and **nearly 60,000 on Hypixel** are behind us. *(RIP vanitymc.co and thearchon.net by TheCampingRusher. You will be missed, even though you were pay-to-win. Thanks for the good times.)* A lot of the old-school Factions and HCF veterans have moved on: some are working on other projects, some only pick the game up once in a while, and some don't play at all. A few of us on this team are in that last group, too.

That was a hard reality to face while building this jar. We built it anyway, **out of love for the community** that raised us.

Think of it like Arcane coming back, just without crate keys, vkits and ranks being pushed down your throat. No store, no upsell. Just the server software we always wished we had, for whoever's still out here running servers.

All we ever wanted was a Minecraft server that didn't run like crap and didn't cost north of $350 for something simple. So we built the thing we wished existed, measured every change, and now it's yours too.

## It's the right thing to do (and the license agrees)

We couldn't sell it as a closed jar even if we wanted to. Hexa is built on Paper and Purpur, which are licensed under the GPLv3. That license says anyone who gets a build also gets the source code. Locking Hexa behind a paywall would break the license of the projects we stand on, and it wouldn't be fair to the people who built them. Hexa only exists because Paper, Purpur, Spigot and Pulse were shared first.

## What "free" has bought so far

Hexa didn't start fast. It started as Pulse, and we measured every single change on the way here:

| | When we started | Today |
|:---|---:|---:|
| Players held at 20 TPS | 100 on a laptop, with spikes | **2,000+** on one server |
| Tick time, everyday player counts | 11.86 ms (100 players) | **0.33 ms** (60 players) |
| Tick time, 1,000 players | 27.5 ms | **6.9 ms** spread out, **9.4 ms** in one spot |
| Builds | The original Pulse | **114** measured builds, each its own patch |

None of that was paywalled at any step, and none of it ever will be. Every number above, and how we got it, is in [Benchmarks](BENCHMARKS.md).

## The math

Here's what the same server can cost on a paid jar, using the prices from our [comparison](PAID-JARS.md):

| | One year | Notes |
|:---|---:|:---|
| UniverseSpigot, one version | $70 | A new Minecraft version is another $70 |
| UniverseSpigot + Plus | $790 | $70 plus $60 a month |
| TequilaSpigot | $300 | |
| **Hexa** | **$0** | Minecraft 1.21.11, every feature, every server |

<p align="center"><img src="../assets/kirby-yah-made-with-no-knowledge.gif" alt="Kirby making a pained, unimpressed face" width="220"></p>

That money is real. For a lot of servers it's months of hosting, a better CPU plan, or a developer's time. We'd rather you spend it there.

## What you give up (honestly)

Free isn't magic, and we'd rather tell you up front:

- **No one-on-one support line.** Help comes through [Issues](https://github.com/burnet01/Hexa/issues) from us and the community, not a private ticket with a guaranteed reply time.
- **No niche PvP extras yet.** Fast crystals, 1.8 combat and cannon modes are things some paid jars have and we don't.
- **You read the config.** Every optimization we think matters is on by default, but tuning the rest is on you.

If any of those are deal-breakers, a good paid jar might be worth it. We wrote a whole section on [when paid is worth it](PAID-JARS.md#are-paid-jars-actually-worth-it), and we mean it.

## Our promise

- **No paywalled features.** Every feature in Hexa is in the free build. There is no "pro" version.
- **The source stays open.** Every build on the Releases tab is built from this repository by GitHub Actions, in public.
- **No surprises.** Every change from vanilla behavior has its own on/off switch in `hexa.yml`.
- **Every build is checked.** `/update` verifies each download's SHA-256 before it touches your server, and every release lists the commits that went into it.
- **We keep measuring.** Every new optimization gets benchmarked before it ships. Our next target: 60 players at **0.2 ms** per tick.

## Using Hexa's code

- **Use it, fork it, change it, run it anywhere.** That's what it's here for.
- **Credit us.** Keep the credits to MineHX, Hexa and Pulse, with a link back to this repository.
- **Don't resell it.** Hexa is free and we want it to stay that way, so please don't sell it as a paid jar. Build on it and share it; just don't put a price tag on our work.

> [!NOTE]
> Hexa is GPLv3 like everything it's built on, and the GPL is the legal license. Anyone who shares a modified Hexa must share its source too. Crediting us is a binding term for MineHX's own patches; not reselling is our request. See [LICENSE.md](../LICENSE.md).

## How you can help

- ⭐ **Star the repository** so other server owners can find it.
- 🐛 **Report bugs** in [Issues](https://github.com/burnet01/Hexa/issues), with your `/version` output.
- 📊 **Share a benchmark** from your own hardware and player counts. Real numbers from real servers help everyone.
- 🔧 **Send a pull request.** See [Contributing](../CONTRIBUTING.md).
- 💬 **Tell a friend** who's fighting lag on their server.

<br>

<div align="center"><sub>Curious how Hexa stacks up? <b><a href="PAID-JARS.md">Hexa vs. the Paid Jars →</a></b></sub></div>
