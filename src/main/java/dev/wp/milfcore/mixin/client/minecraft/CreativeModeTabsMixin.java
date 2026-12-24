package dev.wp.milfcore.mixin.client.minecraft;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import dev.wp.milfcore.client.feature.creative.CreativeTabBuildMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("clientsort"))
@Mixin(CreativeModeTabs.class)
public abstract class CreativeModeTabsMixin {
    @Inject(method = "buildAllTabContents", at = @At("HEAD"), cancellable = true)
    private static void milf$skipUnchanged(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci, @Share("generation") LocalIntRef generation) {
        if (CreativeTabBuildMemo.unchanged(parameters)) ci.cancel();
        else generation.set(CreativeTabBuildMemo.generation());
    }

    @Shadow
    private static CreativeModeTab.ItemDisplayParameters CACHED_PARAMETERS;

    @Inject(method = "tryRebuildTabContents", at = @At("HEAD"), cancellable = true)
    private static void milf$keepCachedParameters(FeatureFlagSet features, boolean permissions, HolderLookup.Provider registries, CallbackInfoReturnable<Boolean> cir) {
        if (CACHED_PARAMETERS != null) return;
        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(features, permissions, registries);
        if (!CreativeTabBuildMemo.unchanged(parameters)) return;
        CACHED_PARAMETERS = parameters;
        cir.setReturnValue(false);
    }

    @Inject(method = "buildAllTabContents", at = @At("RETURN"))
    private static void milf$remember(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci, @Share("generation") LocalIntRef generation) {
        CreativeTabBuildMemo.built(parameters, generation.get());
    }
}
