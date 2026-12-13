package com.minehx.hexa.api.network;

import org.bukkit.entity.Player;
import java.util.function.Function;

/**
 * The internal bridge and registry for the Hexa network engine services.
 * <p>
 * This class serves as the link between the Hexa API and the server implementation.
 * It is automatically initialized by the server core during the bootstrap process.
 * <b>Note:</b> Methods in this class are mostly for internal use.
 * Developers should prefer using {@link HexaPlayer#from(Player)}.
 */
public class HexaEngine {

    /**
     * Internal provider function set by the server core to handle player wrapping.
     */
    public static Function<Player, HexaPlayer> provider;

    /**
     * Retrieves the {@link HexaPlayer} instance for a given Bukkit player.
     *
     * @param player the player to look up
     * @return the specialized HexaPlayer instance, or null if the engine is not initialized
     */
    public static HexaPlayer getHexaPlayer(Player player) {
        return (provider != null) ? provider.apply(player) : null;
    }
}