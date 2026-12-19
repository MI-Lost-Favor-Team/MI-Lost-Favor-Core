package dev.wp.milfcore.common.compat.simplyswords;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.sweenus.simplyswords.entity.SimplySwordsBeeEntity;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SwarmBeeIndex {
    private static final Map<ServerLevel, Set<SimplySwordsBeeEntity>> BEES = new IdentityHashMap<>();

    private SwarmBeeIndex() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SwarmBeeIndex::onJoin);
        NeoForge.EVENT_BUS.addListener(SwarmBeeIndex::onLeave);
        NeoForge.EVENT_BUS.addListener(SwarmBeeIndex::onUnload);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof SimplySwordsBeeEntity bee && event.getLevel() instanceof ServerLevel level) {
            BEES.computeIfAbsent(level, key -> new LinkedHashSet<>()).add(bee);
        }
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof SimplySwordsBeeEntity bee && event.getLevel() instanceof ServerLevel level) {
            Set<SimplySwordsBeeEntity> bees = BEES.get(level);
            if (bees != null) {
                bees.remove(bee);
            }
        }
    }

    private static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            BEES.remove(level);
        }
    }

    public static List<SimplySwordsBeeEntity> swarmBees(ServerLevel level) {
        List<SimplySwordsBeeEntity> result = new ArrayList<>();
        Set<SimplySwordsBeeEntity> bees = BEES.get(level);
        if (bees != null) {
            for (SimplySwordsBeeEntity bee : bees) {
                if (bee.isHivemindSwarmBee() && bee.isAlive()) {
                    result.add(bee);
                }
            }
        }
        return result;
    }
}
