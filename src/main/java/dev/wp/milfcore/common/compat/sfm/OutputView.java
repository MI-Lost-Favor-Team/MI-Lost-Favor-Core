package dev.wp.milfcore.common.compat.sfm;

import ca.teamdman.sfm.common.program.LimitedOutputSlot;

import java.util.ArrayDeque;
import it.unimi.dsi.fastutil.ints.IntArrayList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@SuppressWarnings("rawtypes")
public final class OutputView {
    private final ArrayDeque<LimitedOutputSlot> deque;
    private final LimitedOutputSlot[] slots;
    private final int[] nextAlive;
    private final int[] runEnd;
    private final Object[][] runTrackers;
    private final boolean filtered;
    private final Map<Object, int[]> candidates = new IdentityHashMap<>();

    public OutputView(ArrayDeque<LimitedOutputSlot> deque) {
        this.deque = deque;
        this.slots = deque.toArray(new LimitedOutputSlot[0]);
        int n = slots.length;
        this.nextAlive = new int[n + 1];
        this.runEnd = new int[n];
        this.runTrackers = new Object[n][];
        boolean anyFiltered = false;
        for (int i = 0; i <= n; i++) nextAlive[i] = i;
        int i = 0;
        while (i < n) {
            anyFiltered |= ((OutputSlotFilter) slots[i]).milf$only() != null;
            Object bulk = ((BulkOutputSlot) slots[i]).milf$bulk();
            if (bulk == null) {
                runEnd[i] = i + 1;
                i++;
                continue;
            }
            int end = i + 1;
            List<Object> trackers = new ArrayList<>(2);
            trackers.add(slots[i].tracker);
            while (end < n && ((BulkOutputSlot) slots[end]).milf$bulk() == bulk) {
                anyFiltered |= ((OutputSlotFilter) slots[end]).milf$only() != null;
                if (!containsIdentity(trackers, slots[end].tracker)) trackers.add(slots[end].tracker);
                end++;
            }
            Object[] shared = trackers.toArray();
            for (int j = i; j < end; j++) {
                runEnd[j] = end;
                runTrackers[j] = shared;
            }
            i = end;
        }
        this.filtered = anyFiltered;
    }

    public Iterator<LimitedOutputSlot> iterator(Object item) {
        return new Cursor(filtered ? item : null);
    }

    private int alive(int i) {
        int root = i;
        while (nextAlive[root] != root) root = nextAlive[root];
        while (nextAlive[i] != root) {
            int next = nextAlive[i];
            nextAlive[i] = root;
            i = next;
        }
        return root;
    }

    private int[] candidates(Object item) {
        int[] found = candidates.get(item);
        if (found != null) return found;
        IntArrayList list = new IntArrayList();
        for (int i = alive(0); i < slots.length; i = alive(i + 1)) {
            Object only = ((OutputSlotFilter) slots[i]).milf$only();
            if (only == null || only == item) list.add(i);
        }
        found = list.toIntArray();
        candidates.put(item, found);
        return found;
    }

    private static boolean containsIdentity(List<Object> list, Object value) {
        for (Object element : list) if (element == value) return true;
        return false;
    }

    private final class Cursor implements Iterator<LimitedOutputSlot> {
        private final Object item;
        private final List<Object> visited = new ArrayList<>(4);
        private int position;
        private int peeked = -1;
        private int lastReturned = -1;
        private boolean removedLast;
        private boolean needsFirstVisit = true;
        private int[] list;
        private int listed;

        private Cursor(Object item) {
            this.item = item;
        }

        @Override
        public boolean hasNext() {
            if (peeked >= 0) return true;
            if (lastReturned >= 0) {
                if (!removedLast) {
                    needsFirstVisit = false;
                    LimitedOutputSlot slot = slots[lastReturned];
                    Object bulk = ((BulkOutputSlot) slot).milf$bulk();
                    if (bulk != null && !visited(bulk, slot.tracker)) {
                        visited.add(bulk);
                        visited.add(slot.tracker);
                    }
                }
                lastReturned = -1;
            }
            int i = alive(position);
            boolean indexed = item != null && !needsFirstVisit;
            if (indexed && list == null) {
                list = candidates(item);
                int found = Arrays.binarySearch(list, i);
                listed = found >= 0 ? found : -found - 1;
            }
            while (i < slots.length) {
                if (indexed) {
                    while (listed < list.length && list[listed] < i) listed++;
                    if (listed == list.length) {
                        i = slots.length;
                        break;
                    }
                    if (list[listed] != i) {
                        i = alive(list[listed]);
                        continue;
                    }
                }
                LimitedOutputSlot slot = slots[i];
                Object bulk = ((BulkOutputSlot) slot).milf$bulk();
                if (bulk != null && visited(bulk, slot.tracker)) {
                    i = alive(allVisited(bulk, runTrackers[i]) ? runEnd[i] : i + 1);
                    continue;
                }
                if (indexed) {
                    Object only = ((OutputSlotFilter) slot).milf$only();
                    if (only != null && only != item) {
                        i = alive(i + 1);
                        continue;
                    }
                }
                peeked = i;
                return true;
            }
            position = i;
            return false;
        }

        @Override
        public LimitedOutputSlot next() {
            if (!hasNext()) throw new NoSuchElementException();
            lastReturned = peeked;
            position = peeked + 1;
            peeked = -1;
            removedLast = false;
            return slots[lastReturned];
        }

        @Override
        public void remove() {
            if (lastReturned < 0 || removedLast) throw new IllegalStateException();
            nextAlive[lastReturned] = lastReturned + 1;
            deque.removeFirstOccurrence(slots[lastReturned]);
            removedLast = true;
        }

        private boolean allVisited(Object bulk, Object[] trackers) {
            for (Object tracker : trackers) if (!visited(bulk, tracker)) return false;
            return true;
        }

        private boolean visited(Object bulk, Object tracker) {
            for (int i = 0; i < visited.size(); i += 2) if (visited.get(i) == bulk && visited.get(i + 1) == tracker) return true;
            return false;
        }
    }
}
