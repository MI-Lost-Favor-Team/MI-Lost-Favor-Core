package dev.wp.milfcore.mixin.common.yigd;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.compat.enigmaticgraves.EnigmaticGraves;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = {@Condition("yigd"), @Condition("enigmaticlegacyplus"), @Condition("curios")})
@Mixin(targets = "com.b1n_ry.yigd.compat.CuriosCompat$CuriosCompatComponent", remap = false)
public abstract class CuriosCompatComponentMixin {
    @WrapMethod(method = "blockUnequip", remap = false)
    private boolean milf$restoreEnigmaticKeeps(ItemStack stack, String key, int index, ServerPlayer player, boolean cosmetic, Operation<Boolean> original) {
        return !EnigmaticGraves.keptOnDeath(player, stack) && original.call(stack, key, index, player, cosmetic);
    }
}
