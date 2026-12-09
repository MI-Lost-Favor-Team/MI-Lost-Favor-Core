package dev.wp.milfcore.mixin.common.relics;

import it.hurts.sskirillss.relics.utils.RelicStacks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Predicate;

@Restriction(require = @Condition("relics"))
@Mixin(value = RelicStacks.Lookup.class, remap = false)
public abstract class RelicStacksLookupMixin {
    @Shadow
    @Final
    private LivingEntity entity;

    @Shadow
    @Final
    private List<?> sources;

    @Inject(method = "select", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$emptySelect(Predicate<?> predicate, CallbackInfoReturnable<RelicStacks> cir) {
        if (this.sources.isEmpty()) {
            cir.setReturnValue(RelicStacksInvoker.milf$create(this.entity, List.of()));
        }
    }
}
