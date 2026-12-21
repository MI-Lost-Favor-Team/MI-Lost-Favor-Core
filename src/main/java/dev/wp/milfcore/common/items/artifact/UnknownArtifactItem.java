package dev.wp.milfcore.common.items.artifact;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UnknownArtifactItem extends Item {

    public UnknownArtifactItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide()) {
            UnknownArtifacts.seal(stack);
        }
    }
}
