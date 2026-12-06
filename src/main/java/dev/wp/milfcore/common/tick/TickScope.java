package dev.wp.milfcore.common.tick;

import java.util.concurrent.atomic.AtomicLong;

public final class TickScope {
    private static final AtomicLong EPOCHS = new AtomicLong();
    private static final ThreadLocal<State> STATE = ThreadLocal.withInitial(State::new);

    private TickScope() {
    }

    public static final class State {
        int depth;
        long epoch;

        public long epoch() {
            return epoch;
        }
        public Object pairTracker;
        public Object pairStack;
        public int pairFlag;
        public boolean pairResult;
    }

    public static State state() {
        return STATE.get();
    }

    public static void enter() {
        State state = STATE.get();
        if (state.depth++ == 0) {
            state.epoch = EPOCHS.incrementAndGet();
            state.pairTracker = null;
            state.pairStack = null;
        }
    }

    public static void exit() {
        State state = STATE.get();
        if (--state.depth == 0) {
            state.epoch = 0;
            state.pairTracker = null;
            state.pairStack = null;
        }
    }

    public static boolean active() {
        return STATE.get().depth > 0;
    }

    public static long epoch() {
        return STATE.get().epoch;
    }
}
