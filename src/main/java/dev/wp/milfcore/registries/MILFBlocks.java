package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.blocks.plushies.PlushieBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MILostFavorCore.NAMESPACE);

    public static final DeferredBlock<PlushieBlock> PHANTOM_PLUSH = BLOCKS.register("phantom_plush",
            () -> new PlushieBlock(BlockBehaviour.Properties.of().sound(SoundType.WOOL).strength(0.6F, 0.8F)));

    static {
        MILFItems.ITEMS.register("phantom_plush",
                () -> new BlockItem(PHANTOM_PLUSH.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
