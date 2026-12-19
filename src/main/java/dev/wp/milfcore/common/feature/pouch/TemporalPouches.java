package dev.wp.milfcore.common.feature.pouch;

import ky.someone.mods.gag.config.GAGConfig;
import ky.someone.mods.gag.item.TemporalPouchItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class TemporalPouches {
    public static final String SLOT = "time_sand_pouch";
    public static final TagKey<Item> SLOT_ITEMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("curios", SLOT));

    private TemporalPouches() {
    }

    public static ItemStack slotted(Player player) {
        ICurioStacksHandler stacks = CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.getStacksHandler(SLOT))
                .orElse(null);
        if (stacks == null) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack stack = stacks.getStacks().getStackInSlot(i);
            if (stack.is(SLOT_ITEMS)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasStoredTime(ItemStack stack) {
        return stack.getItem() instanceof TemporalPouchItem;
    }

    public static long storedTimeSeconds(ItemStack stack) {
        long grains = TemporalPouchItem.getStoredGrains(stack);
        return grains * GAGConfig.temporalPouch.durationPerUse() / GAGConfig.temporalPouch.grainsUsed();
    }
}
