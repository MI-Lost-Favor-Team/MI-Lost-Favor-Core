package dev.wp.milfcore.mixin.common.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.contents.loot.modifiers.SpecialLootModifier;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("enigmaticlegacyplus"))
@Mixin(value = SpecialLootModifier.class, remap = false)
public abstract class SpecialLootModifierMixin {
    @WrapOperation(
            method = "doApply",
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;set(ILjava/lang/Object;)Ljava/lang/Object;")
    )
    private Object milf$addInsteadOfReplace(ObjectArrayList<ItemStack> loot, int index, Object stack, Operation<Object> original) {
        loot.add((ItemStack) stack);
        return null;
    }
}
