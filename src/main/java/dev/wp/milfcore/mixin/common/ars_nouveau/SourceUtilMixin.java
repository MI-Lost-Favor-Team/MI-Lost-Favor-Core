package dev.wp.milfcore.mixin.common.ars_nouveau;

import com.hollingsworth.arsnouveau.api.source.ISpecialSourceProvider;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.ars_nouveau.SourceContainerScanner;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(SourceUtil.class)
public abstract class SourceUtilMixin {
    @ModifyReturnValue(method = "canGiveSource", at = @At("RETURN"))
    private static List<ISpecialSourceProvider> milf$canGiveSource(List<ISpecialSourceProvider> providers, BlockPos pos, Level world, int range) {
        SourceContainerScanner.collect(providers, pos, world, range, false);
        return providers;
    }

    @ModifyReturnValue(method = "canTakeSource", at = @At("RETURN"))
    private static List<ISpecialSourceProvider> milf$canTakeSource(List<ISpecialSourceProvider> providers, BlockPos pos, Level world, int range) {
        SourceContainerScanner.collect(providers, pos, world, range, true);
        return providers;
    }
}
