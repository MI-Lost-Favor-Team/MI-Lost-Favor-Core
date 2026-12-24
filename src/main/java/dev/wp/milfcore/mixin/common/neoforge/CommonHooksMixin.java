package dev.wp.milfcore.mixin.common.neoforge;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.items.sealed.GearSealing;
import dev.wp.milfcore.common.items.sealed.TomeSealing;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class CommonHooksMixin {
    @ModifyReturnValue(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", at = @At("RETURN"))
    private static ObjectArrayList<ItemStack> milf$sealLoot(ObjectArrayList<ItemStack> loot, ResourceLocation table, ObjectArrayList<ItemStack> generated, LootContext context) {
        if (table != null && !table.getPath().startsWith("blocks/")) {
            TomeSealing.sealLoot(loot, context);
            if (ModList.get().isLoaded("apotheosis")) GearSealing.sealLoot(loot, context);
        }
        return loot;
    }
}
