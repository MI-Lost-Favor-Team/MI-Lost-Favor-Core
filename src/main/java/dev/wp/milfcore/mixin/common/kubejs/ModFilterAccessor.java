package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.recipe.filter.ModFilter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = ModFilter.class, remap = false)
public interface ModFilterAccessor {
    @Accessor(value = "mod", remap = false)
    String milf$mod();
}
