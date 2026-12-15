import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * A faction raid: spaced out cannons that reach from build height down, shooting at a base of twelve separate walls far
 * away: cobblestone, watered, sand, gravel and lava/water regen walls. /cannonbench raid [cannons=10] [volleys=24] [runs=3]
 *
 * One cannon is 30 barrels, 3 wide and 10 levels high, so one volley hits a wall at every height. It fires a volley every
 * 1.5 seconds: 900 TNT, and another 1,620 TNT as charge. Each barrel (it fires towards +x):
 *   - x 1..6: 18 charge dispensers that fire three times around a water channel (the water protects the cannon)
 *   - x 8: the shot. Ten dispensers fire three times onto a carpet whose height is exactly the center of the charge
 *     explosions, so the shot leaves flat
 * After every second volley a column of sand as high as the wall follows. It fills the water in front of the next watered wall, so the
 * volley after it explodes next to sand instead of in water.
 *
 * What the plugin does instead of redstone: it powers the shot dispensers and the upper charge row, it sets the fuses so
 * that a whole charge, and a whole shot, explodes in one tick, and it adds the sand with the position and speed the shot
 * had. TNT, sand, water, lava, dispensers and explosions are the server's own.
 */
final class RaidBench implements Listener {

    private static final int LEVELS = 10, LEVEL_HEIGHT = 7, TOP_LEVEL = 313, FLOOR = TOP_LEVEL - (LEVELS - 1) * LEVEL_HEIGHT - 4, TOP = 316;
    private static final int COLUMNS = 3, SPACING = 6, CANNON_GAP = 20, BARRELS = COLUMNS * LEVELS, CHARGES = 6;
    private static final int CHARGE_PULSES = 3, SHOT_PULSES = 3, PULSE_GAP = 5, CHARGE_START = 11, LAUNCH = 30, FLIGHT = 12;
    private static final int SHOT_TNT = SHOT_PULSES * 10, CHARGE_TNT = CHARGE_PULSES * CHARGES * 3;
    private static final int WALL_X = 120, WALL_GAP = 7, WALL_THICK = 4, VOLLEY_TICKS = LAUNCH, TAIL_TICKS = 140;
    private static final String[] WALLS = {"cobble", "watered", "sand", "regen", "cobble", "gravel", "watered", "sand", "regen", "cobble", "watered", "gravel"};
    private static final int END_X = WALL_X + WALLS.length * WALL_GAP;
    private static final Material HARD = Material.CRYING_OBSIDIAN; // plain obsidian is breakable on some faction jars

    private final CannonBench plugin;
    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private final int cannons, barrels, volleys, runs;
    private final World world;
    private final Location[] shotAt;
    private final Vector[] shotSpeed;
    private final int[] broken = new int[WALLS.length];
    private final java.util.List<Location> chargeAt = new java.util.ArrayList<>();
    private int misfires, launchTick;
    private int run, volleyStart, flight, exploded, atWalls, cannonHits, sandFired, sandLanded, sandThrown, mostTnt;
    private long slowest, lastCpu;
    private boolean counting;

    RaidBench(final CannonBench plugin, final int cannons, final int volleys, final int runs) {
        this.plugin = plugin;
        this.cannons = cannons;
        this.barrels = cannons * BARRELS;
        this.volleys = Math.min(40, volleys);
        this.runs = runs;
        this.shotAt = new Location[this.barrels];
        this.shotSpeed = new Vector[this.barrels];
        World raid = Bukkit.getWorld("cannonraid2");
        if (raid == null) {
            raid = new WorldCreator("cannonraid2").generator(new ChunkGenerator() {}).generateStructures(false).createWorld();
            raid.setAutoSave(false);
        }
        this.world = raid;
        for (int x = -2; x <= (END_X + 32) >> 4; ++x) for (int z = -2; z <= (this.width() + 32) >> 4; ++z) raid.addPluginChunkTicket(x, z, plugin);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.say(cannons + " cannons, each " + BARRELS + " barrels shooting " + BARRELS * SHOT_TNT + " TNT (+" + BARRELS * CHARGE_TNT + " charge), " + this.volleys + " volleys per run, " + runs + " runs");
        for (final Player player : Bukkit.getOnlinePlayers()) {
            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(new Location(raid, 70, TOP_LEVEL - 10, this.width() + 45, -135, 20));
        }
        this.later(20, this::startRun);
    }

    World world() {
        return this.world;
    }

