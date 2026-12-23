package dev.wp.milfcore.mixin.client.minecraft;

import dev.wp.milfcore.client.feature.creative.DeferredSearchTrees;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.IdentityHashMap;
import java.util.Map;

@Restriction(require = @Condition("betterstats"))
@Mixin(SessionSearchTrees.class)
public abstract class SessionSearchTreesMixin implements DeferredSearchTrees {
    @Shadow
    @Final
    private static SessionSearchTrees.Key RECIPE_COLLECTIONS;

    @Shadow
    @Final
    public static SessionSearchTrees.Key CREATIVE_NAMES;

    @Shadow
    @Final
    public static SessionSearchTrees.Key CREATIVE_TAGS;

    @Shadow
    @Final
    private Map<SessionSearchTrees.Key, Runnable> reloaders;

    @Unique
    private final Map<SessionSearchTrees.Key, Runnable> milf$pending = new IdentityHashMap<>();

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private void milf$deferCreativeTrees(SessionSearchTrees.Key key, Runnable reloader, CallbackInfo ci) {
        if (key == RECIPE_COLLECTIONS) return;
        this.reloaders.put(key, reloader);
        this.milf$pending.put(key, reloader);
        ci.cancel();
    }

    @Inject(method = "creativeNameSearch(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)Lnet/minecraft/client/searchtree/SearchTree;", at = @At("HEAD"))
    private void milf$buildNamesOnUse(SessionSearchTrees.Key key, CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        milf$flush(key);
    }

    @Inject(method = "creativeTagSearch(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)Lnet/minecraft/client/searchtree/SearchTree;", at = @At("HEAD"))
    private void milf$buildTagsOnUse(SessionSearchTrees.Key key, CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        milf$flush(key);
    }

    @Inject(method = "rebuildAfterLanguageChange", at = @At("HEAD"))
    private void milf$dropPendingBeforeReload(CallbackInfo ci) {
        this.milf$pending.clear();
    }

    @Override
    public void milf$flushSearchTab() {
        milf$flush(CREATIVE_NAMES);
        milf$flush(CREATIVE_TAGS);
    }

    @Unique
    private void milf$flush(SessionSearchTrees.Key key) {
        Runnable reloader = this.milf$pending.remove(key);
        if (reloader != null) reloader.run();
    }
}
