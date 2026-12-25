package dev.wp.milfcore.mixin.common.sophisticatedstorage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.wp.milfcore.common.compat.sophisticatedstorage.RememberedFluid;
import dev.wp.milfcore.common.compat.sophisticatedstorage.SegmentComparators;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;
import net.p3pp3rf1y.sophisticatedcore.util.WorldHelper;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.TankSplitPlan;
import net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.init.ModDataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Restriction(require = @Condition("sophisticatedstorage"))
@Mixin(value = TankBlockEntity.class, remap = false)
public abstract class TankBlockEntityMixin implements SegmentComparators {
    @Shadow
    private int height;

    @Unique
    private int milf$lastSignal = -1;

    @Shadow
    protected abstract TankStorageWrapper getLocalWrapper();

    @ModifyExpressionValue(
            method = "removeSegment",
            at = @At(value = "FIELD", target = "Lnet/p3pp3rf1y/sophisticatedstorage/block/TankBlockEntity;height:I"),
            remap = false
    )
    private int milf$emptyGroupSplits(int height) {
        return height > 1 && milf$isEmpty() ? 1 : height;
    }

    @WrapMethod(method = "splitPlan", remap = false)
    private Optional<TankSplitPlan> milf$keepOverfullTankWhole(BlockPos brokenPos, Operation<Optional<TankSplitPlan>> original) {
        TankStorageWrapper wrapper = getLocalWrapper();
        return wrapper.getTankFluidHandler().getFluidInTank(0).getAmount() > wrapper.getCapacity() ? Optional.empty() : original.call(brokenPos);
    }

    @WrapMethod(method = "splitUnlinkedGroup", remap = false)
    private void milf$keepSettingsAbove(BlockPos brokenPos, boolean creative, TankSplitPlan plan, Operation<Void> original) {
        TankBlockEntity self = (TankBlockEntity) (Object) this;
        Level level = self.getLevel();
        boolean hasUpper = brokenPos.getY() - self.getBlockPos().getY() < height - 1;
        boolean locked = self.isLocked();
        boolean showLock = self.shouldShowLock();
        boolean showTier = self.shouldShowTier();
        boolean showUpgrades = self.shouldShowUpgrades();
        Component name = self.getCustomName();
        FluidStack remembered = ((RememberedFluid) (Object) getLocalWrapper().getTankFluidHandler()).milf$remembered().copy();
        original.call(brokenPos, creative, plan);
        if (!hasUpper || !(level.getBlockEntity(brokenPos.above()) instanceof TankBlockEntity upper)) return;
        if (upper.isLocked() != locked) upper.toggleLock();
        if (upper.shouldShowLock() != showLock) upper.toggleLockVisibility();
        if (upper.shouldShowTier() != showTier) upper.toggleTierVisiblity();
        if (upper.shouldShowUpgrades() != showUpgrades) upper.toggleUpgradesVisiblity();
        upper.setCustomName(name);
        if (locked) ((RememberedFluid) (Object) upper.getStorageWrapper().getTankFluidHandler()).milf$remember(remembered);
        WorldHelper.notifyBlockUpdate(upper);
    }

    @Inject(
            method = "splitUnlinkedGroup",
            at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedstorage/block/TankItemContents;write(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V", shift = At.Shift.AFTER),
            remap = false
    )
    private void milf$keepSettingsOnDrop(BlockPos brokenPos, boolean creative, TankSplitPlan plan, CallbackInfo ci, @Local ItemStack drop) {
        if (height > 1) return;
        TankBlockEntity self = (TankBlockEntity) (Object) this;
        if (self.hasCustomName()) drop.set(DataComponents.CUSTOM_NAME, self.getCustomName());
        if (plan.fluid().dropped() == 0) return;
        if (self.isLocked()) drop.set(ModDataComponents.LOCKED, true);
        if (!self.shouldShowLock()) drop.set(ModDataComponents.LOCK_VISIBLE, false);
        if (!self.shouldShowTier()) drop.set(ModDataComponents.SHOWS_TIER, false);
        if (self.shouldShowUpgrades()) drop.set(ModDataComponents.UPGRADES_VISIBLE, true);
    }

    @ModifyReturnValue(method = "getMergedContents", at = @At("RETURN"), remap = false)
    private Optional<CompoundTag> milf$respectLock(Optional<CompoundTag> original, ItemStack stack) {
        if (original.isEmpty()) return original;
        FluidStack incoming = stack.getOrDefault(ModCoreDataComponents.FLUID_CONTENTS, SimpleFluidContent.EMPTY).copy();
        return incoming.isEmpty() || getLocalWrapper().getTankFluidHandler().isFluidValid(0, incoming) ? original : Optional.empty();
    }

    @Inject(method = "toggleLock", at = @At("TAIL"), remap = false)
    private void milf$forgetOnUnlock(CallbackInfo ci) {
        TankBlockEntity self = (TankBlockEntity) (Object) this;
        if (self.isPrimary() && !self.isLocked() && !self.isLinkedStorage()) ((RememberedFluid) (Object) getLocalWrapper().getTankFluidHandler()).milf$remember(FluidStack.EMPTY);
    }

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private static void milf$tickComparators(Level level, BlockPos pos, TankBlockEntity tank, CallbackInfo ci) {
        ((SegmentComparators) tank).milf$updateSegmentComparators();
    }

    @Override
    public void milf$updateSegmentComparators() {
        TankBlockEntity self = (TankBlockEntity) (Object) this;
        if (height < 2 || !self.isPrimary() || self.isRemoved()) return;
        Level level = self.getLevel();
        BlockPos pos = self.getBlockPos();
        BlockState state = self.getBlockState();
        int signal = state.getAnalogOutputSignal(level, pos);
        if (signal == milf$lastSignal) return;
        milf$lastSignal = signal;
        for (int index = 1; index < height; index++) level.updateNeighbourForOutputSignal(pos.above(index), state.getBlock());
    }

    @Unique
    private boolean milf$isEmpty() {
        TankStorageWrapper wrapper = getLocalWrapper();
        if (!wrapper.getTankFluidHandler().getFluidInTank(0).isEmpty() || wrapper.hasContainerItems()) return false;
        UpgradeHandler upgrades = wrapper.getUpgradeHandler();
        for (int slot = 0; slot < upgrades.getSlots(); slot++) if (!upgrades.getStackInSlot(slot).isEmpty()) return false;
        return true;
    }
}
