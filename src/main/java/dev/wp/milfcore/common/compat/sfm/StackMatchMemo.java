package dev.wp.milfcore.common.compat.sfm;

import dev.wp.milfcore.common.util.TickScope;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public final class StackMatchMemo {
    private Object stack;
    private int flag;
    private boolean result;

    public static int flag(Object stack) {
        if (stack instanceof ItemStack item) {
            return item.isEmpty() ? 1 : 2;
        }
        if (stack instanceof FluidStack fluid) {
            return fluid.isEmpty() ? 1 : 2;
        }
        return 0;
    }

    public static int sharedLookup(Object tracker, Object stack) {
        TickScope.State state = TickScope.state();
        if (state.epoch() == 0) {
            return -1;
        }
        if (state.pairTracker == tracker && state.pairStack == stack && state.pairFlag != 0 && state.pairFlag == flag(stack)) {
            return state.pairResult ? 1 : 0;
        }
        return -1;
    }

    public static void sharedStore(Object tracker, Object stack, boolean value) {
        int flag = flag(stack);
        TickScope.State state = TickScope.state();
        if (flag != 0 && state.epoch() != 0) {
            state.pairTracker = tracker;
            state.pairStack = stack;
            state.pairFlag = flag;
            state.pairResult = value;
        }
    }

    public void reset() {
        stack = null;
    }

    public int lookup(Object candidate) {
        if (stack == candidate && stack != null && flag == flag(candidate)) {
            return result ? 1 : 0;
        }
        return -1;
    }

    public void store(Object candidate, boolean value) {
        int candidateFlag = flag(candidate);
        if (candidateFlag != 0) {
            stack = candidate;
            flag = candidateFlag;
            result = value;
        }
    }
}
