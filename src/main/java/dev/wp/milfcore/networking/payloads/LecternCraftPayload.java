package dev.wp.milfcore.networking.payloads;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.List;

public record LecternCraftPayload(int containerId, int destination, int amount, List<List<ItemStack>> inputs) implements CustomPacketPayload {

    public static final int FILL = 0;
    public static final int CURSOR = 1;
    public static final int INVENTORY = 2;

    public static final Type<LecternCraftPayload> TYPE = new Type<>(MILostFavorCore.locate("lectern_craft"));

    public static final StreamCodec<RegistryFriendlyByteBuf, List<List<ItemStack>>> INPUTS_CODEC =
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list(9));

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
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof CraftingTerminalMenu menu)
                    || menu.containerId != payload.containerId()
                    || !menu.stillValid(player)) {
                return;
            }
            boolean crafting = payload.destination() != FILL;
            if (crafting && !menu.getCarried().isEmpty()) {
                return;
            }
            menu.onTransferHandler(payload.inputs());
            if (!crafting) {
                return;
            }
            int result = menu.getResultSlotIndex();
            if (menu.getSlot(result).getItem().isEmpty()) {
                return;
            }
            if (payload.destination() == CURSOR) {
                menu.clicked(result, 0, ClickType.PICKUP, player);
            } else if (payload.amount() == Integer.MAX_VALUE) {
                craftAll(menu, player, result);
            } else {
                craftBatches(menu, player, result, Math.max(1, payload.amount()));
            }
            menu.broadcastChanges();
        };
    }

    private static void craftBatches(CraftingTerminalMenu menu, ServerPlayer player, int result, int batches) {
        for (int i = 0; i < batches; i++) {
            ItemStack output = menu.getSlot(result).getItem();
            if (output.isEmpty()) {
                return;
            }
            menu.clicked(result, 0, ClickType.PICKUP, player);
            ItemStack next = menu.getSlot(result).getItem();
            if (!next.isEmpty() && !ItemStack.isSameItem(next, output)) {
                return;
            }
            ItemStack crafted = menu.getCarried().copy();
            if (crafted.isEmpty()) {
                return;
            }
            player.getInventory().add(crafted);
            menu.setCarried(crafted.isEmpty() ? ItemStack.EMPTY : crafted);
            if (!menu.getCarried().isEmpty()) {
                return;
            }
        }
    }

    private static void craftAll(CraftingTerminalMenu menu, ServerPlayer player, int result) {
        while (!menu.getSlot(result).getItem().isEmpty()) {
            ItemStack output = menu.getSlot(result).getItem();
            int before = countOutput(player.getInventory(), output);
            menu.clicked(result, 0, ClickType.QUICK_MOVE, player);
            ItemStack next = menu.getSlot(result).getItem();
            if (next.isEmpty() || !ItemStack.isSameItem(next, output)) {
                return;
            }
            if (countOutput(player.getInventory(), output) <= before) {
                return;
            }
        }
    }

    private static int countOutput(Inventory inventory, ItemStack output) {
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && ItemStack.isSameItem(stack, output)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
