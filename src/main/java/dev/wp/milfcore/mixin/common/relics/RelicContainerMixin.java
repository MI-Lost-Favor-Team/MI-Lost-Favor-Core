package dev.wp.milfcore.mixin.common.relics;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.CuriosApi;

@Restriction(require = {@Condition("relics"), @Condition("curios")})
@Mixin(targets = "it.hurts.sskirillss.relics.api.relic_containers.RelicContainer", remap = false)
public abstract class RelicContainerMixin {
    private static boolean milf$carriesNothing(LivingEntity entity) {
        if (entity instanceof FakePlayer fakePlayer) return fakePlayer.getInventory().isEmpty();
        return !(entity instanceof Player) && entity.getMainHandItem().isEmpty() && entity.getOffhandItem().isEmpty();
    }

    @Definition(id = "entity", local = @Local(type = LivingEntity.class, argsOnly = true))
    @Expression("entity == null")
    @ModifyExpressionValue(method = "locate", at = @At("MIXINEXTRAS:EXPRESSION"), remap = false)
    private static boolean milf$skipGearlessMobs(boolean missing, LivingEntity entity) {
        return missing || milf$carriesNothing(entity) && CuriosApi.getEntitySlots(entity).isEmpty();
    }
}
