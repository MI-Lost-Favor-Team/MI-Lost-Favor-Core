package dev.wp.milfcore.mixin.common.sophisticatedcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.compat.sophisticatedstorage.TankGroups;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Restriction(require = {@Condition("sophisticatedcore"), @Condition("sophisticatedstorage")})
@Mixin(value = PumpUpgradeWrapper.class, remap = false)
public abstract class PumpUpgradeWrapperMixin {
    @WrapMethod(method = "interactWithAttachedFluidHandlers", remap = false)
    private Optional<Integer> milf$attachedToEverySegment(Level level, BlockPos pos, IFluidHandler storageFluidHandler, Player player, Operation<Optional<Integer>> original) {
        Optional<Integer> cooldown = original.call(level, pos, storageFluidHandler, player);
        int height = TankGroups.height(level, pos);
        for (int index = 1; index < height && cooldown.isEmpty(); index++) cooldown = original.call(level, pos.above(index), storageFluidHandler, player);
        return cooldown;
    }

    @WrapMethod(method = "interactWithWorld", remap = false)
    private Optional<Integer> milf$worldAroundEverySegment(Level level, BlockPos pos, IFluidHandler storageFluidHandler, Entity entity, Operation<Optional<Integer>> original) {
        Optional<Integer> cooldown = original.call(level, pos, storageFluidHandler, entity);
        int height = TankGroups.height(level, pos);
        for (int index = 1; index < height && cooldown.isEmpty(); index++) cooldown = original.call(level, pos.above(index), storageFluidHandler, entity);
        return cooldown;
    }

    @ModifyExpressionValue(
            method = "interactWithAttachedFluidHandlers",
            at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedcore/util/WorldHelper;getBlockEntity(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;"),
            remap = false
    )
    private Optional<BlockEntity> milf$skipOwnSegments(Optional<BlockEntity> original, Level level, BlockPos pos) {
        return original.isPresent() && TankGroups.sameGroup(level.getBlockEntity(pos), original.get()) ? Optional.empty() : original;
    }

    @ModifyExpressionValue(
            method = "handleFluidContainersInHandsOfNearbyPlayers",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"),
            remap = false
    )
    private AABB milf$playersNearEverySegment(AABB original, Level level, BlockPos pos) {
        return TankGroups.includeSegments(original, level, pos);
    }
}
