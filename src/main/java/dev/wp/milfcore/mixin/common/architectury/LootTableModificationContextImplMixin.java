package dev.wp.milfcore.mixin.common.architectury;

import dev.wp.milfcore.common.compat.simplyswords.SwordLootPools;
import dev.wp.milfcore.common.util.InjectedLootPools;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.level.storage.loot.LootPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("simplyswords"))
@Mixin(targets = "dev.architectury.event.forge.LootTableModificationContextImpl", remap = false)
public abstract class LootTableModificationContextImplMixin {
    @Inject(method = "addPool", at = @At("HEAD"), remap = false)
    private void milf$collapseSimplySwordsPool(LootPool.Builder pool, CallbackInfo ci) {
        InjectedLootPools.collapse(pool, SwordLootPools::tag);
    }
}
