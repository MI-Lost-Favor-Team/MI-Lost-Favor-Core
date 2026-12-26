package dev.wp.milfcore.common.items.artifact;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID)
public final class OldArtifacts {
    private OldArtifacts() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        MinecraftServer server = event.getEntity().getServer();
        if (server == null || event.getEntity().tickCount % 20 != 0) return;
        Inventory inventory = event.getEntity().getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItemHolder().is(ResourceLocation.fromNamespaceAndPath("dormant_treasures", "dormant_treasure"))) convert(server, stack);
        }
    }

    private static void convert(MinecraftServer server, ItemStack stack) {
        CompoundTag old = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String relic = old.contains("seal") ? ArtifactSeal.get(server).open(old.getByteArray("seal")) : old.getString("relic");
        if (relic == null || relic.isEmpty()) return;
        String tier = old.getString("tier");
        CompoundTag treasure = new CompoundTag();
        treasure.putString("item", relic);
        treasure.putString("tier", (tier.equals("meowthic") ? "milf:" : "dormant_treasures:") + (tier.isEmpty() ? "common" : tier));
        treasure.putInt("progress", old.getInt("progress"));
        set(stack, BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("dormant_treasures", "treasure")), treasure);
        stack.remove(DataComponents.CUSTOM_DATA);
        stack.remove(DataComponents.ITEM_NAME);
    }

    private static <T> void set(ItemStack stack, DataComponentType<T> type, CompoundTag value) {
        type.codecOrThrow().parse(NbtOps.INSTANCE, value).result().ifPresent(parsed -> stack.set(type, parsed));
    }
}
