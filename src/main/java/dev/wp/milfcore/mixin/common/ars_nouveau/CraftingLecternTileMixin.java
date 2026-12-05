package dev.wp.milfcore.mixin.common.ars_nouveau;

import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(CraftingLecternTile.class)
public abstract class CraftingLecternTileMixin {
    @ModifyExpressionValue(
            method = "transferToGrid",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getContainerSize()I")
    )
    private int milf$mainInventoryOnly(int size) {
        return Math.min(size, Inventory.INVENTORY_SIZE);
    }

    @WrapOperation(
            method = "transferToGrid",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isSameItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z")
    )
    private boolean milf$matchComponents(ItemStack held, ItemStack candidate, Operation<Boolean> original) {
        return original.call(held, candidate) && ItemStack.isSameItemSameComponents(held, candidate);
    }
}
