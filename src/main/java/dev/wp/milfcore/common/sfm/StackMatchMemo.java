package dev.wp.milfcore.common.sfm;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public final class StackMatchMemo {
    private static Object pairTracker;
    private static Object pairStack;
    private static int pairFlag;
    private static boolean pairResult;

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

    public static void resetShared() {
        pairTracker = null;
        pairStack = null;
    }

    public static int sharedLookup(Object tracker, Object stack) {
        if (pairTracker == tracker && pairStack == stack && pairFlag == flag(stack) && pairFlag != 0 && ManagerTickScope.active()) {
            return pairResult ? 1 : 0;
        }
        return -1;
    }

    public static void sharedStore(Object tracker, Object stack, boolean value) {
        int flag = flag(stack);
        if (flag != 0 && ManagerTickScope.active()) {
            pairTracker = tracker;
            pairStack = stack;
            pairFlag = flag;
            pairResult = value;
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
