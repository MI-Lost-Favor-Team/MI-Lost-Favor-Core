package dev.wp.milfcore.mixin.common.thaumaturge;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Restriction(require = @Condition("thaumaturge"))
@Mixin(Entity.class)
public interface EntityTagsAccessor {
    @Accessor("tags")
    Set<String> milf$tags();
}
