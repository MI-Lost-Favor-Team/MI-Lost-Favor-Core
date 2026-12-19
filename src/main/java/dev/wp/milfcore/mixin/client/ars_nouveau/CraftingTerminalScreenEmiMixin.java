package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen;
import com.hollingsworth.arsnouveau.client.container.IAutoFillTerminal;
import com.hollingsworth.arsnouveau.client.gui.NoShadowTextField;
import dev.emi.emi.api.EmiApi;
import dev.wp.milfcore.client.compat.ars_nouveau.LecternSearchTranslation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(
        require = {
                @Condition("ars_nouveau"),
                @Condition("emi")
        }
)
@Mixin(CraftingTerminalScreen.class)
public abstract class CraftingTerminalScreenEmiMixin {
    @Shadow
    protected NoShadowTextField searchField;
    @Shadow
    protected int searchType;
    @Shadow
    private String searchLast;

    @Unique
    private boolean milf$pulledFromViewer;
    @Unique
    private boolean milf$storedSearchPending;
    @Unique
    private String milf$lastViewer;

    @Inject(method = "containerTick", at = @At("HEAD"))
    private void milf$pullEmiSearch(CallbackInfo ci) {
        if (this.searchType != 1) {
            this.milf$lastViewer = null;
            return;
        }
        String viewer = EmiApi.getSearchText();
        String current = this.searchField.getValue().trim();
        if (!this.milf$storedSearchPending && !this.searchLast.equals(current)) {
            return;
        }
        if (!this.milf$storedSearchPending && viewer.equals(this.milf$lastViewer)) {
            return;
        }
        this.milf$storedSearchPending = false;
        this.milf$lastViewer = viewer;
        String translated = LecternSearchTranslation.fromEmi(viewer);
        String adopted = translated == null ? "" : translated;
        this.milf$pulledFromViewer = true;
        if (!adopted.trim().equals(current)) {
            this.searchField.setValue(adopted);
        }
    }

    @Redirect(
            method = "updateSearch",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/hollingsworth/arsnouveau/client/container/IAutoFillTerminal;sync(Ljava/lang/String;)V"
            )
    )
    private void milf$skipViewerEcho(String searchString) {
        if (!this.milf$pulledFromViewer) {
            IAutoFillTerminal.sync(searchString);
            this.milf$lastViewer = EmiApi.getSearchText();
            return;
        }
        for (IAutoFillTerminal.ISearchHandler handler : IAutoFillTerminal.updateSearch) {
            String viewer = handler.getSearch();
            if (viewer == null || (!viewer.equals(this.milf$lastViewer) && !viewer.trim().equals(searchString))) {
                handler.setSearch(searchString);
            }
        }
    }

    @Inject(method = "updateSearch", at = @At("TAIL"))
    private void milf$clearPullFlag(CallbackInfo ci) {
        this.milf$pulledFromViewer = false;
    }

    @Inject(
            method = "onPacket",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/hollingsworth/arsnouveau/client/gui/NoShadowTextField;setValue(Ljava/lang/String;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void milf$noteStoredSearch(CallbackInfo ci) {
        this.milf$storedSearchPending = true;
    }
}
