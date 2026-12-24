package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.routing.EnergyRoutingChannel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.neovitae.NodeCapabilityHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = EnergyRoutingChannel.class, remap = false)
public abstract class EnergyRoutingChannelMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "getInputFilter(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/Direction;)Lcom/breakinblocks/neovitae/api/routing/IEnergyFilter;",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getCapability(Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object milf$cachedSource(
            Level level,
            BlockCapability capability,
            BlockPos pos,
            Object side,
            Operation<Object> original,
            @Local(argsOnly = true) BlockEntity node
    ) {
        if (!(node instanceof NodeCapabilityHolder holder)) return original.call(level, capability, pos, side);
        return holder.milf$capabilities().find(level, capability, pos, (Direction) side);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "getOutputFilter(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/Direction;)Lcom/breakinblocks/neovitae/api/routing/IEnergyFilter;",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getCapability(Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object milf$cachedSink(
            Level level,
            BlockCapability capability,
            BlockPos pos,
            Object side,
            Operation<Object> original,
            @Local(argsOnly = true) BlockEntity node
    ) {
        if (!(node instanceof NodeCapabilityHolder holder)) return original.call(level, capability, pos, side);
        return holder.milf$capabilities().find(level, capability, pos, (Direction) side);
    }
}
