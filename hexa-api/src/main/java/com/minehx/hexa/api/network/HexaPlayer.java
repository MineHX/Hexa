package com.minehx.hexa.api.network;

import com.minehx.hexa.api.virtual.block.VirtualBlockManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a specialized wrapper for a {@link Player} within the Hexa network engine.
 * <p>
 * This interface provides a gateway to advanced network-level controls and
 * virtual world management (phantom blocks/entities) that are not available
 * in the standard Bukkit or Paper APIs.
 */
public interface HexaPlayer {

    /**
     * Obtains a {@link HexaPlayer} instance for a standard Bukkit player.
     * <p>
     * This is the primary way to interact with Hexa features for a specific player.
     *
     * @param player the Bukkit player instance to wrap
     * @return a HexaPlayer instance, or null if the player's connection is not managed by Hexa
     */
    static @Nullable HexaPlayer from(@NotNull Player player) {
        return HexaEngine.getHexaPlayer(player);
    }

    /**
     * Accesses the player's outbound network buffer.
     * Used to manage batching, low-latency modes, and manual flushing.
     *
     * @return the {@link NetworkBuffer} for this player
     */
    @NotNull NetworkBuffer getBuffer();

    /**
     * Accesses the manager for persistent virtual (client-side only) blocks.
     * Used to create blocks that stay visible even after chunk updates.
     *
     * @return the {@link VirtualBlockManager} for this player
     */
    @NotNull VirtualBlockManager getVirtualBlockManager();

    /**
     * Accesses the manager for Virtual Entities (AI-driven per-player mobs).
     * <p>
     * Allows spawning entities that run real server logic/AI but are only
     * sent to this specific player.
     *
     * @return the {@link com.minehx.hexa.api.virtual.entity.VirtualEntityManager}
     */
    @NotNull com.minehx.hexa.api.virtual.entity.VirtualEntityManager getVirtualEntityManager();

    /**
     * Gets the original Bukkit player instance associated with this HexaPlayer.
     *
     * @return the underlying {@link Player}
     */
    @NotNull Player getBukkitPlayer();
}