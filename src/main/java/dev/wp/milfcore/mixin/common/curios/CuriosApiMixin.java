package dev.wp.milfcore.mixin.common.curios;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.ISlotType;

import java.util.Map;

@Restriction(require = @Condition("curios"))
@Mixin(value = CuriosApi.class, remap = false)
public abstract class CuriosApiMixin {
    @ModifyReturnValue(method = "getEntitySlots(Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/Map;", at = @At("RETURN"), remap = false)
    private static Map<String, ISlotType> milf$noSlotsForFakePlayers(Map<String, ISlotType> slots, LivingEntity entity) {
        return entity instanceof FakePlayer ? Map.of() : slots;
    }
}
