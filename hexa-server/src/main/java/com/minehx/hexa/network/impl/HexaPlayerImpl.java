package com.minehx.hexa.network.impl;

import com.minehx.hexa.api.network.HexaPlayer;
import com.minehx.hexa.api.virtual.block.VirtualBlockManager;
import com.minehx.hexa.network.HexaBuffer;
import com.minehx.hexa.api.virtual.entity.VirtualEntityManager;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.jetbrains.annotations.NotNull;

public class HexaPlayerImpl implements HexaPlayer {
    private final Player player;
    private final HexaBuffer buffer;
    private final VirtualBlockManager blockManager;
    private final VirtualEntityManager virtualEntityManager;

    public HexaPlayerImpl(Player player) {
        this.player = player;
        this.buffer = ((CraftPlayer) player).getHandle().connection.hexaBuffer;
        this.blockManager = new VirtualBlockManagerImpl(buffer, player);
        this.virtualEntityManager = new VirtualEntityManagerImpl(player);
    }

    public @NotNull VirtualBlockManager getVirtualBlockManager() {
        return blockManager;
    }

    public @NotNull HexaBuffer getBuffer() {
        return buffer;
    }

    @Override public @NotNull Player getBukkitPlayer() { return player; }

    @Override
    public @NotNull VirtualEntityManager getVirtualEntityManager() {
        return virtualEntityManager;
    }
}