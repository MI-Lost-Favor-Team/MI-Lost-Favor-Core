package dev.wp.milfcore.networking.payloads;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.sealed.Unsealing;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record SealedChosenPayload(int option) implements CustomPacketPayload {

    public static final Type<SealedChosenPayload> TYPE = new Type<>(MILostFavorCore.locate("sealed_chosen"));
    public static final StreamCodec<ByteBuf, SealedChosenPayload> CODEC =
            ByteBufCodecs.VAR_INT.map(SealedChosenPayload::new, SealedChosenPayload::option);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<SealedChosenPayload> getPayloadHandler() {
        return (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
                Unsealing.choose(player, payload.option());
            }
        };
    }
}
