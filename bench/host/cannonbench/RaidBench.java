import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * A faction raid: spaced out cannons near build height, each shooting about 1,000 TNT plus sand per volley, at a base of
 * twelve separate walls far away: cobblestone, watered, sand, gravel and lava/water regen walls.
 * /cannonbench raid [cannons=10] [volleys=8] [runs=3]
 *
 * One cannon is five barrels. Each barrel (it fires towards +x):
 *   - x 1..6: 18 charge dispensers that fire three times (54 TNT of charge) around a water channel (the water keeps the charge from breaking the cannon)
 *   - x 8: the shot column. Dispensers on three sides fire three times; the shots stack up on a carpet, whose height is
 *     exactly the center of the charge explosions, so they leave flat
 *   - a stack of sand joins the shot when it leaves. On the far side it lands around the TNT, which then also does damage in water
 *
 * What the plugin does instead of redstone: it powers the towers and the upper charge row, it shortens the fuse of
 * later pulses so that a whole charge, and a whole shot, explodes in one tick, and it adds the sand at the moment the shot leaves. TNT, sand, water, lava, dispensers and explosions are the server's own.
 */
final class RaidBench implements Listener {

    private static final int Y = 280, FLOOR = Y - 4, TOP = 319;
    private static final int BARRELS = 5, SPACING = 6, CANNON_GAP = 20, CHARGES = 6;
    private static final int TOWER_TOP = 24, PULSES = 3, PULSE_START = 24, PULSE_GAP = 5, LAUNCH = 84, SAND = 14;
    private static final int TOWER_SHOTS = 4 + 3 * (TOWER_TOP - 3), CHARGE_PULSES = 3, BARREL_TNT = CHARGE_PULSES * CHARGES * 3 + PULSES * TOWER_SHOTS;
    private static final int WALL_X = 120, WALL_GAP = 7, WALL_THICK = 4, VOLLEY_TICKS = 120, TAIL_TICKS = 140;
    private static final String[] WALLS = {"cobble", "watered", "sand", "regen", "cobble", "gravel", "watered", "sand", "regen", "cobble", "watered", "gravel"};
    private static final int END_X = WALL_X + WALLS.length * WALL_GAP;
    private static final Material HARD = Material.CRYING_OBSIDIAN; // plain obsidian is breakable on some faction jars

    private final CannonBench plugin;
    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private final int barrels, volleys, runs;
    private final World world;
    private final boolean[] sandSent;
    private final int[] broken = new int[WALLS.length];
    private int run, pulse, chargePulse, exploded, atWalls, cannonHits, sandFired, sandLanded, mostTnt;
    private long slowest, lastCpu;
    private boolean counting;

    RaidBench(final CannonBench plugin, final int cannons, final int volleys, final int runs) {
        this.plugin = plugin;
        this.barrels = cannons * BARRELS;
        this.volleys = Math.min(20, volleys);
        this.runs = runs;
        this.sandSent = new boolean[this.barrels];
        World raid = Bukkit.getWorld("cannonraid");
        if (raid == null) {
            raid = new WorldCreator("cannonraid").generator(new ChunkGenerator() {}).generateStructures(false).createWorld();
            raid.setAutoSave(false);
        }
        this.world = raid;
        for (int x = -2; x <= (END_X + 32) >> 4; ++x) for (int z = -2; z <= (this.width() + 32) >> 4; ++z) raid.addPluginChunkTicket(x, z, plugin);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.say(cannons + " cannons, " + BARRELS * PULSES * TOWER_SHOTS + " TNT + " + BARRELS * SAND + " sand per shot each, " + this.volleys + " volleys per run, " + runs + " runs (the first is a warm-up)");
        for (final Player player : Bukkit.getOnlinePlayers()) {
            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(new Location(raid, 55, Y + 30, this.width() / 2.0, -90, 20));
        }
        this.later(20, this::startRun);
    }

    World world() {
        return this.world;
    }

    private static int z(final int barrel) {
        return barrel * SPACING + barrel / BARRELS * CANNON_GAP;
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
        ((Dispenser) block.getState(false)).getInventory().setItem(0, new ItemStack(Material.TNT, 64));
    }

    private interface DispenserAction {
        void at(int x, int y, int z, BlockFace facing);
    }

    /** Top down on purpose: a dispenser is also powered through the block above it, so cutting power bottom up leaves it triggered. */
    private static void tower(final int z, final DispenserAction action) {
        for (int y = Y + TOWER_TOP; y >= Y + 2; --y) {
            action.at(8, y, z - 1, BlockFace.SOUTH);
            action.at(8, y, z + 1, BlockFace.NORTH);
            if (y >= Y + 4) action.at(7, y, z, BlockFace.EAST);
        }
    }

