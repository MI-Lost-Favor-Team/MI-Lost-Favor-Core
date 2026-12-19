package dev.wp.milfcore.common.feature.advancement;

import dev.wp.milfcore.MILostFavorCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TeamAdvancementData extends SavedData {
    private static final String NAME = MILostFavorCore.MOD_ID + "_team_advancements";

    private final Map<UUID, Map<ResourceLocation, Set<String>>> teams = new HashMap<>();

    public static TeamAdvancementData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TeamAdvancementData::new, TeamAdvancementData::load), NAME);
    }

    private static TeamAdvancementData load(CompoundTag tag, HolderLookup.Provider registries) {
        TeamAdvancementData data = new TeamAdvancementData();
        for (String team : tag.getAllKeys()) {
            CompoundTag advancements = tag.getCompound(team);
            Map<ResourceLocation, Set<String>> loaded = new HashMap<>();
            for (String advancement : advancements.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(advancement);
                if (id == null) {
                    continue;
                }
                Set<String> criteria = new HashSet<>();
                for (Tag criterion : advancements.getList(advancement, Tag.TAG_STRING)) {
                    criteria.add(criterion.getAsString());
                }
                loaded.put(id, criteria);
            }
            data.teams.put(UUID.fromString(team), loaded);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        teams.forEach((team, advancements) -> {
            CompoundTag saved = new CompoundTag();
            advancements.forEach((id, criteria) -> {
                ListTag list = new ListTag();
                criteria.forEach(criterion -> list.add(StringTag.valueOf(criterion)));
                saved.put(id.toString(), list);
            });
            tag.put(team.toString(), saved);
        });
        return tag;
    }

    public Set<String> criteria(UUID team, ResourceLocation advancement) {
        Map<ResourceLocation, Set<String>> advancements = teams.get(team);
        Set<String> criteria = advancements == null ? null : advancements.get(advancement);
        return criteria == null ? Set.of() : Set.copyOf(criteria);
    }

    public boolean add(UUID team, ResourceLocation advancement, String criterion) {
        boolean added = teams.computeIfAbsent(team, id -> new HashMap<>())
                .computeIfAbsent(advancement, id -> new HashSet<>())
                .add(criterion);
        if (added) {
            setDirty();
        }
        return added;
    }

    public boolean remove(UUID team, ResourceLocation advancement, String criterion) {
        Map<ResourceLocation, Set<String>> advancements = teams.get(team);
        Set<String> criteria = advancements == null ? null : advancements.get(advancement);
        if (criteria == null || !criteria.remove(criterion)) {
            return false;
        }
        if (criteria.isEmpty()) {
            advancements.remove(advancement);
        }
        setDirty();
        return true;
    }

    public void remove(UUID team) {
        if (teams.remove(team) != null) {
            setDirty();
        }
    }
}
