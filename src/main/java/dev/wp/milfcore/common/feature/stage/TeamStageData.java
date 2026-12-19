package dev.wp.milfcore.common.feature.stage;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TeamStageData extends SavedData {
    private static final String NAME = MILostFavorCore.MOD_ID + "_team_stages";

    private final Map<UUID, Set<String>> teams = new HashMap<>();

    public static TeamStageData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TeamStageData::new, TeamStageData::load), NAME);
    }

    private static TeamStageData load(CompoundTag tag, HolderLookup.Provider registries) {
        TeamStageData data = new TeamStageData();
        for (String team : tag.getAllKeys()) {
            Set<String> stages = new HashSet<>();
            for (Tag stage : tag.getList(team, Tag.TAG_STRING)) {
                stages.add(stage.getAsString());
            }
            data.teams.put(UUID.fromString(team), stages);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        teams.forEach((team, stages) -> {
            ListTag list = new ListTag();
            stages.forEach(stage -> list.add(StringTag.valueOf(stage)));
            tag.put(team.toString(), list);
        });
        return tag;
    }

    public Set<String> stages(UUID team) {
        Set<String> stages = teams.get(team);
        return stages == null ? Set.of() : Set.copyOf(stages);
    }

    public boolean add(UUID team, String stage) {
        boolean added = teams.computeIfAbsent(team, id -> new HashSet<>()).add(stage);
        if (added) {
            setDirty();
        }
        return added;
    }

    public void remove(UUID team) {
        if (teams.remove(team) != null) {
            setDirty();
        }
    }
}
