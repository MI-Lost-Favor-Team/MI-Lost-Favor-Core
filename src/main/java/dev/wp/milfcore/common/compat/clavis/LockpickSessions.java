package dev.wp.milfcore.common.compat.clavis;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LockpickSessions {
    private static final long MAX_AGE_TICKS = 20L * 60 * 10;
    private static final double EXTRA_REACH = 4.0;
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    private LockpickSessions() {
    }

    public static void open(ServerPlayer player, BlockPos pos, Lock lock) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        SESSIONS.values().removeIf(session -> now - session.openedAt() > MAX_AGE_TICKS);
        SESSIONS.put(player.getUUID(), new Session(lock.getUuid(), pos.immutable(), level.dimension(), now));
    }

    public static boolean consume(ServerPlayer player, BlockPos pos, Lock clientLock) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null || clientLock == null) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        return session.lock().equals(clientLock.getUuid())
                && session.pos().equals(pos)
                && session.dimension() == level.dimension()
                && level.getGameTime() - session.openedAt() <= MAX_AGE_TICKS
                && player.canInteractWithBlock(pos, EXTRA_REACH);
    }

    public static float clampQuality(float quality) {
        if (Float.isNaN(quality)) {
            return 0.0F;
        }
        return Mth.clamp(quality, 0.0F, Clavis.CONFIG.getStartingQuality());
    }

    private record Session(UUID lock, BlockPos pos, ResourceKey<Level> dimension, long openedAt) {
    }
}
