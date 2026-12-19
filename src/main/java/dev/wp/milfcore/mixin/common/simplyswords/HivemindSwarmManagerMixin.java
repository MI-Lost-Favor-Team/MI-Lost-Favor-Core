package dev.wp.milfcore.mixin.common.simplyswords;

import dev.wp.milfcore.common.compat.simplyswords.SwarmBeeIndex;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.level.ServerLevel;
import net.sweenus.simplyswords.entity.SimplySwordsBeeEntity;
import net.sweenus.simplyswords.world.HivemindSwarmManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Restriction(require = @Condition("simplyswords"))
@Mixin(value = HivemindSwarmManager.class, remap = false)
public abstract class HivemindSwarmManagerMixin {
    @Inject(method = "getSwarmBees", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$indexedSwarmBees(ServerLevel world, CallbackInfoReturnable<List<SimplySwordsBeeEntity>> cir) {
        cir.setReturnValue(SwarmBeeIndex.swarmBees(world));
    }
}
