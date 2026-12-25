package dev.wp.milfcore.mixin.common.sophisticatedcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.wp.milfcore.common.compat.sophisticatedstorage.TankGroups;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.p3pp3rf1y.sophisticatedcore.upgrades.xppump.XpPumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = {@Condition("sophisticatedcore"), @Condition("sophisticatedstorage")})
@Mixin(value = XpPumpUpgradeWrapper.class, remap = false)
public abstract class XpPumpUpgradeWrapperMixin {
    @ModifyExpressionValue(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"),
            remap = false
    )
    private AABB milf$playersNearEverySegment(AABB original, Entity entity, Level level, BlockPos pos) {
        return TankGroups.includeSegments(original, level, pos);
    }
}
