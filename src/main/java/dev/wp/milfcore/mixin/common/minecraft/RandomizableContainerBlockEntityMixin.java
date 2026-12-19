package dev.wp.milfcore.mixin.common.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("clavis"))
@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerBlockEntityMixin {
    @Shadow
    public abstract ResourceKey<LootTable> getLootTable();

    @WrapOperation(
            method = {"isEmpty", "getItem", "removeItem", "removeItemNoUpdate", "setItem"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/RandomizableContainerBlockEntity;unpackLootTable(Lnet/minecraft/world/entity/player/Player;)V"
            ),
            require = 5
    )
    private void milf$unpackOnlyWithLootTable(RandomizableContainerBlockEntity container, Player player, Operation<Void> original) {
        if (getLootTable() != null) {
            original.call(container, player);
        }
    }
}
