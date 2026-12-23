package dev.wp.milfcore.common.compat.ali;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class AliAsyncRead {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger LATEST = new AtomicInteger();
    private static final Map<UUID, Runnable> WAITING = new LinkedHashMap<>();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "ali-loot-info");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });

    private static int pending;

    private AliAsyncRead() {
    }

    public static boolean busy() {
        return pending > 0;
    }

    public static void submit(MinecraftServer server, Runnable read) {
        int generation = LATEST.incrementAndGet();
        pending++;
        EXECUTOR.execute(() -> {
            try {
                if (generation == LATEST.get()) read.run();
            } catch (Throwable t) {
                LOGGER.error("Advanced Loot Info read failed", t);
            } finally {
                server.execute(AliAsyncRead::finish);
            }
        });
    }

    public static void defer(ServerPlayer player, Runnable sync) {
        WAITING.put(player.getUUID(), () -> {
            if (!player.hasDisconnected()) sync.run();
        });
    }

    public static void awaitIdle(MinecraftServer server) {
        if (pending > 0) server.managedBlock(() -> pending == 0);
    }

    private static void finish() {
        pending--;
        if (pending > 0 || WAITING.isEmpty()) return;
        List<Runnable> syncs = new ArrayList<>(WAITING.values());
        WAITING.clear();
        for (Runnable sync : syncs) {
            try {
                sync.run();
            } catch (Throwable t) {
                LOGGER.error("Advanced Loot Info sync failed", t);
            }
        }
    }
}
