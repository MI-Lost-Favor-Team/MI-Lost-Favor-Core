package dev.wp.milfcore.client.feature.creative;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.lang.ref.WeakReference;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class CreativeTabBuildMemo {
    private static volatile int generation;
    private static FeatureFlagSet features;
    private static boolean permissions;
    private static WeakReference<HolderLookup.Provider> holders = new WeakReference<>(null);
    private static int builtGeneration = -1;

    private CreativeTabBuildMemo() {
    }

    public static synchronized boolean unchanged(CreativeModeTab.ItemDisplayParameters parameters) {
        return builtGeneration == generation
                && features != null
                && permissions == parameters.hasPermissions()
                && features.equals(parameters.enabledFeatures())
                && holders.get() == parameters.holders();
    }

    public static synchronized void built(CreativeModeTab.ItemDisplayParameters parameters, int generationAtStart) {
        features = parameters.enabledFeatures();
        permissions = parameters.hasPermissions();
        holders = new WeakReference<>(parameters.holders());
        builtGeneration = generationAtStart;
    }

    public static int generation() {
        return generation;
    }

    public static void invalidate() {
        generation++;
    }

    @SubscribeEvent
    public static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> invalidate());
    }

    @SubscribeEvent
    public static void onTags(TagsUpdatedEvent event) {
        invalidate();
    }

    @SubscribeEvent
    public static void onRecipes(RecipesUpdatedEvent event) {
        invalidate();
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        invalidate();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        invalidate();
    }
}
