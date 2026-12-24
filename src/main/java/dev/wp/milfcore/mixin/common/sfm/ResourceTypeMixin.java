package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfm.common.program.ProgramContext;
import ca.teamdman.sfm.common.resourcetype.ResourceType;
import ca.teamdman.sfml.ast.SideQualifier;
import dev.wp.milfcore.common.compat.sfm.ChunkTouches;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiConsumer;

@SuppressWarnings("rawtypes")
@Restriction(require = @Condition("sfm"))
@Mixin(value = ResourceType.class, remap = false)
public abstract class ResourceTypeMixin {
    @Redirect(
            method = "forEachDirectionalCapability",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState milf$touchEachChunkOnce(
            Level level,
            BlockPos queried,
            ProgramContext context,
            SideQualifier sides,
            BlockPos pos,
            BiConsumer consumer
    ) {
        return ChunkTouches.needsBlockState(sides, queried) ? level.getBlockState(queried) : Blocks.AIR.defaultBlockState();
    }
}
