package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.server.tag.TagEventFilter;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import dev.wp.milfcore.common.compat.kubejs.TagElementIndex;
import dev.wp.milfcore.common.compat.kubejs.TagElementIndexHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = TagEventFilter.RegEx.class, remap = false)
public abstract class TagEventFilterRegExMixin {
    public int add(TagWrapper wrapper) {
        TagEventFilter.RegEx self = (TagEventFilter.RegEx) (Object) this;
        if (!TagElementIndex.enabled) return TagElementIndex.scan(wrapper, self);
        return ((TagElementIndexHolder) wrapper.event).milf$elementIndex().addPattern(wrapper, self.pattern());
    }
}
