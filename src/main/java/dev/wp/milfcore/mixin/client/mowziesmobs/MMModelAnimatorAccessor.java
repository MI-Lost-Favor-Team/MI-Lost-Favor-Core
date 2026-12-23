package dev.wp.milfcore.mixin.client.mowziesmobs;

import com.bobmowzie.mowziesmobs.client.model.tools.MMModelAnimator;
import com.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("mowziesmobs"))
@Mixin(value = MMModelAnimator.class, remap = false)
public interface MMModelAnimatorAccessor {
    @Accessor(value = "entity", remap = false)
    void milf$setEntity(IAnimatedEntity entity);
}
