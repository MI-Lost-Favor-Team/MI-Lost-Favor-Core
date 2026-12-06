package dev.wp.milfcore.common.tick;

import java.util.function.Supplier;

public final class TickMemo<T> implements Supplier<T> {
    private record Entry<T>(long epoch, T value) {
    }

    private final Supplier<T> delegate;
    private volatile Entry<T> entry;

    public TickMemo(Supplier<T> delegate) {
        this.delegate = delegate;
    }

    @Override
    public T get() {
        TickScope.State state = TickScope.state();
        if (state.epoch == 0) {
            return delegate.get();
        }
        long current = state.epoch;
        Entry<T> cached = entry;
        if (cached != null && cached.epoch() == current) {
            return cached.value();
        }
        T value = delegate.get();
        entry = new Entry<>(current, value);
        return value;
    }
}
