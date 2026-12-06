package dev.wp.milfcore.common.sfm;

import java.util.function.Supplier;

public final class ManagerTickMemo<T> implements Supplier<T> {
    private final Supplier<T> delegate;
    private long epoch = -1;
    private T value;

    public ManagerTickMemo(Supplier<T> delegate) {
        this.delegate = delegate;
    }

    @Override
    public T get() {
        if (!ManagerTickScope.active()) {
            value = null;
            epoch = -1;
            return delegate.get();
        }
        long current = ManagerTickScope.epoch();
        if (epoch != current) {
            value = delegate.get();
            epoch = current;
        }
        return value;
    }
}
