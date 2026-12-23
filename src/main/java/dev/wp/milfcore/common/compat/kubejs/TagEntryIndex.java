package dev.wp.milfcore.common.compat.kubejs;

import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import dev.wp.milfcore.mixin.common.minecraft.TagEntryAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader.EntryWithSource;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public final class TagEntryIndex {
    private final Map<ResourceLocation, Set<TagWrapper>> byElement = new HashMap<>();

    public TagEntryIndex(TagKubeEvent event) {
        for (TagWrapper wrapper : event.tags.values()) for (EntryWithSource entry : wrapper.entries) note(wrapper, entry);
    }

    public void note(TagWrapper wrapper, EntryWithSource entry) {
        TagEntryAccessor access = (TagEntryAccessor) (Object) entry.entry();
        if (access.milf$tag()) return;
        byElement.computeIfAbsent(access.milf$id(), id -> Collections.newSetFromMap(new IdentityHashMap<>())).add(wrapper);
    }

    public Set<TagWrapper> take(Collection<ResourceLocation> ids) {
        Set<TagWrapper> wrappers = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ResourceLocation id : ids) {
            Set<TagWrapper> found = byElement.remove(id);
            if (found != null) wrappers.addAll(found);
        }
        return wrappers;
    }

    public static boolean element(TagEntry entry, Set<ResourceLocation> ids) {
        TagEntryAccessor access = (TagEntryAccessor) (Object) entry;
        return !access.milf$tag() && ids.contains(access.milf$id());
    }
}