    private static int z(final int barrel) {
        return barrel % BARRELS % COLUMNS * SPACING + barrel / BARRELS * (COLUMNS * SPACING + CANNON_GAP);
    }

    private static int y(final int barrel) {
        return TOP_LEVEL - barrel % BARRELS / COLUMNS * LEVEL_HEIGHT;
    }

    private int width() {
        return z(this.barrels - 1);
    }

    private void later(final int ticks, final Runnable task) {
        this.plugin.getServer().getScheduler().runTaskLater(this.plugin, task, ticks);
    }

    private long cpu() {
        return this.threads.getCurrentThreadCpuTime();
    }

    // ---- building

    private void fill(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final Material type) {
        for (int x = x1; x <= x2; ++x) for (int z = z1; z <= z2; ++z) for (int y = y1; y <= y2; ++y) {
            final Block block = this.world.getBlockAt(x, y, z);
            if (block.getType() != type) block.setType(type, false);
        }
    }

    private void set(final int x, final int y, final int z, final Material type) {
        this.world.getBlockAt(x, y, z).setType(type, true);
    }

    private void dispenser(final int x, final int y, final int z, final BlockFace facing) {
        final Directional data = (Directional) Material.DISPENSER.createBlockData();
        data.setFacing(facing);
        final Block block = this.world.getBlockAt(x, y, z);
        block.setBlockData(data, true);
        final Dispenser dispenser = (Dispenser) block.getState(false);
        for (int slot = 0; slot < 2; ++slot) dispenser.getInventory().setItem(slot, new ItemStack(Material.TNT, 64));
    }

    private interface DispenserAction {
        void at(int x, int y, int z, BlockFace facing);
    }

    /** Top down on purpose: a dispenser is also powered through the block above it, so cutting power bottom up leaves it triggered. */
    private static void shot(final int barrel, final DispenserAction action) {
        final int y = y(barrel), z = z(barrel);
        for (int up = 5; up >= 2; --up) {
            action.at(8, y + up, z - 1, BlockFace.SOUTH);
            action.at(8, y + up, z + 1, BlockFace.NORTH);
            if (up >= 4) action.at(7, y + up, z, BlockFace.EAST);
        }
    }

    private static void charge(final int barrel, final DispenserAction action) {
        final int y = y(barrel), z = z(barrel);
        for (int x = 1; x <= CHARGES; ++x) {
            action.at(x, y + 2, z, BlockFace.DOWN);
            action.at(x, y + 1, z - 1, BlockFace.SOUTH);
            action.at(x, y + 1, z + 1, BlockFace.NORTH);
        }
    }

    private void buildBarrel(final int barrel) {
        final int y = y(barrel), z = z(barrel);
        this.fill(-2, y, z - 2, 10, y + LEVEL_HEIGHT - 1, z + 2, Material.AIR);
        this.fill(-2, y, z - 2, 8, y, z + 2, HARD);
        this.fill(-2, y + 1, z - 2, -1, y + 1, z + 2, HARD);
        for (final int x : new int[] {0, 7, 8}) {
            this.set(x, y + 1, z - 1, HARD);
            this.set(x, y + 1, z + 1, HARD);
        }
        this.set(8, y + 1, z, Material.GRAY_CARPET); // the water ends one block before this
        charge(barrel, this::dispenser);
        for (int x = 0; x <= CHARGES; ++x) {
            this.set(x, y + 2, z - 1, Material.REDSTONE_WIRE);
            this.set(x, y + 2, z + 1, Material.REDSTONE_WIRE);
        }
        for (int dz = -1; dz <= 1; ++dz) this.set(-1, y + 2, z + dz, Material.REDSTONE_WIRE);
        shot(barrel, this::dispenser);
        this.set(0, y + 1, z, Material.WATER);
    }

