package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import com.hollingsworth.arsnouveau.client.container.SlotStorage;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Restriction(require = @Condition("ars_nouveau"))
@Mixin(CraftingTerminalMenu.class)
public abstract class CraftingTerminalMenuMixin {
    @Shadow
    protected List<SlotStorage> storageSlotList;

    @Inject(method = "init", at = @At("TAIL"))
    private void milf$enlargeStorageGrid(CallbackInfo ci) {
        storageSlotList.clear();
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 9; col++) {
                storageSlotList.add(new SlotStorage(13 + col * 18, 21 + row * 18, row < 3));
            }
        }
    }
}
