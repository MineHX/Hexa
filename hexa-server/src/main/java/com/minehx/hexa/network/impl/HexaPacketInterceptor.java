package com.minehx.hexa.network.impl;

import com.minehx.hexa.api.events.network.HexaPacketReceiveEvent;
import com.minehx.hexa.api.events.network.HexaPreLoginPacketEvent;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.Bukkit;
import java.net.InetSocketAddress;

public class HexaPacketInterceptor {

    public static Packet<?> onPacketReceive(Connection connection, Packet<?> packet) {
        var listener = connection.getPacketListener();

        if (listener instanceof ServerGamePacketListenerImpl gameListener) {
            if (HexaPacketReceiveEvent.getHandlerList().getRegisteredListeners().length > 0) {
                org.bukkit.entity.Player player = gameListener.getCraftPlayer();
                if (player != null) {
                    HexaPacketReceiveEvent event = new HexaPacketReceiveEvent(player, packet);
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) return null;
                    return (Packet<?>) event.getPacket();
                }
            }
        } else {
            if (HexaPreLoginPacketEvent.getHandlerList().getRegisteredListeners().length > 0) {
                if (connection.getRemoteAddress() instanceof InetSocketAddress addr) {
                    HexaPreLoginPacketEvent event = new HexaPreLoginPacketEvent(addr.getAddress(), packet, true);
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) return null;
                    return (Packet<?>) event.getPacket();
                }
            }
        }
        return packet;
    }

    public static Packet<?> onPacketSendPreLogin(Connection connection, Packet<?> packet) {
        var listener = connection.getPacketListener();

        if (listener instanceof ServerGamePacketListenerImpl) {
            return packet;
        }

        if (HexaPreLoginPacketEvent.getHandlerList().getRegisteredListeners().length > 0) {
            if (connection.getRemoteAddress() instanceof InetSocketAddress addr) {
                HexaPreLoginPacketEvent event = new HexaPreLoginPacketEvent(addr.getAddress(), packet, false);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) return null;
                return (Packet<?>) event.getPacket();
            }
        }
        return packet;
    }
}