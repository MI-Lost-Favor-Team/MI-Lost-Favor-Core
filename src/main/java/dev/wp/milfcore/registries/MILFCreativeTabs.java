package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.sealed.SealedItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MILostFavorCore.NAMESPACE);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.milf.main"))
                    .icon(() -> new ItemStack(MILFBlocks.PHANTOM_PLUSH.get()))
                    .displayItems((parameters, output) -> MILFItems.ITEMS.getEntries().stream()
                            .filter(item -> !(item.get() instanceof SealedItem))
                            .forEach(item -> output.accept(item.get())))
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
