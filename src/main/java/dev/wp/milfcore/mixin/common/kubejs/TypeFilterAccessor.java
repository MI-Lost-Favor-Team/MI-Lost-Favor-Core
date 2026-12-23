package dev.wp.milfcore.mixin.common.kubejs;

import dev.latvian.mods.kubejs.recipe.filter.TypeFilter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("kubejs"))
@Mixin(value = TypeFilter.class, remap = false)
public interface TypeFilterAccessor {
    @Accessor(value = "type", remap = false)
    ResourceKey<RecipeSerializer<?>> milf$type();
}
