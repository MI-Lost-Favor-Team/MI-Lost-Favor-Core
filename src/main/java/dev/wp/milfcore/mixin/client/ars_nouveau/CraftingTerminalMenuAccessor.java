package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import com.hollingsworth.arsnouveau.client.container.SlotStorage;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(CraftingTerminalMenu.class)
public interface CraftingTerminalMenuAccessor {
    @Accessor("storageSlotList")
    List<SlotStorage> milf$storageSlotList();
}
