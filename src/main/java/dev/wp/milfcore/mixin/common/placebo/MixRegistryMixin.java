package dev.wp.milfcore.mixin.common.placebo;

import dev.shadowsoffire.placebo.systems.mixes.MixRegistry;
import dev.wp.milfcore.common.compat.placebo.BrewingMixes;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("placebo"))
@Mixin(value = MixRegistry.class, remap = false)
public abstract class MixRegistryMixin {
    @Inject(method = "makeMutable", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$keepImmutable(PotionBrewing brewing, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "addAll", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$addCopyOnWrite(PotionBrewing brewing, CallbackInfo ci) {
        ci.cancel();
        if (brewing != null) {
            BrewingMixes.apply(((MixRegistry) (Object) this).getValues(), brewing, true);
        }
    }

    @Inject(method = "removeAll", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$removeCopyOnWrite(PotionBrewing brewing, CallbackInfo ci) {
        ci.cancel();
        if (brewing != null) {
            BrewingMixes.apply(((MixRegistry) (Object) this).getValues(), brewing, false);
        }
    }
}
