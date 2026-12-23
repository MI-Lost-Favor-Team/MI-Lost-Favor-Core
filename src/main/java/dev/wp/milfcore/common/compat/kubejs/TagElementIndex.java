package dev.wp.milfcore.common.compat.kubejs;

import dev.latvian.mods.kubejs.server.tag.TagEventFilter;
import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader.EntryWithSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TagElementIndex {
    public static volatile boolean enabled = true;

    private static final String SOURCE = "KubeJS Custom Tags";

    private final ResourceLocation[] ids;
    private final String[] strings;
    private final Map<String, int[]> byNamespace = new HashMap<>();
    private final Map<String, int[]> byPattern = new HashMap<>();

    public TagElementIndex(TagKubeEvent event) {
        List<ResourceLocation> list = new ArrayList<>(event.getElementIds());
        this.ids = list.toArray(new ResourceLocation[0]);
        this.strings = new String[ids.length];
        Map<String, List<Integer>> namespaces = new HashMap<>();
        for (int i = 0; i < ids.length; i++) {
            strings[i] = ids[i].toString();
            namespaces.computeIfAbsent(ids[i].getNamespace(), key -> new ArrayList<>()).add(i);
        }
        namespaces.forEach((namespace, positions) -> byNamespace.put(namespace, positions.stream().mapToInt(Integer::intValue).toArray()));
    }

    public static int scan(TagWrapper wrapper, TagEventFilter filter) {
        int count = 0;
        for (ResourceLocation id : wrapper.event.getElementIds()) {
            if (!filter.testElementId(id)) continue;
            wrapper.entries.add(new EntryWithSource(TagEntry.element(id), SOURCE));
            count++;
        }
        return count;
    }

    public int addNamespace(TagWrapper wrapper, String namespace) {
        return add(wrapper, byNamespace.get(namespace));
    }

    public int addPattern(TagWrapper wrapper, Pattern pattern) {
        String key = pattern.flags() + ":" + pattern.pattern();
        int[] matches = byPattern.get(key);
        if (matches == null) {
            Matcher matcher = pattern.matcher("");
            int[] found = new int[16];
            int count = 0;
            for (int i = 0; i < strings.length; i++) {
                if (!matcher.reset(strings[i]).find()) continue;
                if (count == found.length) found = java.util.Arrays.copyOf(found, count * 2);
                found[count++] = i;
            }
            matches = java.util.Arrays.copyOf(found, count);
            byPattern.put(key, matches);
        }
        return add(wrapper, matches);
    }

    private int add(TagWrapper wrapper, int[] positions) {
        if (positions == null) return 0;
        for (int position : positions) wrapper.entries.add(new EntryWithSource(TagEntry.element(ids[position]), SOURCE));
        return positions.length;
    }
}
