package dev.wp.milfcore.common.feature.artifact;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.util.Arrays;
import java.util.Locale;

public enum ArtifactTier implements StringRepresentable {
    COMMON,
    EPIC,
    MYTHIC;

    public static final Codec<ArtifactTier> CODEC = StringRepresentable.fromEnum(ArtifactTier::values);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ArtifactTier byName(String name) {
        return Arrays.stream(values()).filter(tier -> tier.getSerializedName().equals(name)).findFirst().orElse(COMMON);
    }
}
