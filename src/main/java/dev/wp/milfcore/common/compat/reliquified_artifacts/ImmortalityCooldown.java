package dev.wp.milfcore.common.compat.reliquified_artifacts;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatStackingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.RelicData;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import net.minecraft.world.entity.player.Player;

import java.util.Map;

public final class ImmortalityCooldown {
    private static final String ABILITY = "heart";
    private static final String DURATION = "immortality_duration";
    private static final String COOLDOWN = "immortality_cooldown";

    private ImmortalityCooldown() {
    }

    public static void addTo(RelicTemplate template) {
        Map<String, AbilityStatTemplate> stats = template.getAbilities().getAbilities().get(ABILITY).getStats();
        AbilityStatTemplate duration = stats.get(DURATION);
        AbilityStatStackingTemplate stacking = duration.getStacking();
        stats.put(DURATION, duration.toBuilder()
                .stacking(stacking.toBuilder().condition(stacking.getCondition().and(ImmortalityCooldown::isReady)).build())
                .build());
        stats.put(COOLDOWN, AbilityStatTemplate.builder(COOLDOWN)
                .stacking(StatStackingType.PARALLEL)
                .initialValue(120.0, 120.0)
                .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 60.0)
                .formatValue(value -> MathUtils.round(value, 1))
                .build());
    }

    public static void start(RelicStacks.Entry source) {
        int ticks = (int) Math.round(source.stat(COOLDOWN) * 20.0);
        if (ticks > 0 && source.entity() instanceof Player player) player.getCooldowns().addCooldown(source.stack().getItem(), ticks);
    }

    private static boolean isReady(AbilityData ability) {
        RelicData relic = ability.getAbilitiesData().getRelicData();
        return !(relic.getEntity() instanceof Player player) || !player.getCooldowns().isOnCooldown(relic.getStack().getItem());
    }
}
