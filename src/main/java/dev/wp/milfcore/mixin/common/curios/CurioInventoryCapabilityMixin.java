package dev.wp.milfcore.mixin.common.curios;

import dev.wp.milfcore.common.compat.curios.CurioKeys;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Restriction(require = @Condition("curios"))
@Mixin(value = CurioInventoryCapability.class, remap = false)
public abstract class CurioInventoryCapabilityMixin {
    @Shadow
    public abstract Optional<SlotResult> findFirstCurio(Predicate<ItemStack> filter, String cacheKey);

    @Shadow
    public abstract List<SlotResult> findCurios(Predicate<ItemStack> filter, boolean includeInactive, String cacheKey);

    @Inject(method = "findFirstCurio(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$cachedItemKey(Item item, CallbackInfoReturnable<Optional<SlotResult>> cir) {
        cir.setReturnValue(this.findFirstCurio(stack -> stack.getItem() == item, CurioKeys.of(item)));
    }

    @Inject(method = "findCurios(Lnet/minecraft/world/item/Item;)Ljava/util/List;", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$cachedItemKeyAll(Item item, CallbackInfoReturnable<List<SlotResult>> cir) {
        cir.setReturnValue(this.findCurios(stack -> stack.getItem() == item, false, CurioKeys.of(item)));
    }
}
