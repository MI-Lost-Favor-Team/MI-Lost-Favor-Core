package dev.wp.milfcore.mixin.common.clavis;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.clavis.StagedLockDifficulty;
import it.hurts.shatterbyte.clavis.common.data.LootUtils;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("clavis"))
@Mixin(value = LootUtils.class, remap = false)
public abstract class LootUtilsMixin {
    @WrapOperation(
            method = "calculateDifficulty",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootParams$Builder;withLuck(F)Lnet/minecraft/world/level/storage/loot/LootParams$Builder;")
    )
    private static LootParams.Builder milf$rateForViewer(LootParams.Builder builder, float luck, Operation<LootParams.Builder> original) {
        ServerPlayer viewer = StagedLockDifficulty.viewer();
        if (viewer == null) {
            return original.call(builder, luck);
        }
        return original.call(builder, viewer.getLuck()).withParameter(LootContextParams.THIS_ENTITY, viewer);
    }

    @WrapOperation(
            method = "calculateDifficulty",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/RandomizableContainer;getLootTableSeed()J")
    )
    private static long milf$viewerSeed(RandomizableContainer container, Operation<Long> original) {
        return StagedLockDifficulty.seed(original.call(container));
    }
}
