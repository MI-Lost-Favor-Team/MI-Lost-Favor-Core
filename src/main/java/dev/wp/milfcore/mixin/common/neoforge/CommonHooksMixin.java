package dev.wp.milfcore.mixin.common.neoforge;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.items.sealed.GearSealing;
import dev.wp.milfcore.common.items.sealed.TomeSealing;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class CommonHooksMixin {
    @WrapMethod(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;")
    private static ObjectArrayList<ItemStack> milf$sealLoot(ResourceLocation table, ObjectArrayList<ItemStack> generated, LootContext context, Operation<ObjectArrayList<ItemStack>> original) {
        ObjectArrayList<ItemStack> loot = original.call(table, generated, context);
        if (table != null && !table.getPath().startsWith("blocks/")) {
            TomeSealing.sealLoot(loot, context);
            if (ModList.get().isLoaded("apotheosis")) {
                GearSealing.sealLoot(loot, context);
            }
        }
        return loot;
    }
}
