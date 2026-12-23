package dev.wp.milfcore.mixin.client.lodestone;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import team.lodestar.lodestone.systems.sound.CachedBlockEntitySoundInstance;

import java.util.Map;

@Restriction(require = @Condition("lodestone"))
@Mixin(value = CachedBlockEntitySoundInstance.class, remap = false)
public interface CachedBlockEntitySoundInstanceAccessor {
    @Accessor(value = "ACTIVE_SOUNDS", remap = false)
    static Map<BlockPos, CachedBlockEntitySoundInstance<?>> milf$activeSounds() {
        throw new AssertionError();
    }
}
