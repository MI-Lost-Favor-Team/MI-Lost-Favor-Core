package dev.wp.milfcore.networking.payloads;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.feature.artifact.ArtifactIdentification;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record ArtifactFeedPayload() implements CustomPacketPayload {

    public static final ArtifactFeedPayload INSTANCE = new ArtifactFeedPayload();
    public static final Type<ArtifactFeedPayload> TYPE = new Type<>(MILostFavorCore.locate("artifact_feed"));
    public static final StreamCodec<ByteBuf, ArtifactFeedPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<ArtifactFeedPayload> getPayloadHandler() {
        return (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
                ArtifactIdentification.feed(player);
            }
        };
    }
}
