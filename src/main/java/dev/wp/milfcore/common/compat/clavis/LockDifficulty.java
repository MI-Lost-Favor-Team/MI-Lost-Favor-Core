package dev.wp.milfcore.common.compat.clavis;

import dev.wp.milfcore.mixin.common.clavis.LockAccessor;
import it.hurts.shatterbyte.clavis.common.LockManager;
import it.hurts.shatterbyte.clavis.common.LootrCompat;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.data.LootUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import java.util.Set;

public final class LockDifficulty {
    private static final ThreadLocal<Viewer> VIEWER = new ThreadLocal<>();

    private LockDifficulty() {
    }

    public static ServerPlayer viewer() {
        Viewer viewer = VIEWER.get();
        return viewer == null ? null : viewer.player();
    }

    public static long seed(long original) {
        Viewer viewer = VIEWER.get();
        return viewer == null ? original : viewer.seed();
    }

    public static Lock personalize(ServerPlayer player, BlockPos pos, Lock lock) {
        ServerLevel level = player.serverLevel();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof RandomizableContainerBlockEntity container) || container.getLootTable() == null) {
            return lock;
        }
        long seed = LootrCompat.COMPAT.isLootrBlockEntity(blockEntity)
                ? player.getUUID().getLeastSignificantBits() + container.getLootTableSeed()
                : container.getLootTableSeed();

        float difficulty;
        CompoundTag persistent = player.getPersistentData();
        CompoundTag snapshot = persistent.copy();
        VIEWER.set(new Viewer(player, seed));
        try {
            difficulty = (float) LootUtils.calculateDifficulty(level, pos, container, 0, false, null);
        } finally {
            VIEWER.remove();
            restore(persistent, snapshot);
        }

        if (difficulty <= 0.0F || difficulty == lock.getDifficulty()) {
            return lock;
        }
        return new Lock(lock.getUuid(), lock.getBox(), difficulty, lock.getSeed(), lock.isPerPlayer(),
                lock.getRules(), ((LockAccessor) lock).milf$type());
    }

    private static void restore(CompoundTag target, CompoundTag snapshot) {
        for (String key : Set.copyOf(target.getAllKeys())) {
            target.remove(key);
        }
        for (String key : snapshot.getAllKeys()) {
            target.put(key, snapshot.get(key));
        }
    }

    public static Lock stored(ServerLevel level, ServerPlayer player, BlockPos pos, Lock clientLock) {
        for (Lock lock : LockManager.getLocksAt(level, player, pos)) {
            if (lock.getUuid().equals(clientLock.getUuid())) {
                return lock;
            }
        }
        return null;
    }

    private record Viewer(ServerPlayer player, long seed) {
    }
}
