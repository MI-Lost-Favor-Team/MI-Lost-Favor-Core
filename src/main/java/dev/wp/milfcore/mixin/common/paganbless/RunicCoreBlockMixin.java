package dev.wp.milfcore.mixin.common.paganbless;

import com.pigdad.paganbless.content.blockentities.RunicCoreBlockEntity;
import com.pigdad.paganbless.content.blocks.RunicCoreBlock;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition("paganbless"))
@Mixin(value = RunicCoreBlock.class, remap = false)
public abstract class RunicCoreBlockMixin {

    @Inject(method = "onRemove", at = @At("HEAD"))
    private void milf$dropContents(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston, CallbackInfo ci) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RunicCoreBlockEntity core) {
            core.drop();
        }
    }
}
