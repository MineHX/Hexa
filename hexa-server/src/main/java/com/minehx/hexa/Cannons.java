package com.minehx.hexa;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.jspecify.annotations.Nullable;

/**
 * Lets primed TNT and falling blocks keep the chunks around them loaded and ticking while they exist, the way vanilla
 * ender pearls do. A cannon that fires keeps working after every player has left, and its shots don't freeze at the
 * edge of the loaded area. Off by default ({@code cannons.load-chunks}) because it changes vanilla behaviour.
 */
public final class Cannons {

    private Cannons() {
    }

    /** Per-entity ticket state, created the first time the entity ticks with the option on. */
    public static final class Ticket {
        long chunk = Long.MIN_VALUE;
        int timer;
    }

    /**
     * Places or refreshes a ticket with radius 2 around the entity's chunk (so the chunk it moves into next is already
     * ticking). The ticket is placed again when the entity changes chunk and one tick before it would expire.
     */
    public static Ticket keepLoaded(final ServerLevel level, final Entity entity, @Nullable Ticket ticket) {
        if (ticket == null) ticket = new Ticket();
        final ChunkPos pos = entity.chunkPosition();
        final long key = pos.toLong();
        if (--ticket.timer <= 0 || key != ticket.chunk) {
            ticket.chunk = key;
            level.getChunkSource().addTicketWithRadius(TicketType.HEXA_CANNON, pos, 2);
            ticket.timer = (int) TicketType.HEXA_CANNON.timeout() - 1;
        }
        level.resetEmptyTime(); // keep entities ticking in a world nobody is in
        return ticket;
    }
}
