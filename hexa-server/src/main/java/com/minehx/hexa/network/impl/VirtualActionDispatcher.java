package com.minehx.hexa.network.impl;

import com.minehx.hexa.api.events.virtual.block.HexaVirtualBlockBreakEvent;
import com.minehx.hexa.api.events.virtual.block.HexaVirtualBlockInteractEvent;
import com.minehx.hexa.api.network.HexaPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.Action;

public class VirtualActionDispatcher {

    /**
     * Calls from NMS than player clicks block
     * @return true if break cancelled
     */
    public static boolean handleInteract(ServerPlayer nmsPlayer, BlockPos pos, Action action) {
        HexaPlayer pp = HexaPlayer.from(nmsPlayer.getBukkitEntity());
        if (pp == null) return false;

        Location loc = new Location(nmsPlayer.getBukkitEntity().getWorld(), pos.getX(), pos.getY(), pos.getZ());
        BlockData virtualBlock = pp.getVirtualBlockManager().getBlock(loc);
        if (virtualBlock == null) return false;

        HexaVirtualBlockInteractEvent event = new HexaVirtualBlockInteractEvent(nmsPlayer.getBukkitEntity(), loc, virtualBlock, action);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            nmsPlayer.getBukkitEntity().sendBlockChange(loc, virtualBlock);
            return true;
        }
        return event.isVanillaInteractionCancelled();
    }

    /**
     * Calls from NMS than player breaks block
     * @return true if break cancelled
     */
    public static boolean handleBreak(ServerPlayer nmsPlayer, BlockPos pos) {
        HexaPlayer pp = HexaPlayer.from(nmsPlayer.getBukkitEntity());
        if (pp == null) return false;

        Location loc = new Location(nmsPlayer.getBukkitEntity().getWorld(), pos.getX(), pos.getY(), pos.getZ());
        BlockData virtualBlock = pp.getVirtualBlockManager().getBlock(loc);
        if (virtualBlock == null) return false;

        HexaVirtualBlockBreakEvent event = new HexaVirtualBlockBreakEvent(nmsPlayer.getBukkitEntity(), loc, virtualBlock);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            nmsPlayer.getBukkitEntity().sendBlockChange(loc, virtualBlock);
            return true;
        } else {
            pp.getVirtualBlockManager().removeBlock(loc);
            return false;
        }
    }
}