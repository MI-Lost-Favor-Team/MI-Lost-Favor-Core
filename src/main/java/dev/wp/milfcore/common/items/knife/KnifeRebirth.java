package dev.wp.milfcore.common.items.knife;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class KnifeRebirth {
    private KnifeRebirth() {
    }

    public static boolean offer(ServerPlayer player, IItemHandlerModifiable altar, ItemStack ritualResult) {
        ItemStack knife = player.getMainHandItem();
        if (!isRebirth(knife, ritualResult)) {
            return false;
        }
        ItemStack leftover = altar.getStackInSlot(0);
        altar.setStackInSlot(0, knife.split(1));
        if (!leftover.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, leftover);
        }
        return true;
    }

    public static ItemStack complete(IItemHandlerModifiable altar, ItemStack ritualResult) {
        ItemStack reborn = reborn(altar.getStackInSlot(0), ritualResult);
        if (reborn != ritualResult) {
            altar.setStackInSlot(0, ItemStack.EMPTY);
        }
        return reborn;
    }

    public static ItemStack reborn(ItemStack knife, ItemStack ritualResult) {
        if (!isRebirth(knife, ritualResult)) {
            return ritualResult;
        }
        ItemStack reborn = knife.copy();
        RitualKnifeItem.reshape(reborn, RitualKnifeItem.form(ritualResult));
        return reborn;
    }

    private static boolean isRebirth(ItemStack knife, ItemStack ritualResult) {
        return knife.getItem() instanceof RitualKnifeItem
                && ritualResult.is(knife.getItem())
                && RitualKnifeItem.form(knife) != RitualKnifeItem.form(ritualResult)
                && RitualKnifeItem.form(ritualResult).includes(RitualKnifeItem.form(knife));
    }
}
