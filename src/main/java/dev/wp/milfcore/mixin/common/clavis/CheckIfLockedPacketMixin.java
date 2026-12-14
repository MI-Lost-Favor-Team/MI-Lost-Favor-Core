package dev.wp.milfcore.mixin.common.clavis;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.clavis.StagedLockDifficulty;
import it.hurts.shatterbyte.clavis.common.network.packet.CheckIfLockedPacket;
import it.hurts.shatterbyte.clavis.common.network.packet.OpenLockpickingPacket;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("clavis"))
@Mixin(value = CheckIfLockedPacket.class, remap = false)
public abstract class CheckIfLockedPacketMixin {
    @WrapOperation(
            method = "handleServer",
            at = @At(value = "INVOKE", target = "Ldev/architectury/networking/NetworkManager;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V")
    )
    private void milf$personalizeLock(ServerPlayer player, CustomPacketPayload payload, Operation<Void> original) {
        if (payload instanceof OpenLockpickingPacket packet) {
            OpenLockpickingPacketAccessor accessor = (OpenLockpickingPacketAccessor) packet;
            BlockPos pos = accessor.milf$blockPos();
            payload = new OpenLockpickingPacket(pos, StagedLockDifficulty.personalize(player, pos, accessor.milf$lock()));
        }
        original.call(player, payload);
    }
}
