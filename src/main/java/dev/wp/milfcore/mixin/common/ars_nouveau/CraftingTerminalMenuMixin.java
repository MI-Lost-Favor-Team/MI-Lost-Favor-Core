package dev.wp.milfcore.mixin.common.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import dev.wp.milfcore.common.compat.ars_nouveau.LecternTerminal;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(CraftingTerminalMenu.class)
public abstract class CraftingTerminalMenuMixin implements LecternTerminal {
    @Shadow
    protected CraftingLecternTile te;
    @Shadow
    private String selectedTab;

    @Override
    public CraftingLecternTile milf$lectern() {
        return this.te;
    }

    @Override
    public String milf$tab() {
        return this.selectedTab;
    }
}
