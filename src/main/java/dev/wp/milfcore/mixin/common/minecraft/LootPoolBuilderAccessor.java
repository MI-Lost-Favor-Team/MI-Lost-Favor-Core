package dev.wp.milfcore.mixin.common.minecraft;

import com.google.common.collect.ImmutableList;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("architectury"))
@Mixin(LootPool.Builder.class)
public interface LootPoolBuilderAccessor {
    @Accessor("entries")
    ImmutableList.Builder<LootPoolEntryContainer> milf$entries();

    @Mutable
    @Accessor("entries")
    void milf$setEntries(ImmutableList.Builder<LootPoolEntryContainer> entries);
}
