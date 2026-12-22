package dev.wp.milfcore.client.feature.artifact;

import dev.wp.milfcore.common.items.artifact.ArtifactTier;

enum RevealStyle {
    COMMON(0xFFE08A, 3, 9, 22, 26),
    EPIC(0xC79BFF, 4, 14, 34, 34),
    MYTHIC(0xFFB347, 5, 20, 48, 44);

    final int color;
    final int hits;
    final int rays;
    final int sparks;
    final int showTicks;

    RevealStyle(int color, int hits, int rays, int sparks, int showTicks) {
        this.color = color;
        this.hits = hits;
        this.rays = rays;
        this.sparks = sparks;
        this.showTicks = showTicks;
    }

    static RevealStyle of(ArtifactTier tier) {
        return valueOf(tier.name());
    }
}