    private void buildWalls() {
        final int z1 = -12, z2 = this.width() + 12;
        this.fill(WALL_X - 10, FLOOR + 1, z1, END_X, TOP, z2, Material.AIR);
        for (int i = 0; i < WALLS.length; ++i) {
            final int x = WALL_X + i * WALL_GAP;
            if (WALLS[i].equals("regen")) {
                // Repeats every three blocks: stone to break, lava below the next shelf. Broken stone fills with water from
                // behind, and the lava above it turns that water into stone again, about 1.5 seconds later.
                this.fill(x, FLOOR + 1, z1, x + 3, TOP, z2, Material.COBBLESTONE);
                for (int y = FLOOR + 1; y + 1 <= TOP - 1; y += 3) {
                    this.fill(x + 1, y, z1 + 1, x + 1, y, z2 - 1, Material.STONE);
                    this.fill(x + 2, y, z1 + 1, x + 2, y, z2 - 1, Material.WATER);
                    this.fill(x + 1, y + 1, z1 + 1, x + 1, y + 1, z2 - 1, Material.LAVA);
                }
                continue;
            }
            // sand and gravel walls close their own holes: what is above falls down
            this.fill(x, FLOOR + 1, z1, x, TOP, z2, switch (WALLS[i]) {
                case "sand" -> Material.SAND;
                case "gravel" -> Material.GRAVEL;
                default -> Material.COBBLESTONE;
            });
            if (WALLS[i].equals("watered")) {
                this.fill(x - 2, TOP, z1, x - 2, TOP, z2, HARD);
                for (int z = z1; z <= z2; ++z) this.set(x - 1, TOP, z, Material.WATER);
            }
        }
    }

    // ---- running

