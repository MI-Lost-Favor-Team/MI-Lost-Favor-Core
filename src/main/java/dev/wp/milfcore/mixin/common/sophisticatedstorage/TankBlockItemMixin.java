package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import dev.wp.milfcore.common.compat.sophisticatedstorage.TankComponents;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankBlockItem.class, remap = false)
public abstract class TankBlockItemMixin {
    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void milf$trim(ItemStack stack, Level level, Entity entity, int itemSlot, boolean selected, CallbackInfo ci) {
        if (!level.isClientSide) TankComponents.trim(stack);
    }
}
