package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen;
import com.hollingsworth.arsnouveau.client.container.IAutoFillTerminal;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.client.gui.NoShadowTextField;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.emi.emi.runtime.EmiTagKey;
import dev.emi.emi.search.EmiSearch;
import dev.wp.milfcore.client.compat.ars_nouveau.LecternEmiStacks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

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
    @Shadow
    private boolean refreshItemList;

    @Unique
    private boolean milf$pulledFromViewer;
    @Unique
    private boolean milf$storedSearchPending;
    @Unique
    private String milf$lastViewer;
    @Unique
    private EmiSearch.CompiledQuery milf$emiQuery;
    @Unique
    private boolean milf$emiTagsCached;

    @Inject(method = "containerTick", at = @At("HEAD"))
    private void milf$pullEmiSearch(CallbackInfo ci) {
        if (this.searchType != 1) {
            this.milf$lastViewer = null;
            return;
        }
        String viewer = EmiApi.getSearchText();
        String current = this.searchField.getValue().trim();
        if (!this.milf$storedSearchPending && !this.searchLast.equals(current)) return;
        if (!this.milf$storedSearchPending && viewer.equals(this.milf$lastViewer)) return;
        this.milf$storedSearchPending = false;
        this.milf$lastViewer = viewer;
        this.milf$pulledFromViewer = true;
        if (!viewer.trim().equals(current)) this.searchField.setValue(viewer);
    }

    @Inject(method = "updateSearch", at = @At("HEAD"))
    private void milf$compileEmiQuery(CallbackInfo ci) {
        this.milf$emiQuery = null;
        if (this.searchType != 1 || !EmiReloadManager.isLoaded()) return;
        String text = this.searchField.getValue().trim();
        if (text.isEmpty() || !this.refreshItemList && this.searchLast.equals(text)) return;
        if (!this.milf$emiTagsCached) milf$cacheEmiTags();
        LecternEmiStacks.refresh();
        this.milf$emiQuery = new EmiSearch.CompiledQuery(text);
    }

    @Unique
    private void milf$cacheEmiTags() {
        Thread search = EmiSearch.searchThread;
        if (search != null) {
            try {
                search.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        EmiTagKey.fromRegistry(BuiltInRegistries.ITEM).forEach(key -> {});
        EmiTagKey.fromRegistry(BuiltInRegistries.BLOCK).forEach(key -> {});
        EmiTagKey.of(ItemTags.PLANKS);
        this.milf$emiTagsCached = true;
    }

    @ModifyExpressionValue(
            method = "updateSearch",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;toLowerCase()Ljava/lang/String;", ordinal = 0)
    )
    private String milf$matchEverythingBeforeEmiFilter(String search) {
        return this.milf$emiQuery == null ? search : "";
    }

    @ModifyReceiver(
            method = "updateSearch",
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;")
    )
    private List<StoredItemStack> milf$emiFilteredStacks(List<StoredItemStack> stacks) {
        if (this.milf$emiQuery == null) return stacks;
        List<StoredItemStack> matching = new ArrayList<>();
        for (StoredItemStack stored : stacks) if (stored != null && stored.getStack() != null && this.milf$emiQuery.test(LecternEmiStacks.of(stored.getStack()))) matching.add(stored);
        return matching;
    }

    @WrapOperation(
            method = "updateSearch",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/hollingsworth/arsnouveau/client/container/IAutoFillTerminal;sync(Ljava/lang/String;)V"
            )
    )
    private void milf$skipViewerEcho(String searchString, Operation<Void> original) {
        if (!this.milf$pulledFromViewer) {
            original.call(searchString);
            this.milf$lastViewer = EmiApi.getSearchText();
            return;
        }
        for (IAutoFillTerminal.ISearchHandler handler : IAutoFillTerminal.updateSearch) {
            String viewer = handler.getSearch();
            if (viewer == null || (!viewer.equals(this.milf$lastViewer) && !viewer.trim().equals(searchString))) handler.setSearch(searchString);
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
