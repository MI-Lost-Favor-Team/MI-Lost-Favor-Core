package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.routing.FilterMode;
import com.breakinblocks.neovitae.common.routing.SideFilterConfig;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = SideFilterConfig.class, remap = false)
public abstract class SideFilterConfigMixin {
    @Unique
    private static final String MILF$CHOSEN = "milf_fluid_default";

    @Shadow
    private FilterMode fluidMode;

    @Shadow
    @Final
    private List<FluidStack> fluidGhosts;

    @Shadow
    private boolean enabled;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void milf$whitelistByDefault(CallbackInfo ci) {
        fluidMode = FilterMode.WHITELIST;
    }

    @Inject(method = "save", at = @At("RETURN"), remap = false)
    private void milf$markDefaultApplied(HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().putBoolean(MILF$CHOSEN, true);
    }

    @Inject(method = "load", at = @At("TAIL"), remap = false)
    private void milf$moveUnusedFacesToWhitelist(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!tag.contains(MILF$CHOSEN) && !enabled && fluidGhosts.isEmpty() && fluidMode == FilterMode.AUTO_MATCH) fluidMode = FilterMode.WHITELIST;
    }
}
