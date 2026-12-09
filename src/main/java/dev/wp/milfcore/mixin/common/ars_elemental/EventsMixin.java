package dev.wp.milfcore.mixin.common.ars_elemental;

import alexthw.ars_elemental.common.blocks.wraith_block.SoulBrazierTile;
import alexthw.ars_elemental.event.Events;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Restriction(require = @Condition("ars_elemental"))
@Mixin(value = Events.class, remap = false)
public abstract class EventsMixin {
    @Inject(method = "onLivingExperienceDrop", at = @At("HEAD"), cancellable = true, remap = false)
    private static void milf$scanLoadedBrazierEntities(LivingExperienceDropEvent event, CallbackInfo ci) {
        ci.cancel();
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide || event.getDroppedExperience() <= 0) {
            return;
        }
        BlockPos center = entity.blockPosition();
        int minX = center.getX() - 8;
        int maxX = center.getX() + 8;
        int minY = center.getY() - 8;
        int maxY = center.getY() + 8;
        int minZ = center.getZ() - 8;
        int maxZ = center.getZ() + 8;
        List<SoulBrazierTile> braziers = null;
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk levelChunk)) {
                    continue;
                }
                for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (blockEntity instanceof SoulBrazierTile brazier
                            && pos.getX() >= minX && pos.getX() <= maxX
                            && pos.getY() >= minY && pos.getY() <= maxY
                            && pos.getZ() >= minZ && pos.getZ() <= maxZ) {
                        if (braziers == null) {
                            braziers = new ArrayList<>();
                        }
                        braziers.add(brazier);
                    }
                }
            }
        }
        if (braziers == null) {
            return;
        }
        braziers.sort(Comparator.<SoulBrazierTile>comparingInt(b -> b.getBlockPos().getZ())
                .thenComparingInt(b -> b.getBlockPos().getY())
                .thenComparingInt(b -> b.getBlockPos().getX()));
        for (SoulBrazierTile brazier : braziers) {
            int dropped = event.getDroppedExperience();
            int absorbed = brazier.absorbDroppedXp(dropped);
            if (absorbed > 0) {
                event.setDroppedExperience(dropped - absorbed);
                if (event.getDroppedExperience() <= 0) {
                    event.setCanceled(true);
                }
                return;
            }
        }
    }
}
