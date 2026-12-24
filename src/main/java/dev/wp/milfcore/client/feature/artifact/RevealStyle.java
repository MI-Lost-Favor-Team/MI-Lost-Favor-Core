package dev.wp.milfcore.client.feature.artifact;

import dev.wp.milfcore.common.items.artifact.ArtifactTier;

enum RevealStyle {
    COMMON(0xFFE08A, 0xCDCDD7, 3, 9, 22, 26),
    EPIC(0xC79BFF, 0xBE6EEB, 4, 14, 34, 34),
    MYTHIC(0xFFB347, 0xFFAA32, 5, 20, 48, 44);

    final int color;
    final int windowColor;
    final int hits;
    final int rays;
    final int sparks;
    final int showTicks;

    RevealStyle(int color, int windowColor, int hits, int rays, int sparks, int showTicks) {
        this.color = color;
        this.windowColor = windowColor;
        this.hits = hits;
        this.rays = rays;
        this.sparks = sparks;
        this.showTicks = showTicks;
    }

    static RevealStyle of(ArtifactTier tier) {
        return valueOf(tier.name());
    }
}
