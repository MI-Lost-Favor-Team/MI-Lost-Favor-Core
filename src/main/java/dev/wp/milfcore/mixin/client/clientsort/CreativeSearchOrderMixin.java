package dev.wp.milfcore.mixin.client.clientsort;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.terminalmc.clientsort.client.order.CreativeSearchOrder;
import dev.wp.milfcore.client.compat.clientsort.IndexedStackPositions;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Restriction(require = @Condition("clientsort"))
@Mixin(value = CreativeSearchOrder.class, remap = false)
public abstract class CreativeSearchOrderMixin {
    @WrapOperation(
            method = "<clinit>",
            remap = false,
            at = @At(value = "NEW", target = "Lit/unimi/dsi/fastutil/objects/Object2IntOpenHashMap;", remap = false)
    )
    private static Object2IntOpenHashMap milf$indexedMap(Operation<Object2IntOpenHashMap> original) {
        return new IndexedStackPositions();
    }

    @ModifyArg(
            method = "refreshStackPositionMap",
            remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTabs;tryRebuildTabContents(Lnet/minecraft/world/flag/FeatureFlagSet;ZLnet/minecraft/core/HolderLookup$Provider;)Z"),
            index = 1
    )
    private static boolean milf$sameParametersAsTheCreativeScreen(boolean permissions) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.options.operatorItemsTab().get() && minecraft.player.canUseGameMasterBlocks();
    }
}
