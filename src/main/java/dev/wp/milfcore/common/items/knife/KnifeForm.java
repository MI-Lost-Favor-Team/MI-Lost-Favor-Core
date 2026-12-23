package dev.wp.milfcore.common.items.knife;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.Nullable;

public enum KnifeForm implements StringRepresentable {
    ARTHANA("arthana", null, Tiers.GOLD, 5),
    ATHAME("athame", ARTHANA, Tiers.DIAMOND, 5),
    HALLOWED("hallowed", ATHAME, Tiers.DIAMOND, 6),
    DEFILED("defiled", ATHAME, Tiers.DIAMOND, 6);

    public static final Codec<KnifeForm> CODEC = StringRepresentable.fromEnum(KnifeForm::values);
    public static final StreamCodec<FriendlyByteBuf, KnifeForm> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(KnifeForm.class);

    private final String name;
    private final @Nullable KnifeForm previous;
    private final ItemAttributeModifiers attributes;

    KnifeForm(String name, @Nullable KnifeForm previous, Tier tier, int damage) {
        this.name = name;
        this.previous = previous;
        this.attributes = SwordItem.createAttributes(tier, damage, -2F);
    }

    public ItemAttributeModifiers attributes() {
        return attributes;
    }

    public boolean includes(KnifeForm form) {
        return this == form || previous != null && previous.includes(form);
    }

    public boolean hasChosenPath() {
        return includes(HALLOWED) || includes(DEFILED);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
