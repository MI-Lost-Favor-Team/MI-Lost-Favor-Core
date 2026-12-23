package dev.wp.milfcore.common.compat.neovitae;

import com.breakinblocks.neovitae.api.routing.IRoutingNode;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

public final class RoutingReach {
    private RoutingReach() {
    }

    public static LongOpenHashSet compute(BlockPos master, Map<BlockPos, List<BlockPos>> graph, Level level) {
        Long2ObjectOpenHashMap<LongArrayList> predecessors = new Long2ObjectOpenHashMap<>(graph.size() * 2);
        for (Map.Entry<BlockPos, List<BlockPos>> entry : graph.entrySet()) {
            long from = entry.getKey().asLong();
            for (BlockPos to : entry.getValue()) {
                long key = to.asLong();
                LongArrayList list = predecessors.get(key);
                if (list == null) {
                    list = new LongArrayList(4);
                    predecessors.put(key, list);
                }
                list.add(from);
            }
        }
        LongOpenHashSet reach = new LongOpenHashSet(graph.size() * 2);
        LongOpenHashSet blocked = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        long masterKey = master.asLong();
        reach.add(masterKey);
        queue.enqueue(masterKey);
        while (!queue.isEmpty()) {
            LongArrayList list = predecessors.get(queue.dequeueLong());
            if (list == null) {
                continue;
            }
            for (int i = 0, size = list.size(); i < size; i++) {
                long from = list.getLong(i);
                if (reach.contains(from) || blocked.contains(from)) {
                    continue;
                }
                if (expands(level, BlockPos.of(from))) {
                    reach.add(from);
                    queue.enqueue(from);
                } else {
                    blocked.add(from);
                }
            }
        }
        return reach;
    }

    private static boolean expands(Level level, BlockPos pos) {
        if (level == null || !level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
            return true;
        }
        return !(level.getBlockEntity(pos) instanceof IRoutingNode node) || node.isConnectionEnabled(pos);
    }
}
