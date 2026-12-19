package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.util.Utils;
import dev.wp.milfcore.common.compat.sophisticatedcore.BulkInsert;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = {@Condition("neovitae"), @Condition("sophisticatedcore")})
@Mixin(value = Utils.class, remap = false)
public abstract class UtilsSophisticatedMixin {
    @Inject(
            method = "insertStackIntoTile(Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/items/IItemHandler;Z)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void milf$bulkInsert(ItemStack stack, IItemHandler handler, boolean doCleanly, CallbackInfoReturnable<ItemStack> cir) {
        if (stack.isEmpty()) {
            return;
        }
        IItemHandlerSimpleInserter target = BulkInsert.target(handler);
        if (target != null) {
            cir.setReturnValue(BulkInsert.insert(target, stack));
        }
    }
}
