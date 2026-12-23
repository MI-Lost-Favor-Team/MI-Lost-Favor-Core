package dev.wp.milfcore.mixin.client.fwa;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fr.madu59.fwa.FancyWorldAnimationsClient;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("fwa"))
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseFwaMixin {
    @ModifyReturnValue(method = "getFaceOcclusionShape", at = @At("RETURN"))
    private VoxelShape milf$noCullAgainstAnimated(VoxelShape shape, BlockGetter level, BlockPos pos, Direction direction) {
        if (FancyWorldAnimationsClient.animations.isEmpty()) return shape;
        return FancyWorldAnimationsClient.animations.containsAt(pos) ? Shapes.empty() : shape;
    }
}
