package dev.wp.milfcore.common.feature.advancement;

import dev.tysontheember.embersteamsandclaims.server.ServerTeams;
import dev.tysontheember.embersteamsandclaims.team.Team;
import dev.tysontheember.embersteamsandclaims.team.TeamListener;
import dev.tysontheember.embersteamsandclaims.team.Teams;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class TeamAdvancements {
    private static final int MIN_SHARED_SIZE = 2;

    private static boolean syncing;

    private TeamAdvancements() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(TeamAdvancements::onProgress);
        NeoForge.EVENT_BUS.addListener(TeamAdvancements::onLogin);
        Teams.listen(new TeamListener() {
            @Override
            public void joined(UUID player, UUID from, UUID to) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                ServerPlayer online = server == null ? null : server.getPlayerList().getPlayer(player);
                if (online != null) {
                    reconcile(online);
                }
            }

            @Override
            public void disbanded(UUID team, Set<UUID> formerMembers) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    TeamAdvancementData.get(server).remove(team);
                }
            }
        });
    }

    public static Component announcement(ServerPlayer player, Component original) {
        if (syncing) {
            return null;
        }
        if (player.isFakePlayer()) {
            return original;
        }
        Team team = ServerTeams.teamOf(player);
        if (team.size() < MIN_SHARED_SIZE
                || !(original.getContents() instanceof TranslatableContents contents)
                || contents.getArgs().length < 2) {
            return original;
        }
        return Component.translatable(contents.getKey(), teamName(player.server, team), contents.getArgs()[1]);
    }

    private static Component teamName(MinecraftServer server, Team team) {
        List<String> names = new ArrayList<>();
        team.memberIds().forEach(id -> {
            String name = ServerTeams.playerName(server, id);
            names.add(name == null ? id.toString() : name);
        });
        names.sort(String.CASE_INSENSITIVE_ORDER);
        MutableComponent members = Component.translatable("message.milfcore.team_advancement.members");
        names.forEach(name -> members.append("\n").append(Component.literal(name)));
        return Component.literal(team.name()).withStyle(Style.EMPTY
                .withColor(team.color() & 0xFFFFFF)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, members)));
    }

    private static void onProgress(AdvancementProgressEvent event) {
        if (syncing || !(event.getEntity() instanceof ServerPlayer player) || player.isFakePlayer()) {
            return;
        }
        Team team = ServerTeams.teamOf(player);
        if (team.size() < MIN_SHARED_SIZE) {
            return;
        }
        AdvancementHolder advancement = event.getAdvancement();
        String criterion = event.getCriterionName();
        TeamAdvancementData data = TeamAdvancementData.get(player.server);
        boolean grant = event.getProgressType() == AdvancementProgressEvent.ProgressType.GRANT;
        if (grant) {
            data.add(team.id(), advancement.id(), criterion);
        } else {
            data.remove(team.id(), advancement.id(), criterion);
        }
        pushToOnline(player, team, advancement, criterion, grant);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.isFakePlayer()) {
            reconcile(player);
        }
    }

    private static void reconcile(ServerPlayer player) {
        Team team = ServerTeams.teamOf(player);
        if (team.size() < MIN_SHARED_SIZE) {
            return;
        }
        TeamAdvancementData data = TeamAdvancementData.get(player.server);
        PlayerAdvancements own = player.getAdvancements();
        for (AdvancementHolder advancement : player.server.getAdvancements().getAllAdvancements()) {
            AdvancementProgress progress = own.getOrStartProgress(advancement);
            for (String criterion : progress.getCompletedCriteria()) {
                if (data.add(team.id(), advancement.id(), criterion)) {
                    pushToOnline(player, team, advancement, criterion, true);
                }
            }
            for (String criterion : data.criteria(team.id(), advancement.id())) {
                apply(player, advancement, criterion, true);
            }
        }
    }

    private static void pushToOnline(ServerPlayer source, Team team, AdvancementHolder advancement, String criterion, boolean grant) {
        for (UUID id : team.memberIds()) {
            ServerPlayer member = id.equals(source.getUUID()) ? null : source.server.getPlayerList().getPlayer(id);
            if (member != null) {
                apply(member, advancement, criterion, grant);
            }
        }
    }

    private static void apply(ServerPlayer player, AdvancementHolder advancement, String criterion, boolean grant) {
        boolean previous = syncing;
        syncing = true;
        try {
            PlayerAdvancements advancements = player.getAdvancements();
            if (grant) {
                advancements.award(advancement, criterion);
            } else {
                advancements.revoke(advancement, criterion);
            }
        } finally {
            syncing = previous;
        }
    }
}
