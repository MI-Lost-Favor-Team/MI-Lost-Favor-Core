package dev.wp.milfcore.client.compat.clientsort;

import dev.terminalmc.clientsort.client.order.StackMatcher;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class IndexedStackPositions extends Object2IntOpenHashMap<StackMatcher> {
    private final Map<Item, Bucket> buckets = new HashMap<>();
    private int count;

    private static final class Entry {
        final StackMatcher key;
        final DataComponentMap components;
        int value;

        Entry(StackMatcher key, DataComponentMap components, int value) {
            this.key = key;
            this.components = components;
            this.value = value;
        }
    }

    private static final class Bucket {
        final List<Entry> entries = new ArrayList<>();
        final Map<TypedDataComponent<?>, List<Entry>> index = new HashMap<>();
    }

    private static DataComponentMap componentsOf(StackMatcher matcher) {
        return ((MatcherComponents) (Object) matcher).milf$components();
    }

    private static boolean subset(DataComponentMap needle, DataComponentMap haystack) {
        for (TypedDataComponent<?> component : needle) if (!component.value().equals(haystack.get(component.type()))) return false;
        return true;
    }

    private Entry find(StackMatcher matcher) {
        Bucket bucket = buckets.get(matcher.item);
        if (bucket == null || bucket.entries.isEmpty()) return null;
        DataComponentMap needle = componentsOf(matcher);
        if (needle == null) return bucket.entries.get(0);
        List<Entry> candidates = null;
        for (TypedDataComponent<?> component : needle) {
            List<Entry> list = bucket.index.get(component);
            if (list == null) return null;
            if (candidates == null || list.size() < candidates.size()) candidates = list;
        }
        if (candidates == null) return bucket.entries.get(0);
        for (Entry entry : candidates) if (subset(needle, entry.components)) return entry;
        return null;
    }

    @Override
    public int put(StackMatcher matcher, int value) {
        Entry existing = find(matcher);
        if (existing != null) {
            int old = existing.value;
            existing.value = value;
            return old;
        }
        DataComponentMap components = componentsOf(matcher);
        Entry entry = new Entry(matcher, components, value);
        Bucket bucket = buckets.computeIfAbsent(matcher.item, item -> new Bucket());
        bucket.entries.add(entry);
        if (components != null) for (TypedDataComponent<?> component : components) bucket.index.computeIfAbsent(component, key -> new ArrayList<>()).add(entry);
        count++;
        return defRetValue;
    }

    @Override
    public int getOrDefault(Object key, int defaultValue) {
        if (!(key instanceof StackMatcher matcher)) return defaultValue;
        Entry entry = find(matcher);
        return entry == null ? defaultValue : entry.value;
    }

    @Override
    public int getInt(Object key) {
        return getOrDefault(key, defRetValue);
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof StackMatcher matcher && find(matcher) != null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public void clear() {
        buckets.clear();
        count = 0;
    }
}
