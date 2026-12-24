package dev.wp.milfcore.mixin.common.milf;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.saeta.milf.util.MaterialSource;
import dev.saeta.milf.util.Materials;
import dev.wp.milfcore.common.compat.milf.LinkedSources;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Restriction(require = @Condition(value = "milf", versionPredicates = ">=0.8.0"))
@Mixin(value = Materials.class, remap = false)
public abstract class MaterialsMixin {
    @ModifyReturnValue(method = "sources", at = @At("RETURN"))
    private static List<MaterialSource> milf$addLinkedStorage(List<MaterialSource> sources, @Local(argsOnly = true) Player player) {
        return LinkedSources.append(sources, player);
    }
}
