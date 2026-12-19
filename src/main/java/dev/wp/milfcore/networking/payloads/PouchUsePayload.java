package dev.wp.milfcore.networking.payloads;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.feature.pouch.TemporalPouches;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record PouchUsePayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<PouchUsePayload> TYPE = new Type<>(MILostFavorCore.locate("pouch_use"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PouchUsePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PouchUsePayload::pos,
            PouchUsePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<PouchUsePayload> getPayloadHandler() {
        return (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos pos = payload.pos();
            if (player.isSpectator() || !level.isLoaded(pos)) {
                return;
            }
            if (!player.canInteractWithBlock(pos, 1.0) || !level.mayInteract(player, pos)) {
                return;
            }
            ItemStack accelerator = TemporalPouches.slotted(player);
            if (accelerator.isEmpty()) {
                return;
            }
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            boolean shifting = player.isShiftKeyDown();
            InteractionResult result;
            try {
                player.setShiftKeyDown(true);
                result = accelerator.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, accelerator, hit));
            } finally {
                player.setShiftKeyDown(shifting);
            }
            if (result.shouldSwing()) {
                player.swing(InteractionHand.MAIN_HAND, true);
            }
        };
    }
}
