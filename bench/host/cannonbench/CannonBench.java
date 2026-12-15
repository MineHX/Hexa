import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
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
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Repeater;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Builds a battery of dispenser cannons in an empty world and fires them at a cobblestone wall. Everything that fires is
 * vanilla: redstone dust, repeaters, dispensers, flowing water and TNT. The plugin only powers the input and measures.
 *
 * One cannon, side view (it fires to the right, +x):
 *
 *   y=3                                        [shot dispenser, facing down]
 *   y=2   dust on both dispenser rows            (shot TNT lands here)
 *   y=1   water source ~~~ charge dispensers ~~~ [slab]                        ->          wall
 *   x=    0              1 .. 6                  8                                         WALL_X
 */
public final class CannonBench extends JavaPlugin implements Listener {

    private static final int Y = 100, SPACING = 6, CHARGES = 6, WALL_X = 64, WALL_DEPTH = 8, FLOOR = Y - 12, TOP = Y + 45;
    private static final int SALVO_TICKS = 60, TAIL_TICKS = 140;

    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private World world;
    private int cannons, salvos, runs, run;
    private boolean busy, counting;
    private int explosions, wallExplosions, cannonHits;
    private CommandSender out;

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (this.busy) {
            sender.sendMessage("[cannonbench] already running");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("load")) {
            this.big = false;
            return this.loadCannon(sender, args);
        }
        this.big = args.length > 0 && args[0].equalsIgnoreCase("1k");
        if (this.big) {
            this.cannons = (args.length > 1 ? Integer.parseInt(args[1]) : 10) * BARRELS;
            this.salvos = Math.min(20, args.length > 2 ? Integer.parseInt(args[2]) : 5);
            this.runs = args.length > 3 ? Integer.parseInt(args[3]) : 3;
            this.out = sender;
            this.busy = true;
            this.run = 0;
            this.setup();
            this.liftTntLimit();
            this.watch(new Location(this.world, -25, Y + 45, this.width() / 2.0, -90, 25));
            this.say(this.cannons / BARRELS + " cannons shooting " + BARRELS * PULSES * TOWER_SHOTS + " TNT each, " + this.salvos + " volleys per run, " + this.runs + " runs (the first is a warm-up)");
            this.later(60, this::startRun);
            return true;
        }
        this.runs = args.length > 0 ? Integer.parseInt(args[0]) : 4;
        this.cannons = args.length > 1 ? Integer.parseInt(args[1]) : 12;
        this.salvos = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        this.out = sender;
        this.busy = true;
        this.run = 0;
        this.setup();
        this.watch(new Location(this.world, 25, Y + 25, -20, -25, 35));
        this.say(this.cannons + " cannons, " + this.salvos + " salvos per run, " + this.runs + " runs (the first is a warm-up)");
        this.getServer().getScheduler().runTaskLater(this, this::startRun, 60L);
        return true;
    }

    private void say(final String message) {
        this.getLogger().info(message);
        for (final Player player : Bukkit.getOnlinePlayers()) player.sendMessage("[cannonbench] " + message);
    }

    private void watch(final Location where) {
        for (final Player player : Bukkit.getOnlinePlayers()) {
            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(where);
        }
    }

    // ---- player-built cannons: /cannonbench load <name> [shots] [ticks between shots] [vanilla|eigencraft|alternate_current]
    // Reads plugins/CannonBench/cannons/<name>.cannon.gz, fills every dispenser with TNT and presses the cannon's own button.

    private static final int BASE_X = 0, BASE_Y = 60, BASE_Z = 0, LENGTH = 160;

    private boolean loadCannon(final CommandSender sender, final String[] args) {
        final String name = args[1];
        final int shots = args.length > 2 ? Integer.parseInt(args[2]) : 3, gap = args.length > 3 ? Integer.parseInt(args[3]) : 100;
        final List<String> lines;
        try (java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(
            new java.io.FileInputStream(new File(this.getDataFolder(), "cannons/" + name + ".cannon.gz")))))) {
            lines = in.lines().toList();
        } catch (final java.io.IOException ex) {
            sender.sendMessage("[cannonbench] can't read that cannon: " + ex);
            return true;
        }
        this.out = sender;
        this.busy = true;
        final String worldName = "cannon_" + name;
        this.world = Bukkit.getWorld(worldName);
        if (this.world == null) {
            this.world = new WorldCreator(worldName).generator(new ChunkGenerator() {}).generateStructures(false).createWorld();
            this.world.setAutoSave(false);
        }
        this.liftTntLimit();
        this.spawned.clear();
        if (args.length > 4) this.redstone(args[4]);
        final String[] head = lines.getFirst().split(" ");
        final int sx = Integer.parseInt(head[0]), sy = Integer.parseInt(head[1]), sz = Integer.parseInt(head[2]), palette = Integer.parseInt(head[3]);
        for (int x = -(LENGTH >> 4); x <= (sx + LENGTH) >> 4; ++x) for (int z = -3; z <= (sz + 48) >> 4; ++z) this.world.addPluginChunkTicket(x, z, this);
        for (final Entity entity : this.world.getEntities()) if (!(entity instanceof Player)) entity.remove(); // leftovers of the last shot
        this.fill(-LENGTH, BASE_Y - 1, -32, sx + LENGTH, BASE_Y - 1, sz + 32, Material.OBSIDIAN);
        this.fill(0, BASE_Y, 0, sx, BASE_Y + sy, sz, Material.AIR);
        final BlockData[] data = new BlockData[palette];
        for (int i = 0; i < palette; ++i) {
            final String text = lines.get(1 + i);
            try {
                data[i] = Bukkit.createBlockData(text);
            } catch (final IllegalArgumentException ex) {
                this.say("unknown block " + text + ", using its default state");
                data[i] = Bukkit.createBlockData(text.replaceAll("\\[.*", ""));
            }
        }
        final List<Block> placed = new ArrayList<>(), dispensers = new ArrayList<>(), buttons = new ArrayList<>(), sandbots = new ArrayList<>();
        for (int i = 1 + palette; i < lines.size(); ++i) {
            final String[] b = lines.get(i).split(" ");
            final Block block = this.world.getBlockAt(BASE_X + Integer.parseInt(b[0]), BASE_Y + Integer.parseInt(b[1]), BASE_Z + Integer.parseInt(b[2]));
            block.setBlockData(data[Integer.parseInt(b[3])], false);
            if (block.getType() == Material.DISPENSER) dispensers.add(block);
            if (block.getType().name().endsWith("_BUTTON")) buttons.add(block);
            if (block.getType() == Material.RED_SANDSTONE) sandbots.add(block.getRelative(BlockFace.DOWN)); // marks where factions servers put sandbots
            if (block.getType() == Material.OBSIDIAN || block.getType() == Material.DISPENSER) placed.add(block);
        }
        for (final Block block : dispensers) {
            if (block.getState(false) instanceof Dispenser dispenser) for (int slot = 0; slot < 9; ++slot) dispenser.getInventory().setItem(slot, new ItemStack(Material.TNT, 64));
        }
        this.say(name + ": " + dispensers.size() + " dispensers loaded, " + buttons.size() + " button, " + sandbots.size() + " sandbots");
        this.getServer().getScheduler().runTaskTimer(this, task -> {
            if (!this.busy) task.cancel();
            else for (final Block block : sandbots) if (block.isEmpty()) block.setType(Material.SAND, true);
        }, 1L, 2L);
        this.watch(new Location(this.world, sx / 2.0, BASE_Y + 50, sz + 55, 180, 25));
        this.explosions = this.wallExplosions = this.cannonHits = 0;
        this.counting = true;
        final int ticks = 60 + shots * gap + 160;
        final int[] tick = {0};
        final long[] cpu = new long[2];
        final int[] seen = {0};
        this.later(400, () -> { // the sand columns fill up first
            cpu[0] = this.cpu();
            for (int s = 0; s < shots; ++s) this.later(60 + s * gap, () -> buttons.stream().filter(b -> b.getType().name().endsWith("_BUTTON")).forEach(this::press));
            this.getServer().getScheduler().runTaskTimer(this, task -> {
                int alive = 0, falling = 0; // TNT and falling sand right now
                double speed = 0, farX = 0, farZ = 0, farY = 0;
                for (final Entity entity : this.world.getEntities()) {
                    if (entity instanceof org.bukkit.entity.FallingBlock) ++falling;
                    if (!(entity instanceof TNTPrimed)) continue;
                    ++alive;
                    speed = Math.max(speed, entity.getVelocity().length());
                    final Location at = entity.getLocation();
                    if (Math.hypot(at.getX(), at.getZ()) > Math.hypot(farX, farZ)) { farX = at.getX(); farY = at.getY(); farZ = at.getZ(); }
                }
                seen[0] = Math.max(seen[0], alive);
                if (alive > 0 && tick[0] % 4 == 0) this.getLogger().info(String.format(Locale.ROOT, "t%d tnt=%d sand=%d fastest=%.1f farthest=(%.0f %.0f %.0f) exploded=%d", tick[0], alive, falling, speed, farX, farY, farZ, this.explosions));
                if (tick[0] % 50 == 0) this.oldest();
                if (++tick[0] < ticks) return;
                task.cancel();
                final long lost = placed.stream().filter(b -> b.getType() != Material.OBSIDIAN && b.getType() != Material.DISPENSER).count();
                this.say(String.format(Locale.ROOT, "%s: %d shots, %.2f ms cpu/tick, most TNT at once %d, exploded %d (outside the cannon %d), cannon blocks lost %d",
                    name, shots, (this.cpu() - cpu[0]) / 1.0E6 / ticks, seen[0], this.explosions, this.wallExplosions, lost));
                this.say("DONE");
                this.counting = false;
                this.busy = false;
            }, 0L, 1L);
        });
        return true;
    }

    /** Factions servers remove the random sideways nudge of new TNT; player-built cannons are designed for that. Same on every jar tested. */
    @EventHandler
    public void onTntSpawn(final org.bukkit.event.entity.EntitySpawnEvent event) {
        if (event.getEntity() instanceof TNTPrimed tnt && (tnt.getWorld().getName().startsWith("cannon_") || tnt.getWorld().getName().equals("cannon1k"))) {
            if (!this.big) this.spawned.put(tnt.getUniqueId(), Bukkit.getCurrentTick());
            tnt.setVelocity(new org.bukkit.util.Vector(0, tnt.getVelocity().getY(), 0));
        }
    }

    /** Logs TNT that outlived its 80 tick fuse: it can only exist if something stopped it from ticking. */
    private void oldest() {
        int stuck = 0;
        for (final TNTPrimed tnt : this.world.getEntitiesByClass(TNTPrimed.class)) {
            if (Bukkit.getCurrentTick() - this.spawned.getOrDefault(tnt.getUniqueId(), Bukkit.getCurrentTick()) <= 85) continue;
            if (++stuck > 3) continue;
            final Location at = tnt.getLocation();
            this.getLogger().info(String.format(Locale.ROOT, "stuck tnt: fuse %d, lived %d, at (%.2f %.2f %.2f), ticking %b", tnt.getFuseTicks(), tnt.getTicksLived(), at.getX(), at.getY() - BASE_Y, at.getZ(), tnt.isTicking()));
        }
        if (stuck > 0) this.getLogger().info("stuck tnt in total: " + stuck);
    }

    private final java.util.Map<java.util.UUID, Integer> spawned = new java.util.HashMap<>();

    /** Spigot only ticks 100 TNT per world and tick by default, which stalls any large cannon. Lifts that for this world, without touching spigot.yml. */
    private void liftTntLimit() {
        try {
            final Object level = this.world.getClass().getMethod("getHandle").invoke(this.world);
            final Object config = level.getClass().getField("spigotConfig").get(level);
            final java.lang.reflect.Field field = config.getClass().getField("maxTntTicksPerTick");
            final Object before = field.get(config);
            field.setInt(config, 0);
            this.say("TNT ticked per tick: was limited to " + before + ", now unlimited");
        } catch (final ReflectiveOperationException ex) {
            this.say("could not lift the TNT limit: " + ex);
        }
    }

    /** Switches this world's redstone engine (Paper's misc.redstone-implementation) without touching the config file. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void redstone(final String engine) {
        try {
            final Object level = this.world.getClass().getMethod("getHandle").invoke(this.world);
            final Object misc = level.getClass().getMethod("paperConfig").invoke(level);
            final Object section = misc.getClass().getField("misc").get(misc);
            final java.lang.reflect.Field field = section.getClass().getField("redstoneImplementation");
            field.set(section, Enum.valueOf((Class) field.getType(), engine.toUpperCase(Locale.ROOT)));
            this.say("redstone engine: " + field.get(section));
        } catch (final ReflectiveOperationException | IllegalArgumentException ex) {
            this.say("could not switch the redstone engine: " + ex);
        }
    }

    /** Presses a button the way a player does. The API has no call for it, so this goes through the server's own method. */
    private void press(final Block block) {
        try {
            final Object level = block.getWorld().getClass().getMethod("getHandle").invoke(block.getWorld());
            final Class<?> posClass = Class.forName("net.minecraft.core.BlockPos");
            final Object pos = posClass.getConstructor(int.class, int.class, int.class).newInstance(block.getX(), block.getY(), block.getZ());
            final Object state = level.getClass().getMethod("getBlockState", posClass).invoke(level, pos);
            final Object button = state.getClass().getMethod("getBlock").invoke(state);
            button.getClass().getMethod("press", Class.forName("net.minecraft.world.level.block.state.BlockState"), Class.forName("net.minecraft.world.level.Level"), posClass, Class.forName("net.minecraft.world.entity.player.Player")).invoke(button, state, level, pos, null);
        } catch (final ReflectiveOperationException ex) {
            this.say("could not press the button: " + ex);
        }
    }

    // ---- the 1k cannon: /cannonbench 1k [cannons=10] [volleys=5] [runs=3]
    // Five barrels side by side. Each barrel has the water charge of the small cannon, and a tower of dispensers on three
    // sides of the shot column that fires three times while the charge burns down. The shots fall onto the slab, stack up
    // and leave together. The plugin powers the towers directly: redstone can't climb that high without adding delay.

    private static final int BARRELS = 5, PULSES = 3, TOWER_TOP = 24, TOWER_SHOTS = 4 + 3 * (TOWER_TOP - 3);
    private static final int PULSE_START = 24, PULSE_GAP = 5, VOLLEY_TICKS = 120;
    private boolean big;
    private long slowest, lastCpu;

    /** Z of a barrel; the 1k cannons have a gap between them. */
    private int z(final int barrel) {
        return barrel * SPACING + (this.big ? barrel / BARRELS * SPACING : 0);
    }

    private int width() {
        return this.z(this.cannons - 1) + SPACING;
    }

    /**
     * Runs the action for every tower dispenser of a barrel: its position and the direction it faces. From the top down,
     * because a dispenser is also powered through the block above it: cut the power bottom up and it stays triggered.
     */
    private void tower(final int z, final TowerBlock action) {
        for (int y = Y + TOWER_TOP; y >= Y + 2; --y) {
            action.at(8, y, z - 1, BlockFace.SOUTH);
            action.at(8, y, z + 1, BlockFace.NORTH);
            if (y >= Y + 4) action.at(7, y, z, BlockFace.EAST);
        }
    }

    private interface TowerBlock {
        void at(int x, int y, int z, BlockFace facing);
    }

    private void buildTower(final int z) {
        this.fill(6, Y + 3, z - 2, 8, Y + TOWER_TOP, z + 2, Material.AIR); // also removes the small cannon's delay line
        this.fill(0, Y + 3, z - 2, 5, Y + 3, z - 2, Material.AIR);
        this.tower(z, this::dispenser);
    }

    private void power(final Material type) {
        for (int i = 0; i < this.cannons; ++i) this.tower(this.z(i), (x, y, z, facing) -> this.set(x - facing.getModX(), y, z - facing.getModZ(), type));
    }

    private void fireVolley() {
        this.fire();
        for (int pulse = 0; pulse < PULSES; ++pulse) {
            this.later(PULSE_START + pulse * PULSE_GAP, () -> this.power(Material.REDSTONE_BLOCK));
            this.later(PULSE_START + pulse * PULSE_GAP + 2, () -> this.power(Material.AIR));
        }
    }

    private int shots() {
        return this.cannons * this.salvos * (this.big ? PULSES * TOWER_SHOTS : 1);
    }

    private void setup() {
        final String name = this.big ? "cannon1k" : "cannonbench";
        this.world = Bukkit.getWorld(name);
        if (this.world == null) {
            this.world = new WorldCreator(name).generator(new ChunkGenerator() {}).generateStructures(false).createWorld();
            this.world.setAutoSave(false);
        }
        for (int x = -2; x <= (WALL_X + 40) >> 4; ++x) {
            for (int z = -3; z <= (this.width() + 32) >> 4; ++z) this.world.addPluginChunkTicket(x, z, this);
        }
        this.fill(-6, FLOOR, -20, WALL_X + 20, FLOOR, this.width() + 20, Material.OBSIDIAN);
        for (int i = 0; i < this.cannons; ++i) this.buildCannon(this.z(i));
    }

    private void fill(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final Material type) {
        for (int x = x1; x <= x2; ++x) for (int y = y1; y <= y2; ++y) for (int z = z1; z <= z2; ++z) {
            final Block block = this.world.getBlockAt(x, y, z);
            if (block.getType() != type) block.setType(type, false);
        }
    }

    private void set(final int x, final int y, final int z, final BlockData data) {
        this.world.getBlockAt(x, y, z).setBlockData(data, true);
    }

    private void set(final int x, final int y, final int z, final Material type) {
        this.set(x, y, z, type.createBlockData());
    }

    private void dispenser(final int x, final int y, final int z, final BlockFace facing) {
        final Directional data = (Directional) Material.DISPENSER.createBlockData();
        data.setFacing(facing);
        this.set(x, y, z, data);
    }

    private void repeater(final int x, final int y, final int z, final BlockFace input, final int delay) {
        final Repeater data = (Repeater) Material.REPEATER.createBlockData();
        data.setFacing(input);
        data.setDelay(delay);
        this.set(x, y, z, data);
    }

    private void buildCannon(final int z) {
        this.fill(-2, Y, z - 2, 8, Y + 4, z + 2, Material.AIR);
        this.fill(-2, Y, z - 2, 8, Y, z + 2, Material.OBSIDIAN);
        // casing around the water channel
        this.fill(-2, Y + 1, z - 2, -1, Y + 1, z + 2, Material.OBSIDIAN);
        for (final int x : new int[] {0, 7, 8}) {
            this.set(x, Y + 1, z - 1, Material.OBSIDIAN);
            this.set(x, Y + 1, z + 1, Material.OBSIDIAN);
        }
        this.fill(0, Y + 1, z - 2, 8, Y + 2, z - 2, Material.OBSIDIAN);
        this.set(8, Y + 1, z, Material.SMOOTH_STONE_SLAB);
        this.set(8, Y + 2, z - 1, Material.OBSIDIAN);
        this.set(8, Y + 2, z + 1, Material.OBSIDIAN);
        // charge: two rows of dispensers with dust on top
        for (int x = 1; x <= CHARGES; ++x) {
            this.dispenser(x, Y + 1, z - 1, BlockFace.SOUTH);
            this.dispenser(x, Y + 1, z + 1, BlockFace.NORTH);
        }
        for (int x = 0; x <= CHARGES; ++x) {
            this.set(x, Y + 2, z - 1, Material.REDSTONE_WIRE);
            this.set(x, Y + 2, z + 1, Material.REDSTONE_WIRE);
        }
        for (int dz = -2; dz <= 1; ++dz) this.set(-1, Y + 2, z + dz, Material.REDSTONE_WIRE);
        // delay line to the shot dispenser: 6 x 2 + 4 game ticks
        this.dispenser(8, Y + 3, z, BlockFace.DOWN);
        this.set(0, Y + 3, z - 2, Material.REDSTONE_WIRE);
        for (int x = 1; x <= 6; ++x) this.repeater(x, Y + 3, z - 2, BlockFace.WEST, 1);
        this.set(7, Y + 3, z - 2, Material.REDSTONE_WIRE);
        this.set(8, Y + 3, z - 2, Material.REDSTONE_WIRE);
        this.repeater(8, Y + 3, z - 1, BlockFace.NORTH, 2);
        if (this.big) this.buildTower(z);
        this.set(0, Y + 1, z, Material.WATER);
    }

    private List<Block> dispensers(final int z) {
        final List<Block> blocks = new ArrayList<>();
        for (int x = 1; x <= CHARGES; ++x) {
            blocks.add(this.world.getBlockAt(x, Y + 1, z - 1));
            blocks.add(this.world.getBlockAt(x, Y + 1, z + 1));
        }
        if (this.big) this.tower(z, (x, y, bz, facing) -> blocks.add(this.world.getBlockAt(x, y, bz)));
        else blocks.add(this.world.getBlockAt(8, Y + 3, z));
        return blocks;
    }

    private void load() {
        for (int i = 0; i < this.cannons; ++i) {
            for (final Block block : this.dispensers(this.z(i))) {
                if (block.getState(false) instanceof Dispenser dispenser) dispenser.getInventory().setItem(0, new ItemStack(Material.TNT, 64));
            }
        }
    }

    private int wall() {
        int blocks = 0;
        for (int x = WALL_X; x < WALL_X + WALL_DEPTH; ++x) for (int y = FLOOR + 1; y <= TOP; ++y) for (int z = -10; z <= this.width() + 4; ++z) {
            if (this.world.getBlockAt(x, y, z).getType() == Material.COBBLESTONE) ++blocks;
        }
        return blocks;
    }

    private void startRun() {
        for (final Entity entity : this.world.getEntities()) if (!(entity instanceof Player)) entity.remove();
        for (int i = 0; i < this.cannons; ++i) this.buildCannon(this.z(i));
        this.fill(WALL_X, FLOOR + 1, -10, WALL_X + WALL_DEPTH - 1, TOP, this.width() + 4, Material.COBBLESTONE);
        if (this.big) this.fill(WALL_X + WALL_DEPTH, FLOOR + 1, -10, WALL_X + WALL_DEPTH, TOP, this.width() + 4, Material.OBSIDIAN);
        this.load();
        final int wall = this.wall();
        // let the water settle, then measure the same world with nothing firing
        this.later(80, () -> {
            final long idleCpu = this.cpu();
            this.later(100, () -> {
                final double idle = (this.cpu() - idleCpu) / 1.0E6 / 100;
                this.explosions = this.wallExplosions = this.cannonHits = 0;
                this.counting = true;
                final long cpu = this.cpu(), time = System.nanoTime();
                final int gap = this.big ? VOLLEY_TICKS : SALVO_TICKS, ticks = this.salvos * gap + TAIL_TICKS;
                for (int s = 0; s < this.salvos; ++s) this.later(1 + s * gap, this.big ? this::fireVolley : this::fire);
                this.slowest = 0;
                this.lastCpu = cpu;
                this.getServer().getScheduler().runTaskTimer(this, task -> {
                    final long now = this.cpu();
                    this.slowest = Math.max(this.slowest, now - this.lastCpu);
                    this.lastCpu = now;
                    if (!this.counting) task.cancel();
                }, 1L, 1L);
                this.later(ticks, () -> this.finishRun(cpu, time, ticks, wall, idle));
            });
        });
    }

    private void fire() {
        for (int i = 0; i < this.cannons; ++i) this.set(-2, Y + 2, this.z(i), Material.REDSTONE_BLOCK);
        this.later(6, () -> {
            for (int i = 0; i < this.cannons; ++i) this.set(-2, Y + 2, this.z(i), Material.AIR);
        });
    }

    private void finishRun(final long cpu, final long time, final int ticks, final int wall, final double idle) {
        final double used = (this.cpu() - cpu) / 1.0E6, tps = ticks / ((System.nanoTime() - time) / 1.0E9);
        this.counting = false;
        int alive = 0, broken = 0;
        for (final Entity entity : this.world.getEntities()) if (entity instanceof TNTPrimed) {
            if (++alive <= 3) this.getLogger().info("left over: " + entity.getLocation().toVector() + ", speed " + entity.getVelocity() + ", lived " + entity.getTicksLived());
        }
        for (int i = 0; i < this.cannons; ++i) for (final Block block : this.dispensers(this.z(i))) if (block.getType() != Material.DISPENSER) ++broken;
        final int fired = this.cannons * this.salvos * CHARGES * 2 + this.shots();
        final String line = String.format(Locale.ROOT, "run %d%s: cpu/tick %.2f ms, slowest tick %.0f ms, total %.0f ms, idle %.2f ms/tick, tps %.2f | tnt fired %d, exploded %d, left %d | shots on the wall %d of %d, wall blocks broken %d | hits on the cannons %d, dispensers lost %d",
            this.run, this.run == 0 ? " (warm-up)" : "", used / ticks, this.slowest / 1.0E6, used, idle, tps, fired, this.explosions, alive, this.wallExplosions, this.shots(), wall - this.wall(), this.cannonHits, broken);
        this.say(line);
        if (this.big) this.say(String.format(Locale.ROOT, "run %d: %.3f ms cpu per exploded TNT", this.run, used / Math.max(1, this.explosions)));
        try {
            this.getDataFolder().mkdirs();
            Files.writeString(new File(this.getDataFolder(), "results.txt").toPath(),
                new java.util.Date() + " | " + Bukkit.getVersion() + " | " + (this.big ? "1k " + this.cannons / BARRELS : String.valueOf(this.cannons)) + "x" + this.salvos + " | " + line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (final java.io.IOException ex) {
            this.say("could not write results.txt: " + ex);
        }
        if (++this.run < this.runs) {
            this.later(40, this::startRun);
        } else {
            this.busy = false;
            this.say("DONE, results are in plugins/CannonBench/results.txt");
        }
    }

    private long cpu() {
        return this.threads.getCurrentThreadCpuTime();
    }

    private void later(final int ticks, final Runnable task) {
        this.getServer().getScheduler().runTaskLater(this, task, ticks);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplode(final EntityExplodeEvent event) {
        if (!this.counting || event.getLocation().getWorld() != this.world) return;
        ++this.explosions;
        final double x = event.getLocation().getX();
        if (this.world.getName().startsWith("cannon_")) {
            if (event.blockList().size() > 0 && this.cannonHits++ < 8) {
                final Location at = event.getLocation();
                this.getLogger().info(String.format(Locale.ROOT, "damage #%d at (%.1f %.1f %.1f), %d blocks, standing in %s", this.cannonHits, at.getX(), at.getY() - BASE_Y, at.getZ(), event.blockList().size(), at.getBlock().getType()));
            }
            if (event.getLocation().getZ() > 35 || event.getLocation().getZ() < -5 || x < -5 || x > 22) ++this.wallExplosions;
            return;
        }
        if (x > WALL_X - 3) ++this.wallExplosions;
        else if (x < 10 && event.blockList().size() > 0) ++this.cannonHits;
    }
}
