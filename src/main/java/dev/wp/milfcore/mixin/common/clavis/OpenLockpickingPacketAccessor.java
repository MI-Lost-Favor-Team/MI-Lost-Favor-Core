package dev.wp.milfcore.mixin.common.clavis;

import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.network.packet.OpenLockpickingPacket;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("clavis"))
@Mixin(value = OpenLockpickingPacket.class, remap = false)
public interface OpenLockpickingPacketAccessor {
    @Accessor("blockPos")
    BlockPos milf$blockPos();

    @Accessor("lock")
    Lock milf$lock();
}
