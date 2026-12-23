package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.recipe.filter.OutputFilter;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = OutputFilter.class, remap = false)
public interface OutputFilterAccessor {
    @Accessor(value = "match", remap = false)
    ReplacementMatchInfo milf$match();
}
