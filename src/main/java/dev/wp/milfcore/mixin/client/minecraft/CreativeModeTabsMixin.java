package dev.wp.milfcore.mixin.client.minecraft;

import dev.wp.milfcore.client.feature.creative.CreativeTabBuildMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("clientsort"))
@Mixin(CreativeModeTabs.class)
public abstract class CreativeModeTabsMixin {
    @Unique
    private static int milf$generationAtStart;

    @Inject(method = "buildAllTabContents", at = @At("HEAD"), cancellable = true)
    private static void milf$skipUnchanged(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if (CreativeTabBuildMemo.unchanged(parameters)) ci.cancel();
        else milf$generationAtStart = CreativeTabBuildMemo.generation();
    }

    @Inject(method = "buildAllTabContents", at = @At("RETURN"))
    private static void milf$remember(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        CreativeTabBuildMemo.built(parameters, milf$generationAtStart);
    }
}
