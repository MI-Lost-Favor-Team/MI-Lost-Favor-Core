package dev.wp.milfcore.common.compat.sfm;

import ca.teamdman.sfm.common.program.LimitedOutputSlot;

import java.util.Iterator;
import java.util.NoSuchElementException;

@SuppressWarnings("rawtypes")
public final class FilteringOutputIterator implements Iterator<LimitedOutputSlot> {
    private final Iterator<LimitedOutputSlot> underlying;
    private final Object item;
    private LimitedOutputSlot peeked;
    private LimitedOutputSlot lastReturned;
    private boolean removedLast;
    private boolean needsFirstVisit = true;

    public FilteringOutputIterator(Iterator<LimitedOutputSlot> underlying, Object item) {
        this.underlying = underlying;
        this.item = item;
    }

    @Override
    public boolean hasNext() {
        if (peeked != null) {
            return true;
        }
        if (lastReturned != null) {
            if (!removedLast) {
                needsFirstVisit = false;
            }
            lastReturned = null;
        }
        while (underlying.hasNext()) {
            LimitedOutputSlot slot = underlying.next();
            if (needsFirstVisit) {
                peeked = slot;
                return true;
            }
            Object only = ((OutputSlotFilter) slot).milf$only();
            if (only == null || only == item) {
                peeked = slot;
                return true;
            }
        }
        return false;
    }

    @Override
    public LimitedOutputSlot next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        LimitedOutputSlot slot = peeked;
        peeked = null;
        lastReturned = slot;
        removedLast = false;
        return slot;
    }

    @Override
    public void remove() {
        underlying.remove();
        removedLast = true;
    }
}
