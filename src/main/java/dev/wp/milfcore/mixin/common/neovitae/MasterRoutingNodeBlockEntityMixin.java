package dev.wp.milfcore.mixin.common.neovitae;

import com.breakinblocks.neovitae.api.routing.RoutingChannel;
import com.breakinblocks.neovitae.common.blockentity.routing.MasterRoutingNodeBlockEntity;
import dev.wp.milfcore.common.compat.neovitae.RoutingPass;
import dev.wp.milfcore.common.compat.neovitae.RoutingReach;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.TreeMap;

@Restriction(require = @Condition("neovitae"))
@Mixin(value = MasterRoutingNodeBlockEntity.class, remap = false)
public abstract class MasterRoutingNodeBlockEntityMixin {
    @Shadow
    private TreeMap<BlockPos, List<BlockPos>> connectionMap;

    @Shadow
    public abstract boolean isConnectionEnabled(BlockPos testPos);

    @Unique
    private boolean milf$inPass;

    @Unique
    private LongOpenHashSet milf$reach;

    @Shadow
    protected abstract List<BlockPos> getInputList(String channelId);

    @Shadow
    protected abstract List<BlockPos> getOutputList(String channelId);

    @Inject(method = "processChannel", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$processChannel(RoutingChannel<?> channel, Level level, CallbackInfo ci) {
        ci.cancel();
        milf$inPass = true;
        milf$reach = null;
        try {
            RoutingPass.run((MasterRoutingNodeBlockEntity) (Object) this, channel, level, getInputList(channel.id()), getOutputList(channel.id()));
        } finally {
            milf$inPass = false;
            milf$reach = null;
        }
    }

    @Inject(method = "isConnectedViaGraph", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$reachable(BlockPos startPos, CallbackInfoReturnable<Boolean> cir) {
        if (!milf$inPass) {
            return;
        }
        BlockEntity entity = (BlockEntity) (Object) this;
        BlockPos self = entity.getBlockPos();
        if (!isConnectionEnabled(self)) {
            cir.setReturnValue(false);
        } else if (startPos.equals(self)) {
            cir.setReturnValue(true);
        } else {
            if (milf$reach == null) {
                milf$reach = RoutingReach.compute(self, connectionMap, entity.getLevel());
            }
            cir.setReturnValue(milf$reach.contains(startPos.asLong()));
        }
    }
}
