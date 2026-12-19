package dev.wp.milfcore.common.compat.sophisticatedcore;

import ca.teamdman.sfm.common.program.LimitedInputSlot;
import ca.teamdman.sfm.common.program.LimitedOutputSlot;
import dev.wp.milfcore.common.compat.sfm.BulkOutputSlot;
import net.minecraft.core.BlockPos;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("rawtypes")
public final class SfmBulkTargets {
    private SfmBulkTargets() {
    }

    public static boolean assign(Collection<LimitedInputSlot> inputs, Collection<LimitedOutputSlot> outputs) {
        Map<Object, Object> unwrapped = new IdentityHashMap<>();
        Set<Object> inputTargets = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<BlockPos> inputPositions = new HashSet<>();
        for (LimitedInputSlot slot : inputs) {
            IItemHandlerSimpleInserter target = BulkInsert.cachedTarget(unwrapped, slot.handler);
            if (target != null) {
                inputTargets.add(target);
            }
            inputPositions.add(slot.pos);
        }
        Map<Object, BulkTarget> states = new IdentityHashMap<>();
        boolean any = false;
        for (LimitedOutputSlot slot : outputs) {
            IItemHandlerSimpleInserter target = BulkInsert.cachedTarget(unwrapped, slot.handler);
            if (target == null || inputTargets.contains(target) || linkedToInput(target, inputPositions)) {
                continue;
            }
            ((BulkOutputSlot) slot).milf$setBulk(states.computeIfAbsent(target, t -> new BulkTarget((IItemHandlerSimpleInserter) t, true)));
            any = true;
        }
        return any;
    }

    private static boolean linkedToInput(IItemHandlerSimpleInserter target, Set<BlockPos> inputPositions) {
        if (!(target instanceof ControllerBlockEntityBase controller)) {
            return false;
        }
        for (BlockPos pos : inputPositions) {
            if (controller.isStorageConnected(pos)) {
                return true;
            }
        }
        return false;
    }
}
