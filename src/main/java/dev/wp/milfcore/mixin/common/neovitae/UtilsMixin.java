package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.util.Utils;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = Utils.class, remap = false)
public abstract class UtilsMixin {
    @ModifyArg(
            method = "insertStackIntoTile(Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/items/IItemHandler;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/util/Utils;insertStackIntoTile(Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/items/IItemHandler;Z)Lnet/minecraft/world/item/ItemStack;"),
            index = 2,
            remap = false
    )
    private static boolean milf$mergeBeforeNewStack(boolean doCleanly) {
        return true;
    }
}
