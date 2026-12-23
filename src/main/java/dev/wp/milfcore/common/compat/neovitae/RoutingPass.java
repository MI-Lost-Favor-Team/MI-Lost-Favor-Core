package dev.wp.milfcore.common.compat.neovitae;

import com.breakinblocks.neovitae.api.routing.IRoutingFilter;
import com.breakinblocks.neovitae.api.routing.RoutingChannel;
import com.breakinblocks.neovitae.common.blockentity.routing.MasterRoutingNodeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class RoutingPass {
    private static final Direction[] DIRECTIONS = Direction.values();

    private RoutingPass() {
    }

    private record Entry<F extends IRoutingFilter>(BlockPos nodePos, F filter) {
    }

    public static <F extends IRoutingFilter> void run(MasterRoutingNodeBlockEntity master, RoutingChannel<F> channel, Level level, List<BlockPos> inputNodes, List<BlockPos> outputNodes) {
        if (inputNodes.isEmpty() || outputNodes.isEmpty()) {
            return;
        }
        Map<Integer, List<Entry<F>>> inputMap = collect(master, channel, level, inputNodes, true);
        if (inputMap.isEmpty()) {
            return;
        }
        Map<Integer, List<Entry<F>>> outputMap = collect(master, channel, level, outputNodes, false);
        if (outputMap.isEmpty()) {
            return;
        }
        int maxTransfer = channel.getMaxTransfer(master);
        for (List<Entry<F>> outputEntries : outputMap.values()) {
            for (Entry<F> outEntry : outputEntries) {
                for (List<Entry<F>> inputEntries : inputMap.values()) {
                    for (Entry<F> inEntry : inputEntries) {
                        if (!isSameTarget(inEntry.filter(), outEntry.filter())) {
                            maxTransfer -= channel.transfer(inEntry.filter(), outEntry.filter(), maxTransfer);
                            if (maxTransfer <= 0) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private static <F extends IRoutingFilter> Map<Integer, List<Entry<F>>> collect(MasterRoutingNodeBlockEntity master, RoutingChannel<F> channel, Level level, List<BlockPos> nodes, boolean input) {
        Map<Integer, List<Entry<F>>> map = new TreeMap<>();
        for (BlockPos pos : nodes) {
            if (!level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                continue;
            }
            BlockEntity tile = level.getBlockEntity(pos);
            if (tile == null || !master.isConnectedViaGraph(pos)) {
                continue;
            }
            for (Direction facing : DIRECTIONS) {
                if (!channel.isConnectedOnSide(tile, facing) || !(input ? channel.isInputSide(tile, facing) : channel.isOutputSide(tile, facing))) {
                    continue;
                }
                F filter = input ? channel.getInputFilter(tile, facing) : channel.getOutputFilter(tile, facing);
                if (filter != null) {
                    map.computeIfAbsent(10 - channel.getPriority(tile, facing), k -> new ArrayList<>()).add(new Entry<>(pos, filter));
                }
            }
        }
        return map;
    }

    private static boolean isSameTarget(IRoutingFilter input, IRoutingFilter output) {
        BlockPos inPos = input.getNodePos();
        return inPos != null && inPos.equals(output.getNodePos());
    }
}
