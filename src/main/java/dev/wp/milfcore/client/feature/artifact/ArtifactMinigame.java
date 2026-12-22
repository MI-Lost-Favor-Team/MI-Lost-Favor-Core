package dev.wp.milfcore.client.feature.artifact;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

final class ArtifactMinigame {
    private static final int MAX_INTERVAL = 24;
    private static final int MIN_INTERVAL = 14;
    private static final int EARLY_TICKS = 3;
    private static final int LATE_TICKS = 6;
    private static final int RING_TICKS = 8;
    private static final int PULSE_TICKS = 6;
    private static final int AUTO_HIT_AFTER = 300;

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
        return beat == 0 ? 0F : Math.max(0F, 1F - (ticksSinceBeat + partialTick) / PULSE_TICKS);
    }

    static void tick(LocalPlayer player) {
        totalTicks++;
        ticksSinceBeat++;
        if (ticksSinceBeat == interval - RING_TICKS) {
            HandParticles.ring(ArtifactHandRenderer.artifactPos(), style.color, RING_TICKS);
        }
        if (ticksSinceBeat < interval) {
            return;
        }
        beat++;
        ticksSinceBeat = 0;
        interval = Math.max(MIN_INTERVAL, MAX_INTERVAL - 3 * hits);
        player.playSound(SoundEvents.WARDEN_HEARTBEAT, 1F, 0.8F + 0.4F * progress());
        if (beat == 3 && hits == 0) {
            player.displayClientMessage(Component.translatable("milf.artifact.strike", Component.keybind("key.attack")), true);
        }
        if (totalTicks >= AUTO_HIT_AFTER && lastUsedBeat < beat) {
            lastUsedBeat = beat;
            hit(player);
        }
    }

    static void click(LocalPlayer player) {
        boolean late = beat > 0 && ticksSinceBeat <= LATE_TICKS;
        boolean early = ticksSinceBeat >= interval - EARLY_TICKS;
        int clickedBeat = late ? beat : beat + 1;
        if (clickedBeat <= lastUsedBeat) {
            return;
        }
        lastUsedBeat = clickedBeat;
        if (late || early) {
            hit(player);
        } else {
            ArtifactClient.shake(player);
        }
    }

    private static void hit(LocalPlayer player) {
        hits++;
        ArtifactClient.flash();
        HandParticles.smallShards(ArtifactHandRenderer.artifactPos());
        HandParticles.sparks(ArtifactHandRenderer.artifactPos(), style.color, 8, 0.03F);
        player.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9F, 0.9F + 0.4F * progress());
    }
}
