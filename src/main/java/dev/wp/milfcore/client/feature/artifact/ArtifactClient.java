package dev.wp.milfcore.client.feature.artifact;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.ArtifactStep;
import dev.wp.milfcore.common.items.artifact.UnknownArtifacts;
import dev.wp.milfcore.networking.payloads.ArtifactFeedPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class ArtifactClient {
    enum State {IDLE, FEEDING, REFUSING, RAISING, MINIGAME, OPENING, SHOWING_RELIC}

    private static final int FEED_TICKS = 10;
    private static final int FEED_ABSORB_TICK = 7;
    private static final int REFUSE_TICKS = 12;
    private static final int REFUSE_SHAKE_TICK = 4;
    private static final int RAISE_TICKS = 14;
    private static final int OPEN_TICKS = 5;
    private static final int OPEN_TIMEOUT = 60;
    private static final int SHAKE_TICKS = 10;
    private static final int FLASH_TICKS = 6;

    private static State state = State.IDLE;
    private static int stateTicks;
    private static int usedSlot;
    private static int shakeTicks;
    private static int flashTicks;
    private static float offhandHeight;
    private static float lastOffhandHeight;

    private static RevealStyle style = RevealStyle.COMMON;
    private static ItemStack openedArtifact = ItemStack.EMPTY;
    private static ItemStack offeredItem = ItemStack.EMPTY;
    private static boolean finalItem;

    private static boolean attackReleased = true;
    private static boolean keepFeeding;
    private static int expectedProgress;

    private ArtifactClient() {
    }

    static State state() {
        return state;
    }

    static RevealStyle style() {
        return style;
    }

    static ItemStack openedArtifact() {
        return openedArtifact;
    }

    static ItemStack offeredItem() {
        return offeredItem;
    }

    static boolean isActive(LocalPlayer player) {
        return state == State.OPENING || state == State.SHOWING_RELIC || UnknownArtifacts.is(player.getMainHandItem());
    }

    static float stateProgress(float partialTick) {
        int duration = switch (state) {
            case FEEDING -> FEED_TICKS;
            case REFUSING -> REFUSE_TICKS;
            case RAISING -> RAISE_TICKS;
            case OPENING -> OPEN_TICKS;
            case SHOWING_RELIC -> style.showTicks;
            case IDLE, MINIGAME -> 1;
        };
        return Math.min(1F, (stateTicks + partialTick) / duration);
    }

    static float openProgress(float partialTick) {
        return switch (state) {
            case RAISING -> 0.2F * stateProgress(partialTick);
            case MINIGAME -> Mth.lerp(ArtifactMinigame.progress(), 0.2F, 1F);
            case OPENING -> 1F;
            default -> 0F;
        };
    }

    static float shakeAmount(float partialTick) {
        return Math.max(0F, shakeTicks - partialTick) / SHAKE_TICKS;
    }

    static float flashAmount(float partialTick) {
        return Math.max(0F, flashTicks - partialTick) / FLASH_TICKS;
    }

    static float offhandHeight(float partialTick) {
        return Mth.lerp(partialTick, lastOffhandHeight, offhandHeight);
    }

    static void flash() {
        flashTicks = FLASH_TICKS;
    }

    static void shake(LocalPlayer player) {
        shakeTicks = SHAKE_TICKS;
        HandParticles.smoke(ArtifactHandRenderer.artifactPos());
        player.playSound(SoundEvents.VAULT_INSERT_ITEM_FAIL, 0.8F, 1F);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (!minecraft.options.keyAttack.isDown()) {
            attackReleased = true;
            keepFeeding = false;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (player == null || !isActive(player) || state != State.IDLE && player.getInventory().selected != usedSlot) {
            reset();
            return;
        }

        HandParticles.tick();
        shakeTicks = Math.max(0, shakeTicks - 1);
        flashTicks = Math.max(0, flashTicks - 1);
        lastOffhandHeight = offhandHeight;
        boolean offhandVisible = state != State.IDLE || keepFeeding || !player.getOffhandItem().isEmpty();
        offhandHeight = Mth.approach(offhandHeight, offhandVisible ? 1F : 0F, 0.25F);

        stateTicks++;
        switch (state) {
            case IDLE -> {
                if (keepFeeding && UnknownArtifacts.progress(player.getMainHandItem()) >= expectedProgress) {
                    useArtifact(player);
                }
            }
            case FEEDING -> tickFeeding(player);
            case REFUSING -> tickRefusing(player);
            case RAISING -> {
                if (stateTicks >= RAISE_TICKS) {
                    setState(player, State.MINIGAME);
                }
            }
            case MINIGAME -> {
                ArtifactMinigame.tick(player);
                if (ArtifactMinigame.finished()) {
                    setState(player, State.OPENING);
                    PacketDistributor.sendToServer(ArtifactFeedPayload.INSTANCE);
                }
            }
            case OPENING -> tickOpening(player);
            case SHOWING_RELIC -> {
                if (stateTicks >= style.showTicks) {
                    reset();
                    ItemInHandRenderer handRenderer = minecraft.gameRenderer.itemInHandRenderer;
                    handRenderer.itemUsed(InteractionHand.MAIN_HAND);
                    handRenderer.itemUsed(InteractionHand.OFF_HAND);
                }
            }
        }

        if (state == State.IDLE || state == State.FEEDING || state == State.REFUSING) {
            RequiredItemsRenderer.tick(player);
        } else {
            RequiredItemsRenderer.clear();
        }
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !event.isAttack() || !isActive(player)) {
            return;
        }
        event.setSwingHand(false);
        event.setCanceled(true);
        if (!attackReleased) {
            return;
        }
        if (state == State.MINIGAME) {
            attackReleased = false;
            ArtifactMinigame.click(player);
        } else if (state == State.IDLE && !player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            attackReleased = false;
            useArtifact(player);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        float effectScale = Minecraft.getInstance().options.fovEffectScale().get().floatValue();
        event.setNewFovModifier(event.getNewFovModifier() * (1F - 0.07F * openProgress(0F) * effectScale));
    }

    private static void useArtifact(LocalPlayer player) {
        ItemStack artifact = player.getMainHandItem();
        ItemStack offhandItem = player.getOffhandItem();
        ArtifactStep step = UnknownArtifacts.step(artifact);
        keepFeeding = false;
        if (step != null && step.done()) {
            startOpening(player);
            return;
        }
        if (step == null || !offhandItem.isEmpty() && !step.accepts(offhandItem)) {
            refuse(player, offhandItem);
            return;
        }
        ItemStack accepted = step.findIn(player);
        if (accepted.isEmpty()) {
            refuse(player, ItemStack.EMPTY);
            return;
        }
        keepFeeding = true;
        expectedProgress = UnknownArtifacts.progress(artifact) + 1;
        finalItem = step.last();
        offeredItem = accepted.copyWithCount(1);
        setState(player, State.FEEDING);
    }

    private static void refuse(LocalPlayer player, ItemStack item) {
        offeredItem = item.copyWithCount(1);
        setState(player, State.REFUSING);
    }

    private static void startOpening(LocalPlayer player) {
        openedArtifact = player.getMainHandItem().copy();
        style = RevealStyle.of(UnknownArtifacts.tier(openedArtifact));
        ArtifactMinigame.start(style);
        player.playSound(SoundEvents.VAULT_ACTIVATE, 0.8F, 0.9F);
        setState(player, State.RAISING);
    }

    private static void tickFeeding(LocalPlayer player) {
        if (stateTicks == FEED_ABSORB_TICK) {
            PacketDistributor.sendToServer(ArtifactFeedPayload.INSTANCE);
            flash();
            HandParticles.itemCrumbs(offeredItem, ArtifactHandRenderer.offeredItemPos(), ArtifactHandRenderer.artifactPos());
            HandParticles.sparks(ArtifactHandRenderer.artifactPos(), RevealStyle.COMMON.color, 6, 0.018F);
        }
        if (stateTicks < FEED_TICKS) {
            return;
        }
        offeredItem = ItemStack.EMPTY;
        if (finalItem) {
            startOpening(player);
        } else {
            setState(player, State.IDLE);
        }
    }

    private static void tickRefusing(LocalPlayer player) {
        if (stateTicks == REFUSE_SHAKE_TICK) {
            shake(player);
        }
        if (stateTicks >= REFUSE_TICKS) {
            offeredItem = ItemStack.EMPTY;
            setState(player, State.IDLE);
        }
    }

    private static void tickOpening(LocalPlayer player) {
        if (stateTicks >= OPEN_TICKS && !UnknownArtifacts.is(player.getMainHandItem())) {
            setState(player, State.SHOWING_RELIC);
            playOpeningEffects(player);
        } else if (stateTicks >= OPEN_TIMEOUT) {
            setState(player, State.IDLE);
        }
    }

    private static void playOpeningEffects(LocalPlayer player) {
        HandParticles.clear();
        HandParticles.shards(ArtifactHandRenderer.artifactPos());
        HandParticles.sparks(ArtifactHandRenderer.artifactPos(), style.color, style.sparks, 0.05F);
        player.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1F, 0.8F);
        player.playSound(SoundEvents.VAULT_OPEN_SHUTTER, 1F, 1F);
        if (style != RevealStyle.COMMON) {
            player.playSound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.5F, 0.9F);
            player.playSound(SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.6F, 1F);
        }
        if (style == RevealStyle.MYTHIC) {
            player.playSound(SoundEvents.BELL_BLOCK, 1F, 0.7F);
        }
    }

    private static void setState(LocalPlayer player, State newState) {
        state = newState;
        stateTicks = 0;
        usedSlot = player.getInventory().selected;
    }

    private static void reset() {
        state = State.IDLE;
        stateTicks = shakeTicks = flashTicks = 0;
        offhandHeight = lastOffhandHeight = 0F;
        offeredItem = ItemStack.EMPTY;
        keepFeeding = false;
        HandParticles.clear();
        RequiredItemsRenderer.clear();
    }
}
