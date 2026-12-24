package dev.wp.milfcore.common.compat.neovitae;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class NodeCapabilities {
    private static final int SIDES = Direction.values().length;

    private final BlockCapabilityCache<?, ?>[] caches = new BlockCapabilityCache<?, ?>[3 * SIDES];

    @SuppressWarnings("unchecked")
    public <T> T find(Level level, BlockCapability<T, Direction> capability, BlockPos pos, Direction side) {
        int kind = (Object) capability == Capabilities.ItemHandler.BLOCK ? 0
                : (Object) capability == Capabilities.FluidHandler.BLOCK ? 1
                : (Object) capability == Capabilities.EnergyStorage.BLOCK ? 2 : -1;
        if (kind < 0 || side == null || !(level instanceof ServerLevel serverLevel)) return level.getCapability(capability, pos, side);
        int index = kind * SIDES + side.ordinal();
        BlockCapabilityCache<T, Direction> cache = (BlockCapabilityCache<T, Direction>) caches[index];
        if (cache == null || cache.level() != serverLevel || !cache.pos().equals(pos)) {
            cache = BlockCapabilityCache.create(capability, serverLevel, pos.immutable(), side);
            caches[index] = cache;
        }
        return cache.getCapability();
    }
}
