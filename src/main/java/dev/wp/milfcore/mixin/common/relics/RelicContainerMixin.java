package dev.wp.milfcore.mixin.common.relics;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import java.util.function.Predicate;

@Restriction(require = {@Condition("relics"), @Condition("curios")})
@Mixin(targets = "it.hurts.sskirillss.relics.api.relic_containers.RelicContainer", remap = false)
public abstract class RelicContainerMixin {
    private static boolean milf$carriesNothing(LivingEntity entity) {
        if (entity instanceof FakePlayer fakePlayer) {
            return fakePlayer.getInventory().isEmpty();
        }
        return !(entity instanceof Player) && entity.getMainHandItem().isEmpty() && entity.getOffhandItem().isEmpty();
    }

    @Inject(method = "locate", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$skipGearlessMobs(LivingEntity entity, Iterable<?> containers, Predicate<ItemStack> filter,
                                              CallbackInfoReturnable<List<Object>> cir) {
        if (entity != null && milf$carriesNothing(entity) && CuriosApi.getEntitySlots(entity).isEmpty()) {
            cir.setReturnValue(List.of());
        }
    }
}
