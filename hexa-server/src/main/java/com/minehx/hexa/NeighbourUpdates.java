package com.minehx.hexa;

import java.lang.reflect.Method;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Tells which block classes ignore neighbour updates. BlockBehaviour#neighborChanged does nothing and
 * BlockBehaviour#updateShape returns the state unchanged (which Block#updateOrDestroy then ignores), so for a block
 * class that overrides neither (stone, dirt, glass, air, most building blocks) the six neighbour and six shape updates
 * sent around every placed or removed block have no effect. Checked once per class, by method name: the server runs
 * with Mojang names.
 */
public final class NeighbourUpdates {
    private static final int NEIGHBOR_CHANGED = 1;
    private static final int UPDATE_SHAPE = 2;

    private static final ClassValue<Integer> OVERRIDES = new ClassValue<>() {
        @Override
        protected Integer computeValue(final Class<?> type) {
            int overrides = 0;
            for (Class<?> c = type; c != null && c != BlockBehaviour.class; c = c.getSuperclass()) {
                for (final Method method : c.getDeclaredMethods()) {
                    if (method.isSynthetic() || method.isBridge()) {
                        continue;
                    }
                    switch (method.getName()) {
                        case "neighborChanged" -> overrides |= NEIGHBOR_CHANGED;
                        case "updateShape" -> overrides |= UPDATE_SHAPE;
                        default -> { }
                    }
                }
            }
            return overrides;
        }
    };

    private NeighbourUpdates() {
    }

    /** True if a neighbour-changed update can't affect this block. */
    public static boolean ignoresNeighborChanged(final Block block) {
        return ConfigManager.skipNoopNeighbourUpdates && (OVERRIDES.get(block.getClass()) & NEIGHBOR_CHANGED) == 0;
    }

    /** True if a shape update can't change this block. */
    public static boolean ignoresShapeUpdate(final Block block) {
        return ConfigManager.skipNoopNeighbourUpdates && (OVERRIDES.get(block.getClass()) & UPDATE_SHAPE) == 0;
    }
}
