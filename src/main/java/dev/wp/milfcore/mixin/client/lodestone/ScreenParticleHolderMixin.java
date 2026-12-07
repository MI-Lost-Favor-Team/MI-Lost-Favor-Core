package dev.wp.milfcore.mixin.client.lodestone;

import com.mojang.blaze3d.vertex.PoseStack;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.raphimc.immediatelyfast.feature.batching.BatchingBuffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleHolder;

@Restriction(require = {@Condition("lodestone"), @Condition("immediatelyfast")})
@Mixin(value = ScreenParticleHolder.class, remap = false)
public abstract class ScreenParticleHolderMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("HEAD"))
    private void milf$drawBatchedHudBeforeParticles(PoseStack poseStack, CallbackInfo ci) {
        if (BatchingBuffers.isHudBatching()) {
            BatchingBuffers.tryForceDrawHudBuffers();
        }
    }
}
