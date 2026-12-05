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
import net.minecraft.world.inventory.Slot;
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
            } else {
                craftBatches(menu, player, result, Math.min(Math.max(1, payload.amount()), gridBatches(menu)));
            }
            menu.broadcastChanges();
        };
    }

    private static int gridBatches(CraftingTerminalMenu menu) {
        int batches = Integer.MAX_VALUE;
        for (Slot slot : menu.slots) {
            if (slot instanceof CraftingTerminalMenu.SlotCrafting && slot.hasItem()) {
                batches = Math.min(batches, slot.getMaxStackSize(slot.getItem()));
            }
        }
        return batches == Integer.MAX_VALUE ? 1 : batches;
    }

    private static void craftBatches(CraftingTerminalMenu menu, ServerPlayer player, int result, int batches) {
        for (int i = 0; i < batches; i++) {
            ItemStack output = menu.getSlot(result).getItem();
            if (output.isEmpty() || !hasRoom(player.getInventory(), output)) {
                return;
            }
            menu.clicked(result, 0, ClickType.PICKUP, player);
            ItemStack crafted = menu.getCarried().copy();
            player.getInventory().add(crafted);
            menu.setCarried(crafted.isEmpty() ? ItemStack.EMPTY : crafted);
            if (!menu.getCarried().isEmpty()) {
                return;
            }
            ItemStack next = menu.getSlot(result).getItem();
            if (!next.isEmpty() && !ItemStack.isSameItemSameComponents(next, output)) {
                return;
            }
        }
    }

    private static boolean hasRoom(Inventory inventory, ItemStack output) {
        int room = 0;
        int limit = inventory.getMaxStackSize(output);
        for (ItemStack stack : inventory.items) {
            if (stack.isEmpty()) {
                room += limit;
            } else if (ItemStack.isSameItemSameComponents(stack, output)) {
                room += Math.max(0, limit - stack.getCount());
            }
            if (room >= output.getCount()) {
                return true;
            }
        }
        return false;
    }
}
