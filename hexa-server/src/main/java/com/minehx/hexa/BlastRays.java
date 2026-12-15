package com.minehx.hexa;

import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The blocks around one explosion in flat, reused arrays, and the walk of its 1,352 rays over them. Only used when
 * nothing customises the blast (plain block resistance, every block may explode, no fire), so a ray depends on nothing
 * but the blocks it crosses. Same steps, same float maths, same blocks in the same order as vanilla:
 * <ul>
 *     <li>blocks are read once and then found by index: no hashing and no object per block</li>
 *     <li>a rising ray ends once it is above every block around, since only air is left ahead of it</li>
 *     <li>when even the strongest ray dies in the block the blast starts in (TNT in water), no ray is walked</li>
 *     <li>TNT that explodes where another one just did (merged or stacked TNT) only walks the rays that are strong enough
 *     to break something. The others are looked at again when a block they cross changes</li>
 * </ul>
 * Arrays are stamped instead of cleared. One instance per thread; a blast started inside another one doesn't get it.
 */
public final class BlastRays {

    private static final int MAX_REACH = 16;
    private static final int MAX_NODES = 1 << 18;
    private static final byte UNBREAKABLE = 0, BREAKABLE = 1, TAKEN = 2; // TAKEN: breakable, a ray of this blast got it
    private static final byte UNKNOWN = 0, EMPTY = 1, FULL = 2;
    /** {@link #collision}: the block has another shape than nothing or a full block. */
    public static final byte OTHER = 3;
    private static final ThreadLocal<BlastRays> INSTANCE = ThreadLocal.withInitial(BlastRays::new);

    private final LevelChunk[] chunks = new LevelChunk[16];
    private int[] stamps = new int[0];
    private float[] resistances = new float[0];
    private BlockState[] states = new BlockState[0];
    private byte[] breakable = new byte[0]; // would be destroyed by the first ray to reach it with power left
    private byte[] collisions = new byte[0];
    private int stamp;
    private boolean inUse;
    private ServerLevel level;
    private int minX, minY, minZ, width;
    private int minChunkX, minChunkZ;
    private int topY; // no block above this in any column of the box

    // Kept for the next blast, which is often more TNT on the same spot
    private boolean reusable; // the arrays still describe this centre, apart from what is in changes
    private boolean again; // this blast uses what the one before it left
    private BlastChanges changes;
    private double centerX, centerY, centerZ;
    private float radius;
    private int tick;
    private int[] taken = new int[256];
    private int takenCount;
    // A ray with this much power or less breaks nothing. Negative: not known (anymore). Empty until a second blast.
    private float[] harmless = new float[0];
    private boolean judging;
    // For every block the rays that depend on it, as linked lists
    private int[] heads = new int[0];
    private int[] nodeRays = new int[0];
    private int[] nodeNext = new int[0];
    private int nodeCount;

    private BlastRays() {
    }

    /** Claims this thread's arrays for a blast, or returns null when it is too large or another one is using them. */
    public static @Nullable BlastRays open(final ServerLevel level, final Vec3 center, final float radius) {
        // a ray loses at least 0.225 power per 0.3 block step, so it can't get further than this from the centre
        final int reach = Mth.ceil(radius * 1.3F / 0.225F * 0.3F) + 2;
        if (!(reach > 0 && reach <= MAX_REACH)) return null;
        final BlastRays rays = INSTANCE.get();
        if (rays.inUse) return null;
        final BlastChanges changes = level.hexa$blastChanges;
        final int tick = net.minecraft.server.MinecraftServer.currentTick;
        if (rays.reusable && rays.changes == changes && changes.owner == rays && rays.tick == tick && rays.radius == radius
            && rays.centerX == center.x && rays.centerY == center.y && rays.centerZ == center.z
            && ConfigManager.reuseBlastRays && rays.applyChanges()) {
            rays.inUse = true;
            rays.level = level;
            rays.again = true;
            return rays;
        }
        rays.again = false;
        rays.judging = false;
        rays.takenCount = 0;
        final int width = reach * 2 + 1;
        final int size = width * width * width;
        if (rays.stamps.length < size) {
            rays.stamps = new int[size];
            rays.resistances = new float[size];
            rays.states = new BlockState[size];
            rays.breakable = new byte[size];
            rays.collisions = new byte[size];
            rays.heads = new int[size];
            rays.stamp = 0;
        }
        if (++rays.stamp == 0) { // wrapped around
            java.util.Arrays.fill(rays.stamps, 0);
            rays.stamp = 1;
        }
        rays.inUse = true;
        rays.level = level;
        rays.width = width;
        rays.minX = Mth.floor(center.x) - reach;
        rays.minY = Mth.floor(center.y) - reach;
        rays.minZ = Mth.floor(center.z) - reach;
        rays.minChunkX = rays.minX >> 4;
        rays.minChunkZ = rays.minZ >> 4;
        rays.topY = rays.findTop();
        rays.reusable = ConfigManager.reuseBlastRays && rays.topY != Integer.MAX_VALUE;
        if (rays.reusable) {
            rays.changes = changes;
            rays.centerX = center.x;
            rays.centerY = center.y;
            rays.centerZ = center.z;
            rays.radius = radius;
            rays.tick = tick;
            changes.follow(rays);
        }
        return rays;
    }

