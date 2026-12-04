package dev.wp.milfcore.client.pouch;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.client.ClientConfig;
import dev.wp.milfcore.common.pouch.TemporalPouches;
import dev.wp.milfcore.networking.payloads.PouchUsePayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class TemporalPouchClient {

    public static final KeyMapping USE_POUCH = new KeyMapping(
            "key.milfcore.use_pouch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.milfcore");
    public static final KeyMapping TOGGLE_HUD = new KeyMapping(
            "key.milfcore.toggle_pouch_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "key.categories.milfcore");

    private static final int HUD_RESCAN_TICKS = 20;
    private static final int HUD_Y = 19;
    private static final int HUD_Y_RAISED = 38;
    private static final PouchSlotCache POUCH_CACHE = new PouchSlotCache();

    private static ItemStack hudPouch = ItemStack.EMPTY;
    private static long hudSeconds;
    private static int hudAge;

    private TemporalPouchClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(USE_POUCH);
        event.register(TOGGLE_HUD);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (USE_POUCH.consumeClick()) {
            if (minecraft.screen == null
                    && minecraft.player != null
                    && minecraft.hitResult instanceof BlockHitResult hit) {
                PacketDistributor.sendToServer(new PouchUsePayload(hit.getBlockPos()));
            }
        }
        boolean toggled = false;
        while (TOGGLE_HUD.consumeClick()) {
            ClientConfig.TEMPORAL_POUCH_HUD.set(!ClientConfig.TEMPORAL_POUCH_HUD.get());
            ClientConfig.TEMPORAL_POUCH_HUD.save();
            toggled = true;
        }
        if (minecraft.player == null) {
            clearHud();
            POUCH_CACHE.reset();
            return;
        }
        if (!ClientConfig.TEMPORAL_POUCH_HUD.get()) {
            clearHud();
            return;
        }
        if (toggled) {
            refreshHud(minecraft.player);
            return;
        }
        if (hudPouch.isEmpty()) {
            if (++hudAge >= HUD_RESCAN_TICKS) {
                refreshHud(minecraft.player);
            }
            return;
        }
        updateHud(minecraft.player);
    }

    private static void updateHud(Player player) {
        ItemStack pouch = POUCH_CACHE.current(player);
        if (pouch.isEmpty()) {
            refreshHud(player);
            return;
        }
        hudPouch = pouch;
        hudSeconds = TemporalPouches.storedTimeSeconds(pouch);
    }

    private static void refreshHud(Player player) {
        hudPouch = POUCH_CACHE.find(player);
        hudSeconds = hudPouch.isEmpty() ? 0L : TemporalPouches.storedTimeSeconds(hudPouch);
        hudAge = 0;
    }

    private static void clearHud() {
        hudPouch = ItemStack.EMPTY;
        hudSeconds = 0L;
        hudAge = 0;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || !ClientConfig.TEMPORAL_POUCH_HUD.get()) {
            return;
        }
        if (hudPouch.isEmpty()) {
            return;
        }
        String time = formatTime(hudSeconds);
        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        int x = screenWidth / 2 + 95;
        int width = 18 + minecraft.font.width(time);
        if (x + width > screenWidth - 2) {
            x = screenWidth - 2 - width;
        }
        int y = screenHeight - (StorageHudOverlap.coversRightOfHotbar(minecraft.player) ? HUD_Y_RAISED : HUD_Y);
        graphics.renderItem(hudPouch, x, y);
        graphics.drawString(minecraft.font, time, x + 18, y + 3, 0xFFFFFFFF, true);
    }

    private static String formatTime(long seconds) {
        long hours = seconds / 3600L;
        long minutes = seconds / 60L;
        if (hours > 0L) {
            return String.format(Locale.ROOT, "%dh %dm %ds", hours, minutes % 60L, seconds % 60L);
        }
        if (minutes > 0L) {
            return String.format(Locale.ROOT, "%dm %ds", minutes, seconds % 60L);
        }
        return seconds + "s";
    }
}
