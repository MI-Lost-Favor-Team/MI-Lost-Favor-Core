package dev.wp.milfcore.mixin.common.clavis;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.clavis.StagedLockDifficulty;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.network.packet.FinishLockpickingPacket;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("clavis"))
@Mixin(value = FinishLockpickingPacket.class, remap = false)
public abstract class FinishLockpickingPacketMixin {
    @WrapOperation(
            method = "handleServer",
            at = @At(value = "INVOKE", target = "Lit/hurts/shatterbyte/clavis/common/data/LootUtils;unlockWithQuality(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;Lit/hurts/shatterbyte/clavis/common/data/Lock;F)V")
    )
    private void milf$unlockStoredLock(ServerLevel level, ServerPlayer player, BlockPos pos, Lock echoed, float quality, Operation<Void> original) {
        Lock stored = StagedLockDifficulty.stored(level, player, pos, echoed);
        if (stored != null) {
            original.call(level, player, pos, stored, quality);
        }
    }
}
