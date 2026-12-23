package dev.wp.milfcore.mixin.common.minecraft;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Restriction(require = @Condition("placebo"))
@Mixin(PotionBrewing.class)
public interface PotionBrewingAccessor {
    @Accessor("potionMixes")
    List<?> milf$potionMixes();

    @Accessor("potionMixes")
    @Mutable
    void milf$setPotionMixes(List<?> mixes);

    @Accessor("containerMixes")
    List<?> milf$containerMixes();

    @Accessor("containerMixes")
    @Mutable
    void milf$setContainerMixes(List<?> mixes);
}
