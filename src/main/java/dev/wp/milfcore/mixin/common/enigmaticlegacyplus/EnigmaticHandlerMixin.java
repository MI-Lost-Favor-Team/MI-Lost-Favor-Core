package dev.wp.milfcore.mixin.common.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

@Restriction(require = {@Condition("enigmaticlegacyplus"), @Condition("curios")})
@Mixin(value = EnigmaticHandler.class, remap = false)
public interface EnigmaticHandlerMixin {
    @Inject(method = "hasCurio", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$noCuriosNoCurio(LivingEntity entity, ItemLike item, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && CuriosApi.getEntitySlots(entity).isEmpty()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getCurio", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$noCuriosNoStack(LivingEntity entity, ItemLike item, CallbackInfoReturnable<ItemStack> cir) {
        if (entity != null && CuriosApi.getEntitySlots(entity).isEmpty()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
