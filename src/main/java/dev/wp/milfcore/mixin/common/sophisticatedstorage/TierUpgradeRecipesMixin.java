package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedstorage.crafting.StorageTierUpgradeRecipe;
import net.p3pp3rf1y.sophisticatedstorage.crafting.StorageTierUpgradeShapelessRecipe;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = {StorageTierUpgradeRecipe.class, StorageTierUpgradeShapelessRecipe.class}, remap = false)
public abstract class TierUpgradeRecipesMixin {
    @WrapOperation(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;has(Ljava/util/function/Supplier;)Z")
    )
    private boolean milf$skipItemContentsForTanks(ItemStack stack, Supplier<? extends DataComponentType<?>> type, Operation<Boolean> original) {
        return !(stack.getItem() instanceof TankBlockItem) && original.call(stack, type);
    }
}
