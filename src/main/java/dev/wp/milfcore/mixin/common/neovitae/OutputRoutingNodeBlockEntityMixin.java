package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.common.blockentity.routing.OutputRoutingNodeBlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.compat.neovitae.NodeCapabilityHolder;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = OutputRoutingNodeBlockEntity.class, remap = false)
public abstract class OutputRoutingNodeBlockEntityMixin {
    @WrapOperation(
            method = "getOutputFilterForSide",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/breakinblocks/neovitae/util/Utils;getInventory(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/Direction;)Lnet/neoforged/neoforge/items/IItemHandler;"
            )
    )
    private IItemHandler milf$cachedInventory(BlockEntity tile, Direction facing, Operation<IItemHandler> original) {
        IItemHandler cached = ((NodeCapabilityHolder) this).milf$capabilities()
                .find(tile.getLevel(), Capabilities.ItemHandler.BLOCK, tile.getBlockPos(), facing);
        return cached != null ? cached : original.call(tile, facing);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "getOutputFluidFilterForSide",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getCapability(Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object milf$cachedTank(Level level, BlockCapability capability, BlockPos pos, Object side, Operation<Object> original) {
        return ((NodeCapabilityHolder) this).milf$capabilities().find(level, capability, pos, (Direction) side);
    }
}
