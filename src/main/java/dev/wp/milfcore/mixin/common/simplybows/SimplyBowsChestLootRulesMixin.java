package dev.wp.milfcore.mixin.common.simplybows;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.simplybows.BowLootPools;
import dev.wp.milfcore.common.util.InjectedLootPools;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.sweenus.simplybows.loot.SimplyBowsChestLootRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Restriction(require = @Condition("simplybows"))
@Mixin(value = SimplyBowsChestLootRules.class, remap = false)
public abstract class SimplyBowsChestLootRulesMixin {
    @ModifyReturnValue(method = "createPoolsForChestTable", at = @At("RETURN"), remap = false)
    private static List<LootPool.Builder> milf$collapseSimplyBowsPools(List<LootPool.Builder> pools) {
        for (LootPool.Builder pool : pools) {
            InjectedLootPools.collapse(pool, BowLootPools::tag);
        }
        return pools;
    }
}
