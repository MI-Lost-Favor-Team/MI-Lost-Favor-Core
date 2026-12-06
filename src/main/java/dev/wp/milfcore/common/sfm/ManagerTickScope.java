package dev.wp.milfcore.common.sfm;

public final class ManagerTickScope {
    private static Thread owner;
    private static int depth;
    private static long epoch;

    private ManagerTickScope() {
    }

    public static void enter() {
        if (depth++ == 0) {
            owner = Thread.currentThread();
            epoch++;
            StackMatchMemo.resetShared();
        }
    }

    public static void exit() {
        if (--depth == 0) {
            owner = null;
        }
    }

    public static boolean active() {
        return depth > 0 && owner == Thread.currentThread();
    }

    public static long epoch() {
        return epoch;
    }
}
