package dev.wp.milfcore.mixin.common.horseman;

import io.github.mortuusars.horseman.world.summoning.BoundData;
import io.github.mortuusars.horseman.world.summoning.StoredBoundHorse;
import io.github.mortuusars.horseman.world.summoning.SummonableHorse;
import io.github.mortuusars.horseman.world.summoning.Summoning;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("horseman"))
@Mixin(value = Summoning.class, remap = false)
public abstract class SummoningMixin {
    @Inject(method = "onHorseUnloaded", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$retireBindingOnDiscard(ServerLevel level, AbstractHorse horse, CallbackInfo ci) {
        Entity.RemovalReason reason = horse.getRemovalReason();
        if (reason == null || !reason.shouldDestroy() || horse.isDeadOrDying()) {
            return;
        }
        BoundData data = ((SummonableHorse) horse).getHorsemanBoundData();
        if (data == null) {
            return;
        }
        Summoning self = (Summoning) (Object) this;
        StoredBoundHorse stored = self.getBoundHorse(data.owner(), data.instrument());
        if (stored != null) {
            self.unbindHorse(level, stored);
        }
        ci.cancel();
    }
    
    @Inject(method = "onHorseLoaded", at = @At("RETURN"), remap = false)
    private void milf$restoreBindingOnJoin(ServerLevel level, AbstractHorse horse, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || !horse.isAlive()) {
            return;
        }
        BoundData data = ((SummonableHorse) horse).getHorsemanBoundData();
        if (data == null) {
            return;
        }
        Summoning self = (Summoning) (Object) this;
        if (self.getBoundHorse(data.owner(), data.instrument()) == null) {
            self.getStoredHorsesOf(data.owner()).put(data.instrument(), new StoredBoundHorse(horse));
            self.getStorage().setDirty();
        }
    }
}