    private static void charge(final int z, final DispenserAction action) {
        for (int x = 1; x <= CHARGES; ++x) {
            action.at(x, Y + 2, z, BlockFace.DOWN);
            action.at(x, Y + 1, z - 1, BlockFace.SOUTH);
            action.at(x, Y + 1, z + 1, BlockFace.NORTH);
        }
    }

    private void buildBarrel(final int z) {
        this.fill(-2, Y, z - 2, 10, Y + TOWER_TOP + 1, z + 2, Material.AIR);
        this.fill(-2, Y, z - 2, 8, Y, z + 2, HARD);
        this.fill(-2, Y + 1, z - 2, -1, Y + 1, z + 2, HARD);
        for (final int x : new int[] {0, 7, 8}) {
            this.set(x, Y + 1, z - 1, HARD);
            this.set(x, Y + 1, z + 1, HARD);
        }
        this.set(8, Y + 1, z, Material.GRAY_CARPET); // the water ends one block before this
        charge(z, this::dispenser);
        for (int x = 0; x <= CHARGES; ++x) {
            this.set(x, Y + 2, z - 1, Material.REDSTONE_WIRE);
            this.set(x, Y + 2, z + 1, Material.REDSTONE_WIRE);
        }
        for (int dz = -1; dz <= 1; ++dz) this.set(-1, Y + 2, z + dz, Material.REDSTONE_WIRE);
        tower(z, this::dispenser);
        this.set(0, Y + 1, z, Material.WATER);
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
        for (int i = 0; i < this.barrels; ++i) this.buildBarrel(z(i));
        this.buildWalls();
        this.plugin.say("run " + this.run + ": built, the water needs 15 seconds to run down the walls");
        this.later(300, () -> {
            Arrays.fill(this.broken, 0);
            this.exploded = this.atWalls = this.cannonHits = this.sandFired = this.sandLanded = this.mostTnt = 0;
            this.slowest = 0;
            this.counting = true;
            final long cpu = this.lastCpu = this.cpu(), time = System.nanoTime();
            final int ticks = this.volleys * VOLLEY_TICKS + TAIL_TICKS;
            for (int v = 0; v < this.volleys; ++v) this.later(1 + v * VOLLEY_TICKS, this::fire);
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
            final int z = z(i);
            this.set(-2, Y + 2, z, type); // the dust for both side rows
            for (int x = 1; x <= CHARGES; ++x) this.set(x, Y + 3, z, type);
        }
    }

    private void powerTowers(final Material type) {
        for (int i = 0; i < this.barrels; ++i) tower(z(i), (x, y, z, facing) -> this.set(x - facing.getModX(), y, z - facing.getModZ(), type));
    }

    private void fire() {
        Arrays.fill(this.sandSent, false);
        for (int pulse = 0; pulse < CHARGE_PULSES; ++pulse) {
            final int number = pulse;
            this.later(pulse * PULSE_GAP, () -> {
                this.chargePulse = number;
                this.powerCharge(Material.REDSTONE_BLOCK);
            });
            this.later(pulse * PULSE_GAP + 2, () -> this.powerCharge(Material.AIR));
        }
        for (int pulse = 0; pulse < PULSES; ++pulse) {
            final int number = pulse;
            this.later(PULSE_START + pulse * PULSE_GAP, () -> {
                this.pulse = number;
                this.powerTowers(Material.REDSTONE_BLOCK);
            });
            this.later(PULSE_START + pulse * PULSE_GAP + 2, () -> this.powerTowers(Material.AIR));
        }
        for (int t = LAUNCH - 3; t <= LAUNCH + 4; ++t) this.later(t, this::addSand);
    }

    /** Gives every shot that just left its barrel a stack of sand with the same position and speed. */
    private void addSand() {
        int tnt = 0;
        final List<TNTPrimed> shots = new ArrayList<>(this.world.getEntitiesByClass(TNTPrimed.class));
        for (final TNTPrimed shot : shots) {
            ++tnt;
            final Vector speed = shot.getVelocity();
            final Location at = shot.getLocation();
            if (speed.getX() < 2) continue;
            for (int i = 0; i < this.barrels; ++i) {
                if (this.sandSent[i] || Math.abs(at.getZ() - z(i) - 0.5) > 1) continue;
                this.sandSent[i] = true;
                if (i == 0) this.plugin.getLogger().info("shot leaves at " + at.toVector() + " with " + speed);
                for (int s = 0; s < SAND; ++s) {
                    this.world.spawn(at.clone().add(0, s, 0), FallingBlock.class, sand -> {
                        sand.setBlockData(Material.SAND.createBlockData());
                        sand.setVelocity(speed);
                    });
                    ++this.sandFired;
                }
            }
        }
        this.mostTnt = Math.max(this.mostTnt, tnt);
    }

    private void finishRun(final long cpu, final long time, final int ticks) {
        final double used = (this.cpu() - cpu) / 1.0E6, tps = ticks / ((System.nanoTime() - time) / 1.0E9);
        this.counting = false;
        int left = 0;
        for (final Entity entity : this.world.getEntities()) if (entity instanceof TNTPrimed) ++left;
        final int[] lost = {0}, through = new int[WALLS.length];
        for (int i = 0; i < this.barrels; ++i) {
            final DispenserAction check = (x, y, z, facing) -> {
                if (this.world.getBlockAt(x, y, z).getType() != Material.DISPENSER) ++lost[0];
            };
            charge(z(i), check);
            tower(z(i), check);
            for (int w = 0; w < WALLS.length; ++w) if (this.world.getBlockAt(WALL_X + w * WALL_GAP, Y + 1, z(i)).isPassable()) ++through[w];
        }
        final StringBuilder walls = new StringBuilder();
        for (int w = 0; w < WALLS.length; ++w) walls.append(String.format(Locale.ROOT, "%s%d %s: %d broken, %d of %d barrels through", w == 0 ? "" : " | ", w + 1, WALLS[w], this.broken[w], through[w], this.barrels));
        final String cost = String.format(Locale.ROOT, "run %d%s: cpu/tick %.2f ms, slowest tick %.0f ms, total %.0f ms, %.4f ms per TNT, tps %.2f", this.run, this.run == 0 ? " (warm-up)" : "", used / ticks, this.slowest / 1.0E6, used, used / Math.max(1, this.exploded), tps);
        final String shots = String.format(Locale.ROOT, "tnt fired %d, exploded %d, at the walls %d of %d, left %d, most entities %d | sand fired %d, landed %d | cannon hits %d, dispensers lost %d",
            this.barrels * this.volleys * BARREL_TNT, this.exploded, this.atWalls, this.barrels * this.volleys * PULSES * TOWER_SHOTS, left, this.mostTnt, this.sandFired, this.sandLanded, this.cannonHits, lost[0]);
        this.plugin.say(cost);
        this.plugin.say(shots);
        this.plugin.say(walls.toString());
        try {
            this.plugin.getDataFolder().mkdirs();
            Files.writeString(new File(this.plugin.getDataFolder(), "results.txt").toPath(), new java.util.Date() + " | " + Bukkit.getVersion() + " | raid " + this.barrels / BARRELS + "x" + this.volleys + " | " + cost + " | " + shots + " | " + walls + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (final java.io.IOException ex) {
            this.plugin.say("could not write results.txt: " + ex);
        }
        if (++this.run < this.runs) {
            this.later(40, this::startRun);
        } else {
            org.bukkit.event.HandlerList.unregisterAll(this);
            this.plugin.raidDone();
        }
    }

    // ---- events

    /** Faction servers remove the random sideways nudge of new TNT. Done here so every jar fires the same shots. */
    @EventHandler
    public void onSpawn(final EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof TNTPrimed tnt) || tnt.getWorld() != this.world) return;
        tnt.setVelocity(new Vector(0, tnt.getVelocity().getY(), 0));
        // TNT that explodes a few ticks earlier would blow the rest of the same shot away
        tnt.setFuseTicks(80 - (tnt.getLocation().getX() > 8 ? this.pulse : this.chargePulse) * PULSE_GAP);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLand(final EntityChangeBlockEvent event) {
        if (this.counting && event.getEntity() instanceof FallingBlock && event.getTo() == Material.SAND && event.getBlock().getWorld() == this.world) ++this.sandLanded;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplode(final EntityExplodeEvent event) {
        if (!this.counting || event.getLocation().getWorld() != this.world) return;
        ++this.exploded;
        final double at = event.getLocation().getX();
        if (at > WALL_X - 4) ++this.atWalls;
        for (final Block block : event.blockList()) {
            final int x = block.getX() - WALL_X;
            if (x < -20) ++this.cannonHits;
            else if (x >= 0 && x % WALL_GAP < WALL_THICK && x / WALL_GAP < WALLS.length) ++this.broken[x / WALL_GAP];
        }
    }
}
