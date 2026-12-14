package dev.wp.milfcore.mixin.common.clavis;

import it.hurts.shatterbyte.clavis.common.data.Lock;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("clavis"))
@Mixin(value = Lock.class, remap = false)
public interface LockAccessor {
    @Accessor("type")
    ResourceLocation milf$type();
}
