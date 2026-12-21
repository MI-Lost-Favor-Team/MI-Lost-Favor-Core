package dev.wp.milfcore.client.feature.artifact;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.ArtifactStep;
import dev.wp.milfcore.common.items.artifact.UnknownArtifacts;
import dev.wp.milfcore.networking.payloads.ArtifactFeedPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = MILostFavorCore.MOD_ID, value = Dist.CLIENT)
public final class ArtifactClient {
    private static final int FEED_TICKS = 10;
    private static final int ABSORB_AT = 3;
    private static final int REVEAL_TICKS = 30;
    private static final int REFUSE_TICKS = 8;

    private static ItemStack fedItem = ItemStack.EMPTY;
    private static boolean fedLast;
    private static int feedTicks;
    private static int revealTicks;
    private static int refuseTicks;
    private static ItemStack hintItem = ItemStack.EMPTY;

    private static boolean attackReleased = true;
    private static boolean holding;
    private static int expectedProgress;

    private ArtifactClient() {
    }

    static ItemStack fedItem() {
        return fedItem;
    }

    static ItemStack hintItem() {
        return hintItem;
    }

    static float feedProgress(float partialTick) {
        return feedTicks <= 0 ? 1F : Mth.clampedMap(feedTicks - partialTick, FEED_TICKS, 0F, 0F, 1F);
    }

    static float reveal(float partialTick) {
        return revealTicks <= 0 ? 0F : Mth.clampedMap(revealTicks - partialTick, REVEAL_TICKS, 0F, 0F, 1F);
    }

    static float refuse(float partialTick) {
        return Math.max(0F, refuseTicks - partialTick) / REFUSE_TICKS;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (!minecraft.options.keyAttack.isDown()) {
            attackReleased = true;
            holding = false;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (player == null || !UnknownArtifacts.is(player.getMainHandItem())) {
            hintItem = ItemStack.EMPTY;
            feedTicks = revealTicks = refuseTicks = 0;
            fedItem = ItemStack.EMPTY;
            holding = false;
            return;
        }

        if (revealTicks > 0) {
            revealTicks--;
            if (revealTicks == 0) {
                PacketDistributor.sendToServer(ArtifactFeedPayload.INSTANCE);
            }
        }
        refuseTicks = Math.max(0, refuseTicks - 1);
        if (feedTicks > 0) {
            feedTicks--;
            if (feedTicks == ABSORB_AT) {
                absorbFedItem();
            }
            if (feedTicks == 0) {
                fedItem = ItemStack.EMPTY;
            }
        }
        if (holding && feedTicks == 0 && revealTicks == 0 && UnknownArtifacts.progress(player.getMainHandItem()) >= expectedProgress) {
            feed(player);
        }
        hintItem = revealTicks > 0 ? ItemStack.EMPTY : requiredItem(player);
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !event.isAttack() || !UnknownArtifacts.is(player.getMainHandItem())) {
            return;
        }
        event.setSwingHand(false);
        event.setCanceled(true);
        if (!attackReleased || feedTicks > 0 || revealTicks > 0
                || player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return;
        }
        attackReleased = false;
        feed(player);
    }

    private static void feed(LocalPlayer player) {
        ItemStack artifact = player.getMainHandItem();
        ArtifactStep step = UnknownArtifacts.step(artifact);
        holding = false;
        if (step == null) {
            refuseTicks = REFUSE_TICKS;
            return;
        }
        if (step.done()) {
            revealTicks = REVEAL_TICKS;
            return;
        }
        ItemStack offered = step.findIn(player);
        if (offered.isEmpty()) {
            refuseTicks = REFUSE_TICKS;
            return;
        }
        holding = true;
        expectedProgress = UnknownArtifacts.progress(artifact) + 1;
        fedItem = offered.copyWithCount(1);
        fedLast = step.last();
        feedTicks = FEED_TICKS;
    }

    private static void absorbFedItem() {
        PacketDistributor.sendToServer(ArtifactFeedPayload.INSTANCE);
        if (fedLast) {
            revealTicks = REVEAL_TICKS;
        }
    }

    private static ItemStack requiredItem(LocalPlayer player) {
        ArtifactStep step = UnknownArtifacts.step(player.getMainHandItem());
        if (step == null) {
            return ItemStack.EMPTY;
        }
        ItemStack[] options = step.ingredient().map(SizedIngredient::getItems).orElse(new ItemStack[0]);
        if (options.length == 0) {
            return ItemStack.EMPTY;
        }
        return options[player.tickCount / 20 % options.length].copyWithCount(step.remaining());
    }
}
