package dev.wp.milfcore.common.compat.placebo;

import dev.shadowsoffire.placebo.systems.mixes.JsonMix;
import dev.wp.milfcore.mixin.common.minecraft.PotionBrewingAccessor;
import net.minecraft.world.item.alchemy.PotionBrewing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class BrewingMixes {
    private BrewingMixes() {
    }

    public static void apply(Collection<JsonMix<?>> values, PotionBrewing brewing, boolean add) {
        PotionBrewingAccessor access = (PotionBrewingAccessor) (Object) brewing;
        List<Object> potion = new ArrayList<>(access.milf$potionMixes());
        List<Object> container = new ArrayList<>(access.milf$containerMixes());
        for (JsonMix<?> value : values) {
            List<Object> target = value.type() == JsonMix.Type.POTION ? potion : container;
            Object mix = value.mix();
            if (add) {
                target.add(mix);
            } else {
                target.remove(mix);
            }
        }
        access.milf$setPotionMixes(List.copyOf(potion));
        access.milf$setContainerMixes(List.copyOf(container));
    }
}
