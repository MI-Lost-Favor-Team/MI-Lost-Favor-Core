package dev.wp.milfcore.client.feature.artifact;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

final class ArtifactMinigame {
    private static final int MAX_INTERVAL = 24;
    private static final int RING_TICKS = 8;

    private static RevealStyle style = RevealStyle.COMMON;
    private static int hits;
    private static int beat;
    private static int lastUsedBeat;
    private static int ticksSinceBeat;
    private static int interval;
    private static int totalTicks;

    private ArtifactMinigame() {
    }

    static void start(RevealStyle newStyle) {
        style = newStyle;
        hits = beat = lastUsedBeat = ticksSinceBeat = totalTicks = 0;
        interval = MAX_INTERVAL;
    }

    static boolean finished() {
        return hits >= style.hits;
    }

    static float progress() {
        return (float) hits / style.hits;
    }

    static float pulse(float partialTick) {
        return beat == 0 ? 0F : Math.max(0F, 1F - (ticksSinceBeat + partialTick) / 6F);
    }

    static void tick(LocalPlayer player) {
        totalTicks++;
        ticksSinceBeat++;
        if (ticksSinceBeat == interval - RING_TICKS) HandParticles.ring(ArtifactHandRenderer.artifactPos(), style.color, RING_TICKS);
        if (ticksSinceBeat < interval) return;
        beat++;
        ticksSinceBeat = 0;
        interval = Math.max(14, MAX_INTERVAL - 3 * hits);
        player.playSound(SoundEvents.WARDEN_HEARTBEAT, 1F, 0.8F + 0.4F * progress());
        if (beat == 3 && hits == 0) player.displayClientMessage(Component.translatable("milf.artifact.strike", Component.keybind("key.attack")), true);
        if (totalTicks >= 300 && lastUsedBeat < beat) {
            lastUsedBeat = beat;
            hit(player);
        }
    }

    static void click(LocalPlayer player) {
        boolean late = beat > 0 && ticksSinceBeat <= 6;
        boolean early = ticksSinceBeat >= interval - 3;
        int clickedBeat = late ? beat : beat + 1;
        if (clickedBeat <= lastUsedBeat) return;
        lastUsedBeat = clickedBeat;
        if (late || early) hit(player);
        else ArtifactClient.shake(player);
    }

    private static void hit(LocalPlayer player) {
        hits++;
        ArtifactClient.flash();
        HandParticles.shards(ArtifactHandRenderer.artifactPos());
        HandParticles.sparks(ArtifactHandRenderer.artifactPos(), style.color, 8, 0.03F);
        player.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9F, 0.9F + 0.4F * progress());
    }
}
