package dev.wp.milfcore.mixin.common.curios;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.ISlotType;

import java.util.Map;

@Restriction(require = @Condition("curios"))
@Mixin(value = CuriosApi.class, remap = false)
public abstract class CuriosApiMixin {
    @Inject(method = "getEntitySlots(Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/Map;", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$noSlotsForFakePlayers(LivingEntity entity, CallbackInfoReturnable<Map<String, ISlotType>> cir) {
        if (entity instanceof FakePlayer) {
            cir.setReturnValue(Map.of());
        }
    }
}