    /** Forgets the blocks that changed since the last blast here, and what was known about the rays through them. */
    private boolean applyChanges() {
        final BlastChanges changes = this.changes;
        for (int i = 0; i < changes.count; ++i) {
            final long pos = changes.positions[i];
            final int x = BlockPos.getX(pos) - this.minX, y = BlockPos.getY(pos) - this.minY, z = BlockPos.getZ(pos) - this.minZ;
            if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.width || z >= this.width) continue;
            if (y + this.minY > this.topY) return false; // rising rays ended below this one
            final int index = (y * this.width + z) * this.width + x;
            if (this.stamps[index] != this.stamp) continue;
            for (int node = this.heads[index]; node >= 0; node = this.nodeNext[node]) this.harmless[this.nodeRays[node]] = -1.0F;
            this.stamps[index] = this.stamp - 1;
        }
        changes.count = 0;
        // blocks a ray got but a plugin kept
        for (int i = 0; i < this.takenCount; ++i) {
            final int index = this.taken[i];
            if (this.breakable[index] == TAKEN) this.breakable[index] = BREAKABLE;
        }
        this.takenCount = 0;
        return true;
    }

    public void close() {
        java.util.Arrays.fill(this.chunks, null);
        this.level = null;
        this.inUse = false;
    }

    private int findTop() {
        final int maxX = this.minX + this.width - 1, maxZ = this.minZ + this.width - 1;
        int top = Integer.MIN_VALUE;
        for (int chunkX = this.minChunkX; chunkX <= maxX >> 4; ++chunkX) {
            for (int chunkZ = this.minChunkZ; chunkZ <= maxZ >> 4; ++chunkZ) {
                final LevelChunk chunk = this.level.getChunkIfLoaded(chunkX, chunkZ);
                if (chunk == null) return Integer.MAX_VALUE; // unknown: never end a ray early
                this.chunks[(chunkX - this.minChunkX) << 2 | (chunkZ - this.minChunkZ)] = chunk;
                final Heightmap heightmap = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE);
                final int toX = Math.min(maxX, (chunkX << 4) + 15), toZ = Math.min(maxZ, (chunkZ << 4) + 15);
                for (int z = Math.max(this.minZ, chunkZ << 4); z <= toZ; ++z) {
                    for (int x = Math.max(this.minX, chunkX << 4); x <= toX; ++x) {
                        top = Math.max(top, heightmap.getHighestTaken(x & 15, z & 15));
                    }
                }
            }
        }
        return top;
    }

    private int load(final int index, final int x, final int y, final int z) {
        this.stamps[index] = this.stamp;
        this.heads[index] = -1;
        this.collisions[index] = UNKNOWN;
        final BlockPos pos = new BlockPos(x, y, z);
        if (!this.level.isInWorldBounds(pos)) {
            this.states[index] = null;
            this.resistances[index] = Float.POSITIVE_INFINITY; // ends the ray
            this.breakable[index] = UNBREAKABLE;
            this.collisions[index] = EMPTY;
            return index;
        }
        final int chunkIndex = ((x >> 4) - this.minChunkX) << 2 | ((z >> 4) - this.minChunkZ);
        LevelChunk chunk = this.chunks[chunkIndex];
        if (chunk == null) this.chunks[chunkIndex] = chunk = this.level.getChunk(x >> 4, z >> 4);
        final BlockState state = chunk.getBlockStateFinal(x, y, z);
        this.states[index] = state;
        if (state.isAir() && state.getFluidState().isEmpty()) {
            this.resistances[index] = 0.0F;
            this.breakable[index] = UNBREAKABLE;
        } else {
            final float resistance = Math.max(state.getBlock().getExplosionResistance(), state.getFluidState().getExplosionResistance());
            this.resistances[index] = (resistance + 0.3F) * 0.3F;
            this.breakable[index] = !state.isAir() && state.isDestroyable() ? BREAKABLE : UNBREAKABLE;
        }
        return index;
    }

    /** True when the box lies inside the cached area (a block from its edge), so {@link #state} covers any line to it. */
    public boolean contains(final AABB box) {
        final int size = this.width - 1;
        return box.minX >= this.minX + 1 && box.maxX <= this.minX + size
            && box.minY >= this.minY + 1 && box.maxY <= this.minY + size
            && box.minZ >= this.minZ + 1 && box.maxZ <= this.minZ + size;
    }

    /** True when there is nothing but air at this height and above, anywhere in the cached area. */
    public boolean inOpenSky(final double y) {
        return this.topY != Integer.MAX_VALUE && y > this.topY + 1.001;
    }

    /** The block at a position inside the cached area, or null outside the world. */
    public @Nullable BlockState state(final int x, final int y, final int z) {
        final int index = ((y - this.minY) * this.width + (z - this.minZ)) * this.width + (x - this.minX);
        if (this.stamps[index] != this.stamp) this.load(index, x, y, z);
        return this.states[index];
    }

    /** Whether the line between two points hits the block at a position inside the cached area; see {@link #OTHER}. */
    public byte collision(final int x, final int y, final int z) {
        final int index = ((y - this.minY) * this.width + (z - this.minZ)) * this.width + (x - this.minX);
        if (this.stamps[index] != this.stamp) this.load(index, x, y, z);
        final byte known = this.collisions[index];
        if (known != UNKNOWN) return known;
        final CollisionBlockState state = (CollisionBlockState) this.states[index];
        final VoxelShape shape = state.moonrise$getConstantContextCollisionShape();
        return this.collisions[index] = state.moonrise$emptyContextCollisionShape() || shape != null && shape.isEmpty() ? EMPTY : shape == Shapes.block() ? FULL : OTHER;
    }

    public static boolean isFull(final byte collision) {
        return collision == FULL;
    }

    /** {@code Shapes.block().clip(from, to, pos) != null} without creating anything. */
    public static boolean clipsFullBlock(final Vec3 from, final Vec3 to, final int x, final int y, final int z) {
        final double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        if (dx * dx + dy * dy + dz * dz < CollisionUtil.COLLISION_EPSILON) return false;
        final double insideX = from.x + dx * 0.001 - x, insideY = from.y + dy * 0.001 - y, insideZ = from.z + dz * 0.001 - z;
        if (insideX >= 0.0 && insideX < 1.0 && insideY >= 0.0 && insideY < 1.0 && insideZ >= 0.0 && insideZ < 1.0) return true;
        return (dx > 1.0E-7 || dx < -1.0E-7) && clipsFace(dx, dy, dz, dx > 0.0 ? x : x + 1.0, y, z, from.x, from.y, from.z)
            || (dy > 1.0E-7 || dy < -1.0E-7) && clipsFace(dy, dz, dx, dy > 0.0 ? y : y + 1.0, z, x, from.y, from.z, from.x)
            || (dz > 1.0E-7 || dz < -1.0E-7) && clipsFace(dz, dx, dy, dz > 0.0 ? z : z + 1.0, x, y, from.z, from.x, from.y);
    }

    private static boolean clipsFace(final double side, final double otherA, final double otherB, final double face, final double minA, final double minB, final double startSide, final double startA, final double startB) {
        final double at = (face - startSide) / side;
        if (!(0.0 < at && at < 1.0)) return false;
        final double a = startA + at * otherA, b = startB + at * otherB;
        return minA - 1.0E-7 < a && a < minA + 1.0 + 1.0E-7 && minB - 1.0E-7 < b && b < minB + 1.0 + 1.0E-7;
    }

    /**
     * The most power a ray can have without breaking anything: walks it with more power than any ray gets, up to the first
     * breakable block. Less power is never ahead of more power, so a ray at or below this breaks nothing. The margin is far
     * more than float rounding can add up to on the way.
     */
    private float judge(final int ray, final double[] directions) {
        final double incX = directions[ray * 3], incY = directions[ray * 3 + 1], incZ = directions[ray * 3 + 2];
        final int lastY = incY > 0.0 ? this.topY : Integer.MAX_VALUE;
        final float most = this.radius * (0.7F + 0.6F);
        float power = most;
        double x = this.centerX, y = this.centerY, z = this.centerZ;
        int previous = -1;
        do {
            final int blockX = Mth.floor(x), blockY = Mth.floor(y), blockZ = Mth.floor(z);
            if (blockY > lastY) break;
            final int index = ((blockY - this.minY) * this.width + (blockZ - this.minZ)) * this.width + (blockX - this.minX);
            if (index != previous) {
                if (this.stamps[index] != this.stamp) this.load(index, blockX, blockY, blockZ);
                this.depend(ray, index);
                previous = index;
            }
            power -= this.resistances[index];
            if (power > 0.0F && this.breakable[index] != UNBREAKABLE) return this.harmless[ray] = Math.max(0.0F, most - power - 0.001F);
            power -= 0.22500001F;
            x += incX;
            y += incY;
            z += incZ;
        } while (power > 0.0F);
        return this.harmless[ray] = Float.MAX_VALUE;
    }

    private void depend(final int ray, final int index) {
        if (this.nodeCount == this.nodeRays.length) {
            final int size = Math.max(1 << 15, this.nodeCount * 2);
            this.nodeRays = java.util.Arrays.copyOf(this.nodeRays, size);
            this.nodeNext = java.util.Arrays.copyOf(this.nodeNext, size);
        }
        this.nodeRays[this.nodeCount] = ray;
        this.nodeNext[this.nodeCount] = this.heads[index];
        this.heads[index] = this.nodeCount++;
        if (this.nodeCount >= MAX_NODES) this.reusable = false; // start over with the next blast
    }

    private void take(final int index) {
        this.breakable[index] = TAKEN;
        if (!this.reusable) return;
        if (this.takenCount == this.taken.length) this.taken = java.util.Arrays.copyOf(this.taken, this.takenCount * 2);
        this.taken[this.takenCount++] = index;
    }

    /** Walks every ray and adds the blocks they destroy to {@code output}. */
    public static long blasts, repeats, same, blocks, bad, clips, hits, badClips, lastLog;
    public static void report() {
        if (blasts - lastLog < 20000) return;
        lastLog = blasts;
        log("blasts=" + blasts + " repeats=" + repeats + " same=" + same + " blocks=" + blocks + " MISMATCHES=" + bad + " clips=" + clips + " hits=" + hits + " BADCLIPS=" + badClips);
    }
    public static void log(final String s) { org.bukkit.Bukkit.getLogger().info("[raycheck] " + s); }
    public void trace(final double[] directions, final Vec3 center, final float radius, final RandomSource random, final List<BlockPos> output) {
        final long seed = random.nextLong();
        this.trace0(directions, center, radius, RandomSource.create(seed), output);
        final RandomSource r = RandomSource.create(seed);
        final java.util.ArrayList<BlockPos> want = new java.util.ArrayList<>();
        final java.util.HashSet<BlockPos> seen = new java.util.HashSet<>();
        for (int ray = 0; ray < directions.length; ray += 3) {
            float power = radius * (0.7F + r.nextFloat() * 0.6F);
            double x = center.x, y = center.y, z = center.z;
            do {
                final BlockPos pos = BlockPos.containing(x, y, z);
                if (!this.level.isInWorldBounds(pos)) break;
                final BlockState s = this.level.getBlockState(pos);
                if (!s.isAir() || !s.getFluidState().isEmpty()) power -= (Math.max(s.getBlock().getExplosionResistance(), s.getFluidState().getExplosionResistance()) + 0.3F) * 0.3F;
                if (power > 0.0F && !s.isAir() && s.isDestroyable() && seen.add(pos)) want.add(pos);
                power -= 0.22500001F;
                x += directions[ray]; y += directions[ray + 1]; z += directions[ray + 2];
            } while (power > 0.0F);
        }
        ++blasts; if (this.again) ++repeats; blocks += want.size();
        if (want.equals(output)) ++same; else if (bad++ < 20) log("MISMATCH again=" + this.again + " at " + center + " want " + want.size() + " got " + output.size() + " topY " + this.topY);
        report();
    }
    private void trace0(final double[] directions, final Vec3 center, final float radius, final RandomSource random, final List<BlockPos> output) {
        final int minX = this.minX, minY = this.minY, minZ = this.minZ, width = this.width, stamp = this.stamp;
        final int[] stamps = this.stamps;
        final float[] resistances = this.resistances;
        final byte[] breakable = this.breakable;
        final double centerX = center.x, centerY = center.y, centerZ = center.z;

        final int startX = Mth.floor(centerX), startY = Mth.floor(centerY), startZ = Mth.floor(centerZ);
        final int start = ((startY - minY) * width + (startZ - minZ)) * width + (startX - minX);
        if (stamps[start] != stamp) this.load(start, startX, startY, startZ);
        if (radius * (0.7F + 0.6F) - resistances[start] <= 0.0F) return; // not even the strongest ray gets out

        final boolean again = this.again;
        if (again && !this.judging) {
            this.judging = true;
            this.nodeCount = 0;
            if (this.harmless.length < directions.length / 3) this.harmless = new float[directions.length / 3];
            java.util.Arrays.fill(this.harmless, -1.0F);
        }
        final float[] harmless = this.harmless;

        for (int ray = 0, len = directions.length; ray < len; ray += 3) {
            float power = radius * (0.7F + random.nextFloat() * 0.6F);
            if (again) {
                float limit = harmless[ray / 3];
                if (limit < 0.0F) limit = this.judge(ray / 3, directions);
                if (power <= limit) continue;
            }
            final double incX = directions[ray], incY = directions[ray + 1], incZ = directions[ray + 2];
            final int lastY = incY > 0.0 ? this.topY : Integer.MAX_VALUE;
            double x = centerX, y = centerY, z = centerZ;
            do {
                final int blockX = Mth.floor(x), blockY = Mth.floor(y), blockZ = Mth.floor(z);
                if (blockY > lastY) break;
                final int index = ((blockY - minY) * width + (blockZ - minZ)) * width + (blockX - minX);
                if (stamps[index] != stamp) this.load(index, blockX, blockY, blockZ);
                power -= resistances[index];
                if (power > 0.0F && breakable[index] == BREAKABLE) {
                    this.take(index);
                    this.destroy(this.states[index], new BlockPos(blockX, blockY, blockZ), output);
                }
                power -= 0.22500001F;
                x += incX;
                y += incY;
                z += incZ;
            } while (power > 0.0F);
        }
    }

    private void destroy(final BlockState state, final BlockPos pos, final List<BlockPos> output) {
        output.add(pos);
        // Paper - prevent headless pistons from forming
        if (state.getBlock() == Blocks.MOVING_PISTON
            && !io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowHeadlessPistons
            && this.level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.piston.PistonMovingBlockEntity blockEntity
            && blockEntity.isSourcePiston()) {
            output.add(pos.relative(state.getValue(net.minecraft.world.level.block.piston.PistonHeadBlock.FACING).getOpposite()));
        }
    }
}
