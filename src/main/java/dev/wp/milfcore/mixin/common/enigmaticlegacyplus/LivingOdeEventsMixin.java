package dev.wp.milfcore.mixin.common.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.contents.item.books.LivingOde;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("enigmaticlegacyplus"))
@Mixin(value = LivingOde.Events.class, remap = false)
public abstract class LivingOdeEventsMixin {
    @ModifyExpressionValue(
            method = "isProtectedAnimal",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lauviotre/enigmatic/legacy/contents/item/books/LivingOde;containInList(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private static boolean milf$protectOnlyListed(boolean listed) {
        return !listed;
    }

    @WrapOperation(
            method = "onDamageIncoming",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lauviotre/enigmatic/legacy/contents/item/books/LivingOde;addBlackList(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V"
            )
    )
    private static void milf$removeFromListOnHit(ItemStack stack, LivingEntity target, Operation<Void> original) {
        LivingOde.removeFromList(stack, target);
    }
}
