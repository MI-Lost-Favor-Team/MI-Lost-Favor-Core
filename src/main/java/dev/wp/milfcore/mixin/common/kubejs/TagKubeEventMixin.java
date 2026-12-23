package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.server.tag.TagEventFilter;
import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import dev.wp.milfcore.common.compat.kubejs.TagElementIndex;
import dev.wp.milfcore.common.compat.kubejs.TagElementIndexHolder;
import dev.wp.milfcore.common.compat.kubejs.TagEntryIndex;
import dev.wp.milfcore.mixin.common.minecraft.TagEntryAccessor;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.util.ExtraCodecs.TagOrElementLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = TagKubeEvent.class, remap = false)
public abstract class TagKubeEventMixin implements TagElementIndexHolder {
    @Unique
    private TagElementIndex milf$index;

    @Unique
    private TagEntryIndex milf$entries;

    @Override
    public TagElementIndex milf$elementIndex() {
        if (milf$index == null) milf$index = new TagElementIndex((TagKubeEvent) (Object) this);
        return milf$index;
    }

    @Override
    public TagEntryIndex milf$entryIndex(boolean create) {
        if (milf$entries == null && create) milf$entries = new TagEntryIndex((TagKubeEvent) (Object) this);
        return milf$entries;
    }

    @Inject(method = "removeAllTagsFrom", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$removeThroughTheEntryIndex(Object[] ids, CallbackInfo ci) {
        if (!TagElementIndex.enabled) return;
        TagKubeEvent event = (TagKubeEvent) (Object) this;
        TagEventFilter filter = TagEventFilter.unwrap(event, ids);
        Set<ResourceLocation> plain = new HashSet<>();
        List<TagEventFilter> others = new ArrayList<>();
        if (filter instanceof TagEventFilter.Or or) {
            for (TagEventFilter child : or.filters()) {
                if (child instanceof TagEventFilter.ID id) plain.add(id.id());
                else others.add(child);
            }
        } else if (filter instanceof TagEventFilter.ID id) plain.add(id.id());
        else others.add(filter);
        Collection<TagWrapper> wrappers = others.isEmpty() ? milf$entryIndex(true).take(plain) : event.tags.values();
        for (TagWrapper wrapper : wrappers) wrapper.entries.removeIf(proxy -> milf$matches(plain, others, proxy.entry()));
        ci.cancel();
    }

    @Unique
    private static boolean milf$matches(Set<ResourceLocation> plain, List<TagEventFilter> others, TagEntry entry) {
        if (TagEntryIndex.element(entry, plain)) return true;
        if (others.isEmpty()) return false;
        TagEntryAccessor access = (TagEntryAccessor) (Object) entry;
        ResourceLocation id = access.milf$id();
        boolean tag = access.milf$tag();
        TagOrElementLocation element = null;
        for (TagEventFilter filter : others) {
            if (filter instanceof TagEventFilter.RegEx || filter instanceof TagEventFilter.Namespace) {
                if (!tag && filter.testElementId(id)) return true;
                continue;
            }
            if (element == null) element = new TagOrElementLocation(id, tag);
            if (filter.testTagOrElementLocation(element)) return true;
        }
        return false;
    }
}
