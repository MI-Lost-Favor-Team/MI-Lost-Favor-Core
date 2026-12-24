package dev.wp.milfcore.mixin.common.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(CraftingLecternTile.class)
public abstract class CraftingLecternTileMixin {
    @Shadow
    public Map<Item, Long> itemCounts;

    @Shadow
    public abstract Map<StoredItemStack, Long> getStacks(String tabName);

    @Inject(method = "transferToGrid", at = @At("HEAD"))
    private void milf$countPerItem(Player player, ItemStack[][] ingredients, String tab, CallbackInfo ci) {
        Map<Item, Long> counts = new HashMap<>();
        getStacks(tab).forEach((stored, count) -> counts.merge(stored.getStack().getItem(), count, Long::sum));
        this.itemCounts = counts;
    }

    @WrapOperation(
            method = "craft",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingItem(Lnet/minecraft/world/item/ItemStack;)I")
    )
    private int milf$keptStaysFromInventory(Inventory inventory, ItemStack used, Operation<Integer> original, @Local(ordinal = 2) ItemStack remainder) {
        return ItemStack.isSameItemSameComponents(used, remainder) ? -1 : original.call(inventory, used);
    }

    @WrapOperation(
            method = "craft",
            at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/block/tile/CraftingLecternTile;pullStack(Lcom/hollingsworth/arsnouveau/client/container/StoredItemStack;ILjava/lang/String;)Lcom/hollingsworth/arsnouveau/client/container/StoredItemStack;")
    )
    private StoredItemStack milf$keptStaysFromStorage(CraftingLecternTile lectern, StoredItemStack used, int max, String tab,
                                                     Operation<StoredItemStack> original, @Local(ordinal = 2) ItemStack remainder) {
        return ItemStack.isSameItemSameComponents(used.getStack(), remainder) ? null : original.call(lectern, used, max, tab);
    }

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
