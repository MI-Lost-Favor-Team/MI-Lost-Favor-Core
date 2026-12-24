package dev.wp.milfcore.common.compat.milf;

import dev.saeta.milf.util.MaterialSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LinkedSources {
    private static final boolean ARS_ADDITIONS = ModList.get().isLoaded("ars_additions");
    private static final boolean AE2 = ModList.get().isLoaded("ae2");

    private final Map<Object, MaterialSource> byStorage = new LinkedHashMap<>();

    public static List<MaterialSource> append(List<MaterialSource> sources, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return sources;
        LinkedSources linked = new LinkedSources();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) linked.addFrom(serverPlayer, player.getInventory().getItem(i));
        IItemHandler curios = CuriosApi.getCuriosInventory(player).map(ICuriosItemHandler::getEquippedCurios).orElse(null);
        if (curios != null) for (int i = 0; i < curios.getSlots(); i++) linked.addFrom(serverPlayer, curios.getStackInSlot(i));
        List<MaterialSource> all = new ArrayList<>(sources);
        all.addAll(linked.byStorage.values());
        return all;
    }

    void add(Object storage, MaterialSource source) {
        byStorage.putIfAbsent(storage, source);
    }

    private void addFrom(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (ARS_ADDITIONS) LecternSource.add(player, stack, this);
        if (AE2) TerminalSource.add(player, stack, this);
    }
}
