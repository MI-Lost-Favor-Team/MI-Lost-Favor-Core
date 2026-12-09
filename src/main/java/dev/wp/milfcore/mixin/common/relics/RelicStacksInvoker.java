package dev.wp.milfcore.mixin.common.relics;

import it.hurts.sskirillss.relics.utils.RelicStacks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Restriction(require = @Condition("relics"))
@Mixin(value = RelicStacks.class, remap = false)
public interface RelicStacksInvoker {
    @Invoker("<init>")
    static RelicStacks milf$create(LivingEntity entity, List<RelicStacks.Entry> entries) {
        throw new AssertionError();
    }
}
