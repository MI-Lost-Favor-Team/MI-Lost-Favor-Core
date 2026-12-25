package dev.wp.milfcore.common.compat.sophisticatedstorage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlockEntity;

public final class TankGroups {
    private TankGroups() {
    }

    public static int height(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TankBlockEntity tank ? tank.getHeight() : 1;
    }

    public static AABB includeSegments(AABB box, Level level, BlockPos pos) {
        int height = height(level, pos);
        return height > 1 ? box.expandTowards(0, height - 1, 0) : box;
    }

    public static boolean sameGroup(BlockEntity first, BlockEntity second) {
        return first instanceof TankBlockEntity a && second instanceof TankBlockEntity b
                && a.getPrimary().orElse(a) == b.getPrimary().orElse(b);
    }
}
