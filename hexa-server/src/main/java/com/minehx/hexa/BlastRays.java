package com.minehx.hexa;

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
import org.jspecify.annotations.Nullable;

/**
 * The blocks around one explosion in flat, reused arrays, and the walk of its 1,352 rays over them. Only used when
 * nothing customises the blast (plain block resistance, every block may explode, no fire), so a ray depends on nothing
 * but the blocks it crosses. Same steps, same float maths, same blocks in the same order as vanilla:
 * <ul>
 *     <li>blocks are read once and then found by index: no hashing and no object per block</li>
 *     <li>a rising ray ends once it is above every block around, since only air is left ahead of it</li>
 *     <li>when even the strongest ray dies in the block the blast starts in (TNT in water), no ray is walked</li>
 * </ul>
 * Arrays are stamped instead of cleared. One instance per thread; a blast started inside another one doesn't get it.
 */
public final class BlastRays {

    private static final int MAX_REACH = 16;
    private static final ThreadLocal<BlastRays> INSTANCE = ThreadLocal.withInitial(BlastRays::new);

    private final LevelChunk[] chunks = new LevelChunk[16];
    private int[] stamps = new int[0];
    private float[] resistances = new float[0];
    private BlockState[] states = new BlockState[0];
    private boolean[] breakable = new boolean[0]; // would be destroyed by the first ray to reach it with power left
    private int stamp;
    private boolean inUse;
    private ServerLevel level;
    private int minX, minY, minZ, width;
    private int minChunkX, minChunkZ;
    private int topY; // no block above this in any column of the box

    private BlastRays() {
    }

    /** Claims this thread's arrays for a blast, or returns null when it is too large or another one is using them. */
    public static @Nullable BlastRays open(final ServerLevel level, final Vec3 center, final float radius) {
        // a ray loses at least 0.225 power per 0.3 block step, so it can't get further than this from the centre
        final int reach = Mth.ceil(radius * 1.3F / 0.225F * 0.3F) + 2;
        if (!(reach > 0 && reach <= MAX_REACH)) return null;
        final BlastRays rays = INSTANCE.get();
        if (rays.inUse) return null;
        final int width = reach * 2 + 1;
        final int size = width * width * width;
        if (rays.stamps.length < size) {
            rays.stamps = new int[size];
            rays.resistances = new float[size];
            rays.states = new BlockState[size];
            rays.breakable = new boolean[size];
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
        return rays;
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
        final BlockPos pos = new BlockPos(x, y, z);
        if (!this.level.isInWorldBounds(pos)) {
            this.states[index] = null;
            this.resistances[index] = Float.POSITIVE_INFINITY; // ends the ray
            this.breakable[index] = false;
            return index;
        }
        final int chunkIndex = ((x >> 4) - this.minChunkX) << 2 | ((z >> 4) - this.minChunkZ);
        LevelChunk chunk = this.chunks[chunkIndex];
        if (chunk == null) this.chunks[chunkIndex] = chunk = this.level.getChunk(x >> 4, z >> 4);
        final BlockState state = chunk.getBlockStateFinal(x, y, z);
        this.states[index] = state;
        if (state.isAir() && state.getFluidState().isEmpty()) {
            this.resistances[index] = 0.0F;
            this.breakable[index] = false;
        } else {
            final float resistance = Math.max(state.getBlock().getExplosionResistance(), state.getFluidState().getExplosionResistance());
            this.resistances[index] = (resistance + 0.3F) * 0.3F;
            this.breakable[index] = !state.isAir() && state.isDestroyable();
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

    /** Walks every ray and adds the blocks they destroy to {@code output}. */
    public void trace(final double[] directions, final Vec3 center, final float radius, final RandomSource random, final List<BlockPos> output) {
        final int minX = this.minX, minY = this.minY, minZ = this.minZ, width = this.width, stamp = this.stamp;
        final int[] stamps = this.stamps;
        final float[] resistances = this.resistances;
        final boolean[] breakable = this.breakable;
        final double centerX = center.x, centerY = center.y, centerZ = center.z;

        final int startX = Mth.floor(centerX), startY = Mth.floor(centerY), startZ = Mth.floor(centerZ);
        final int start = ((startY - minY) * width + (startZ - minZ)) * width + (startX - minX);
        this.load(start, startX, startY, startZ);
        if (radius * (0.7F + 0.6F) - resistances[start] <= 0.0F) return; // not even the strongest ray gets out

        for (int ray = 0, len = directions.length; ray < len; ray += 3) {
            float power = radius * (0.7F + random.nextFloat() * 0.6F);
            final double incX = directions[ray], incY = directions[ray + 1], incZ = directions[ray + 2];
            final int lastY = incY > 0.0 ? this.topY : Integer.MAX_VALUE;
            double x = centerX, y = centerY, z = centerZ;
            do {
                final int blockX = Mth.floor(x), blockY = Mth.floor(y), blockZ = Mth.floor(z);
                if (blockY > lastY) break;
                final int index = ((blockY - minY) * width + (blockZ - minZ)) * width + (blockX - minX);
                if (stamps[index] != stamp) this.load(index, blockX, blockY, blockZ);
                power -= resistances[index];
                if (power > 0.0F && breakable[index]) {
                    breakable[index] = false;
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