    private void startRun() {
        for (final Entity entity : this.world.getEntities()) if (!(entity instanceof Player)) entity.remove();
        this.fill(-8, FLOOR, -14, END_X, FLOOR, this.width() + 14, HARD);
        for (int i = 0; i < this.barrels; ++i) this.buildBarrel(i);
        this.buildWalls();
        this.plugin.say("run " + this.run + (this.run == 0 ? " (warm-up)" : "") + ": built, the water needs 20 seconds to run down the walls");
        this.later(400, () -> {
            Arrays.fill(this.broken, 0);
            Arrays.fill(this.shotAt, null);
            this.exploded = this.atWalls = this.cannonHits = this.sandFired = this.sandLanded = this.sandThrown = this.mostTnt = 0;
            this.slowest = 0;
            this.counting = true;
            final long cpu = this.lastCpu = this.cpu(), time = System.nanoTime();
            final int ticks = this.volleys * VOLLEY_TICKS + TAIL_TICKS;
            for (int v = 0; v < this.volleys; ++v) {
                final int volley = v;
                this.later(1 + v * VOLLEY_TICKS, () -> this.fire(volley));
            }
            this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, task -> {
                final long now = this.cpu();
                this.slowest = Math.max(this.slowest, now - this.lastCpu);
                this.lastCpu = now;
                if (!this.counting) task.cancel();
            }, 1L, 1L);
            this.later(ticks, () -> this.finishRun(cpu, time, ticks));
        });
    }

    private void powerCharge(final Material type) {
        for (int i = 0; i < this.barrels; ++i) {
            final int y = y(i), z = z(i);
            this.set(-2, y + 2, z, type); // the dust for both side rows
            for (int x = 1; x <= CHARGES; ++x) this.set(x, y + 3, z, type);
        }
    }

    private void powerShot(final Material type) {
        for (int i = 0; i < this.barrels; ++i) shot(i, (x, y, z, facing) -> this.set(x - facing.getModX(), y, z - facing.getModZ(), type));
    }

    private void fire(final int volley) {
        this.volleyStart = Bukkit.getCurrentTick();
        this.flight = FLIGHT + Math.min(volley / 3, 10); // later volleys have further to go
        // The charge is dispensed after the whole shot. TNT ticks oldest first: with an older charge in front of it, the
        // shot would move out of range before the rest of the charge explodes.
        for (int pulse = 0; pulse < CHARGE_PULSES; ++pulse) {
            this.later(CHARGE_START + pulse * PULSE_GAP, () -> this.powerCharge(Material.REDSTONE_BLOCK));
            this.later(CHARGE_START + pulse * PULSE_GAP + 2, () -> this.powerCharge(Material.AIR));
        }
        for (int pulse = 0; pulse < SHOT_PULSES; ++pulse) {
            this.later(pulse * PULSE_GAP, () -> this.powerShot(Material.REDSTONE_BLOCK));
            this.later(pulse * PULSE_GAP + 2, () -> this.powerShot(Material.AIR));
        }
        for (int t = LAUNCH; t <= LAUNCH + 3; ++t) this.later(t, this::watchShots);
        this.later(LAUNCH + this.flight + 1, () -> {
            this.removeThrownSand();
            if (volley % 2 == 1) this.shootSand();
        });
    }

    /** Remembers where each shot is and how fast it goes right after it left. */
    private void watchShots() {
        if (this.misfires < 4 && Bukkit.getCurrentTick() - this.launchTick == 2) {
            for (final TNTPrimed shot : this.world.getEntitiesByClass(TNTPrimed.class)) {
                final Location at = shot.getLocation();
                if (at.getX() > 12 || this.misfires++ >= 4) continue;
                final StringBuilder charge = new StringBuilder();
                for (final Location c : this.chargeAt) if (Math.abs(c.getZ() - at.getZ()) < 2 && Math.abs(c.getY() - at.getY()) < 3) charge.append(String.format(Locale.ROOT, " (%.2f %.2f %.2f)", c.getX(), c.getY(), c.getZ()));
                final StringBuilder blocks = new StringBuilder();
                for (int x = 0; x <= 10; ++x) blocks.append(' ').append(this.world.getBlockAt(x, at.getBlockY(), at.getBlockZ()).getType());
                this.plugin.getLogger().info(String.format(Locale.ROOT, "misfire: shot at (%.2f %.4f %.2f), fuse %d, age %d, speed %s | row:%s | charge exploded at:%s", at.getX(), at.getY(), at.getZ(), shot.getFuseTicks(), shot.getTicksLived(), shot.getVelocity(), blocks, charge));
            }
        }
        int tnt = 0;
        for (final TNTPrimed shot : this.world.getEntitiesByClass(TNTPrimed.class)) {
            ++tnt;
            final Vector speed = shot.getVelocity();
            final Location at = shot.getLocation();
            if (speed.getX() < 2 || at.getX() < 12) continue; // only once it is out of the barrel, sand in there would jam it
            for (int i = 0; i < this.barrels; ++i) {
                if (this.shotAt[i] != null || Math.abs(at.getZ() - z(i) - 0.5) > 1 || Math.abs(at.getY() - y(i) - 1) > 1.5) continue;
                this.shotAt[i] = at;
                this.shotSpeed[i] = speed;
                if (i == 0) this.plugin.getLogger().info("shot leaves at " + at.toVector() + " with " + speed);
                break;
            }
        }
        this.mostTnt = Math.max(this.mostTnt, tnt);
    }

    /**
     * Sand and gravel that is still falling when a volley explodes is thrown over a hundred blocks, also back into the
     * barrels, where it blocks the next shot. Takes out what was thrown, right after the explosion.
     */
    private void removeThrownSand() {
        for (final FallingBlock block : this.world.getEntitiesByClass(FallingBlock.class)) {
            final Vector speed = block.getVelocity();
            if (Math.abs(speed.getX()) < 1 && Math.abs(speed.getZ()) < 1 && speed.getY() < 1) continue;
            block.remove();
            ++this.sandThrown;
        }
    }

    /** One sand per block of height, so the levels together make a column as high as the wall. */
    private void shootSand() {
        for (int i = 0; i < this.barrels; ++i) {
            if (this.shotAt[i] == null) continue;
            final Vector speed = this.shotSpeed[i];
            for (int up = 0; up < LEVEL_HEIGHT; ++up) {
                this.world.spawn(this.shotAt[i].clone().add(0, up, 0), FallingBlock.class, sand -> {
                    sand.setBlockData(Material.SAND.createBlockData());
                    sand.setVelocity(speed);
                });
                ++this.sandFired;
            }
        }
    }

    /** How much of a wall is gone in front of the cannons, over its whole height. */
    private int destroyed(final int wall) {
        final int x = WALL_X + wall * WALL_GAP;
        int open = 0, all = 0;
        for (int cannon = 0; cannon < this.cannons; ++cannon) {
            final int z1 = z(cannon * BARRELS) - 2, z2 = z1 + (COLUMNS - 1) * SPACING + 4;
            for (int z = z1; z <= z2; ++z) for (int y = FLOOR + 1; y <= TOP; ++y) {
                ++all;
                if (this.world.getBlockAt(x, y, z).isPassable()) ++open;
            }
        }
        return Math.round(100.0F * open / all);
    }

    private void finishRun(final long cpu, final long time, final int ticks) {
        final double used = (this.cpu() - cpu) / 1.0E6, tps = ticks / ((System.nanoTime() - time) / 1.0E9);
        this.counting = false;
        int left = 0;
        for (final Entity entity : this.world.getEntities()) if (entity instanceof TNTPrimed) ++left;
        final int[] lost = {0};
        final DispenserAction check = (x, y, z, facing) -> {
            if (this.world.getBlockAt(x, y, z).getType() != Material.DISPENSER) ++lost[0];
        };
        for (int i = 0; i < this.barrels; ++i) {
            charge(i, check);
            shot(i, check);
        }
        final StringBuilder walls = new StringBuilder("walls destroyed:");
        for (int w = 0; w < WALLS.length; ++w) walls.append(String.format(Locale.ROOT, "%s %d %s %d%% (%d blocks)", w == 0 ? "" : ",", w + 1, WALLS[w], this.destroyed(w), this.broken[w]));
        final String cost = String.format(Locale.ROOT, "run %d%s: cpu/tick %.2f ms, slowest tick %.0f ms, total %.0f ms, %.4f ms per TNT, tps %.2f", this.run, this.run == 0 ? " (warm-up)" : "", used / ticks, this.slowest / 1.0E6, used, used / Math.max(1, this.exploded), tps);
        final String shots = String.format(Locale.ROOT, "tnt fired %d, exploded %d, at the walls %d of %d, left %d, most entities %d | sand fired %d, landed %d, thrown away %d | cannon hits %d, dispensers lost %d",
            this.barrels * this.volleys * (SHOT_TNT + CHARGE_TNT), this.exploded, this.atWalls, this.barrels * this.volleys * SHOT_TNT, left, this.mostTnt, this.sandFired, this.sandLanded, this.sandThrown, this.cannonHits, lost[0]);
        this.plugin.say(cost);
        this.plugin.say(shots);
        this.plugin.say(walls.toString());
        try {
            this.plugin.getDataFolder().mkdirs();
            Files.writeString(new File(this.plugin.getDataFolder(), "results.txt").toPath(), new java.util.Date() + " | " + Bukkit.getVersion() + " | raid " + this.cannons + "x" + this.volleys + " | " + cost + " | " + shots + " | " + walls + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (final java.io.IOException ex) {
            this.plugin.say("could not write results.txt: " + ex);
        }
        if (++this.run < this.runs) {
            this.later(40, this::startRun);
        } else {
            HandlerList.unregisterAll(this);
            this.plugin.raidDone();
        }
    }

    // ---- events

    /** Faction servers remove the random sideways nudge of new TNT. Done here so every jar fires the same shots. */
    @EventHandler
    public void onSpawn(final EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof TNTPrimed tnt) || tnt.getWorld() != this.world) return;
        tnt.setVelocity(new Vector(0, 0, 0)); // and no hop either, the shot has to lie still before the next launch
        // TNT that explodes a few ticks earlier would blow the rest of the same shot away
        final boolean shot = tnt.getLocation().getX() > 8;
        tnt.setFuseTicks(Math.max(1, this.volleyStart + LAUNCH + (shot ? this.flight : 0) - Bukkit.getCurrentTick()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLand(final EntityChangeBlockEvent event) {
        if (this.counting && event.getEntity() instanceof FallingBlock && event.getTo() == Material.SAND && event.getBlock().getWorld() == this.world) ++this.sandLanded;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplode(final EntityExplodeEvent event) {
        if (!this.counting || event.getLocation().getWorld() != this.world) return;
        ++this.exploded;
        if (event.getLocation().getX() > WALL_X - 4) ++this.atWalls;
        if (this.misfires < 4 && event.getLocation().getX() < 12) {
            if (this.launchTick != Bukkit.getCurrentTick()) this.chargeAt.clear();
            this.launchTick = Bukkit.getCurrentTick();
            this.chargeAt.add(event.getLocation());
        }
        if (event.getLocation().getX() < 30 && !event.blockList().isEmpty() && this.cannonHits < 60) {
            final Location at = event.getLocation();
            this.plugin.getLogger().info(String.format(Locale.ROOT, "cannon hit at (%.2f %.2f %.2f) in %s, speed %s, tick %d of the volley: %s", at.getX(), at.getY(), at.getZ(), at.getBlock().getType(),
                event.getEntity().getVelocity(), Bukkit.getCurrentTick() - this.volleyStart, event.blockList().getFirst()));
        }
        for (final Block block : event.blockList()) {
            final int x = block.getX() - WALL_X;
            if (x < -20) ++this.cannonHits;
            else if (x >= 0 && x % WALL_GAP < WALL_THICK && x / WALL_GAP < WALLS.length) ++this.broken[x / WALL_GAP];
        }
    }
}
