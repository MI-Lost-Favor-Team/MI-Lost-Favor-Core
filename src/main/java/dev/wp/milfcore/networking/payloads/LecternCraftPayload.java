package dev.wp.milfcore.networking.payloads;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.compat.ars_nouveau.LecternCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.List;

public record LecternCraftPayload(int containerId, int destination, int amount, List<List<ItemStack>> inputs) implements CustomPacketPayload {

    public static final int FILL = 0;
    public static final int CURSOR = 1;
    public static final int INVENTORY = 2;

    public static final Type<LecternCraftPayload> TYPE = new Type<>(MILostFavorCore.locate("lectern_craft"));

    public static final int MAX_CANDIDATES = 256;

    public static final StreamCodec<RegistryFriendlyByteBuf, List<List<ItemStack>>> INPUTS_CODEC =
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CANDIDATES)).apply(ByteBufCodecs.list(9));

    public static final StreamCodec<RegistryFriendlyByteBuf, LecternCraftPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LecternCraftPayload::containerId,
            ByteBufCodecs.VAR_INT, LecternCraftPayload::destination,
            ByteBufCodecs.VAR_INT, LecternCraftPayload::amount,
            INPUTS_CODEC, LecternCraftPayload::inputs,
            LecternCraftPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<LecternCraftPayload> getPayloadHandler() {
        return (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.containerMenu instanceof CraftingTerminalMenu menu)
                    || menu.containerId != payload.containerId()
                    || !menu.stillValid(player)) {
                return;
            }
            boolean crafting = payload.destination() != FILL;
            if (crafting && !menu.getCarried().isEmpty()) return;
            menu.onTransferHandler(payload.inputs());
            int result = menu.getResultSlotIndex();
            if (!crafting) LecternCrafting.fill(menu, player, payload.amount());
            else if (menu.getSlot(result).getItem().isEmpty()) return;
            else if (payload.destination() == CURSOR) menu.clicked(result, 0, ClickType.PICKUP, player);
            else LecternCrafting.craft(menu, player, Math.max(1, payload.amount()));
            menu.broadcastChanges();
        };
    }
}
