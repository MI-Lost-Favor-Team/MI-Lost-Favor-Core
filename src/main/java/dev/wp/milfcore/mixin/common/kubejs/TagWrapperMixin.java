package dev.wp.milfcore.mixin.common.kubejs;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import dev.wp.milfcore.common.compat.kubejs.TagElementIndexHolder;
import dev.wp.milfcore.common.compat.kubejs.TagEntryIndex;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = TagWrapper.class, remap = false)
public abstract class TagWrapperMixin {
    @WrapMethod(method = "add", remap = false)
    private TagWrapper milf$indexTheAddedEntries(Object[] filters, Operation<TagWrapper> original) {
        TagWrapper wrapper = (TagWrapper) (Object) this;
        TagEntryIndex index = wrapper.event instanceof TagElementIndexHolder holder ? holder.milf$entryIndex(false) : null;
        if (index == null) return original.call((Object) filters);
        int before = wrapper.entries.size();
        try {
            return original.call((Object) filters);
        } finally {
            for (int i = before; i < wrapper.entries.size(); i++) index.note(wrapper, wrapper.entries.get(i));
        }
    }
}
