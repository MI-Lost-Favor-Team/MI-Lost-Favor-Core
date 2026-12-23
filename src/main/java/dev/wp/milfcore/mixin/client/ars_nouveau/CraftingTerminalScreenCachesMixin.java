package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.client.feature.creative.CreativeTabBuildMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(value = CraftingTerminalScreen.class, remap = false)
public abstract class CraftingTerminalScreenCachesMixin {
    @Shadow
    @Final
    private static LoadingCache<StoredItemStack, List<String>> tooltipCache;

    @Shadow
    @Final
    private static LoadingCache<StoredItemStack, String> componentCache;

    @Shadow
    @Final
    private static LoadingCache<StoredItemStack, List<String>> tagCache;

    @Unique
    private static int milf$generation = -1;

    @Unique
    private static boolean milf$advanced;

    @WrapOperation(
            method = "<clinit>",
            remap = false,
            at = @At(value = "INVOKE", target = "Lcom/google/common/cache/CacheBuilder;expireAfterAccess(JLjava/util/concurrent/TimeUnit;)Lcom/google/common/cache/CacheBuilder;", remap = false)
    )
    private static CacheBuilder<Object, Object> milf$keepEntries(CacheBuilder<Object, Object> builder, long duration, TimeUnit unit, Operation<CacheBuilder<Object, Object>> original) {
        return original.call(builder, 5L, TimeUnit.MINUTES).maximumSize(20000L);
    }

    @Inject(method = "updateSearch", at = @At("HEAD"), remap = false)
    private void milf$dropStaleEntries(CallbackInfo ci) {
        int generation = CreativeTabBuildMemo.generation();
        boolean advanced = Minecraft.getInstance().options.advancedItemTooltips;
        if (generation == milf$generation && advanced == milf$advanced) return;
        milf$generation = generation;
        milf$advanced = advanced;
        tooltipCache.invalidateAll();
        componentCache.invalidateAll();
        tagCache.invalidateAll();
    }
}
