package dev.wp.milfcore.networking.payloads;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.client.feature.sealed.SealedChoiceScreen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.List;

public record SealedOptionsPayload(Component title, int color, List<ItemStack> options) implements CustomPacketPayload {

    public static final Type<SealedOptionsPayload> TYPE = new Type<>(MILostFavorCore.locate("sealed_options"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SealedOptionsPayload> CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, SealedOptionsPayload::title,
            ByteBufCodecs.INT, SealedOptionsPayload::color,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, SealedOptionsPayload::options,
            SealedOptionsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<SealedOptionsPayload> getPayloadHandler() {
        return (payload, context) -> SealedChoiceScreen.open(payload.title(), payload.color(), payload.options());
    }
}
