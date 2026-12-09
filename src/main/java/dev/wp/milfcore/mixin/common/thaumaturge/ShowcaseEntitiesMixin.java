package dev.wp.milfcore.mixin.common.thaumaturge;

import com.leclowndu93150.thaumaturge.server.command.admin.ShowcaseEntities;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("thaumaturge"))
@Mixin(value = ShowcaseEntities.class, remap = false)
public abstract class ShowcaseEntitiesMixin {
    @Inject(method = "isDisplay", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$untaggedUnnamedIsNoDisplay(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.getCustomName() == null && ((EntityTagsAccessor) entity).milf$tags().isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
