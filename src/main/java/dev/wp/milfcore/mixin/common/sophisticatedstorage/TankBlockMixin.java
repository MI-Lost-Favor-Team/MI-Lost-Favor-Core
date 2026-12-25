package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.p3pp3rf1y.sophisticatedstorage.Config;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.item.PackingTapeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankBlock.class, remap = false)
public abstract class TankBlockMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void milf$refuseTape(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level.isClientSide || !(stack.getItem() instanceof PackingTapeItem) || !(level.getBlockEntity(pos) instanceof TankBlockEntity tank)) return;
        if (tank.isPacked()) cir.setReturnValue(ItemInteractionResult.FAIL);
        else if (Config.COMMON.dropPacked.get()) {
            player.displayClientMessage(Component.translatable("gui.sophisticatedstorage.status.packing_tape_disabled"), true);
            cir.setReturnValue(ItemInteractionResult.SUCCESS);
        } else if (tank.getPrimary().filter(TankBlockEntity::isLinkedStorage).isPresent()) {
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
            player.displayClientMessage(Component.translatable("gui.sophisticatedstorage.status.packing_tape_linked_storage"), true);
            cir.setReturnValue(ItemInteractionResult.SUCCESS);
        }
    }

    @ModifyReturnValue(method = "getAnalogOutputSignal", at = @At("RETURN"))
    private int milf$clampSignal(int original) {
        return Math.min(original, 15);
    }
}
