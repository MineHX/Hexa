package com.minehx.hexa;

import net.minecraft.core.BlockPos;

/**
 * The blocks of one world that changed since its last blast, so {@link BlastRays} knows what it has to look at again when
 * the next TNT explodes on the same spot. Stops listening when there are too many to be worth it.
 */
public final class BlastChanges {

    static final int MAX = 512;

    final long[] positions = new long[MAX];
    int count;
    BlastRays owner; // whose blast this follows, null when nobody is interested

    void follow(final BlastRays rays) {
        this.owner = rays;
        this.count = 0;
    }

    /** Called for every block change in the world. */
    public void add(final BlockPos pos) {
        if (this.owner == null) return;
        if (this.count == MAX) {
            this.owner = null;
            return;
        }
        this.positions[this.count++] = pos.asLong();
    }
}
