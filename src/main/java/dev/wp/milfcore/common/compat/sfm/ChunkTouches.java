package dev.wp.milfcore.common.compat.sfm;

import ca.teamdman.sfml.ast.Side;
import ca.teamdman.sfml.ast.SideQualifier;
import dev.wp.milfcore.common.util.TickScope;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class ChunkTouches {
    private static final ThreadLocal<ChunkTouches> CURRENT = ThreadLocal.withInitial(ChunkTouches::new);

    private final LongOpenHashSet chunks = new LongOpenHashSet();
    private long epoch;

    private ChunkTouches() {
    }

    public static boolean needsBlockState(SideQualifier sides, BlockPos pos) {
        for (Side side : sides.sides()) if (side == Side.LEFT || side == Side.RIGHT || side == Side.FRONT || side == Side.BACK) return true;
        long current = TickScope.epoch();
        if (current == 0) return true;
        ChunkTouches touches = CURRENT.get();
        if (touches.epoch != current) {
            touches.epoch = current;
            touches.chunks.clear();
        }
        return touches.chunks.add(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
    }
}
