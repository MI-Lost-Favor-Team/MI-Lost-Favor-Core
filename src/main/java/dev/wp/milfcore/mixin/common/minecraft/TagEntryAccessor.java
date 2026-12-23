package dev.wp.milfcore.mixin.common.minecraft;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("kubejs"))
@Mixin(TagEntry.class)
public interface TagEntryAccessor {
    @Accessor("id")
    ResourceLocation milf$id();

    @Accessor("tag")
    boolean milf$tag();
}
