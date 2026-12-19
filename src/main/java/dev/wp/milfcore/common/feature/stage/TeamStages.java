package dev.wp.milfcore.common.feature.stage;

import com.alessandro.astages.api.event.player.AllStagesAddedPlayerEvent;
import com.alessandro.astages.api.event.player.StageAddedPlayerEvent;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.util.APlayerUtils;
import com.alessandro.astages.api.util.AStagesUtils;
import com.alessandro.astages.engine.AStageManager;
import dev.tysontheember.embersteamsandclaims.server.ServerTeams;
import dev.tysontheember.embersteamsandclaims.team.Team;
import dev.tysontheember.embersteamsandclaims.team.TeamListener;
import dev.tysontheember.embersteamsandclaims.team.Teams;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class TeamStages {
    private static final int MIN_SHARED_SIZE = 2;

    private static boolean syncing;

    private TeamStages() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(TeamStages::onStageAdded);
        NeoForge.EVENT_BUS.addListener(TeamStages::onStagesAdded);
        NeoForge.EVENT_BUS.addListener(TeamStages::onLogin);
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
                    TeamStageData.get(server).remove(team);
                }
            }
        });
    }

    private static void onStageAdded(StageAddedPlayerEvent event) {
        share(event.getPlayer(), Set.of(event.getStage()));
    }

    private static void onStagesAdded(AllStagesAddedPlayerEvent event) {
        share(event.getPlayer(), event.getStages());
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && APlayerUtils.isRealPlayer(player)) {
            reconcile(player);
        }
    }

    private static void share(Player source, Set<String> stages) {
        if (syncing || !(source instanceof ServerPlayer player) || !APlayerUtils.isRealPlayer(player)) {
            return;
        }
        Team team = ServerTeams.teamOf(player);
        if (team.size() < MIN_SHARED_SIZE) {
            return;
        }
        Set<String> shared = permanent(stages);
        TeamStageData data = TeamStageData.get(player.server);
        shared.forEach(stage -> data.add(team.id(), stage));
        pushToOnline(player, team, shared);
    }

    private static void reconcile(ServerPlayer player) {
        Team team = ServerTeams.teamOf(player);
        if (team.size() < MIN_SHARED_SIZE) {
            return;
        }
        TeamStageData data = TeamStageData.get(player.server);
        for (UUID member : team.memberIds()) {
            for (String stage : permanent(AStagesUtils.getStages(AHolder.player(member)))) {
                data.add(team.id(), stage);
            }
        }
        Set<String> missing = new HashSet<>(data.stages(team.id()));
        missing.removeAll(AStagesUtils.getStages(AHolder.player(player)));
        apply(player, missing);
        pushToOnline(player, team, data.stages(team.id()));
    }

    private static void pushToOnline(ServerPlayer source, Team team, Set<String> stages) {
        for (UUID id : team.memberIds()) {
            ServerPlayer member = id.equals(source.getUUID()) ? null : source.server.getPlayerList().getPlayer(id);
            if (member != null) {
                Set<String> missing = new HashSet<>(stages);
                missing.removeAll(AStagesUtils.getStages(AHolder.player(member)));
                apply(member, missing);
            }
        }
    }

    private static void apply(ServerPlayer player, Set<String> stages) {
        if (stages.isEmpty()) {
            return;
        }
        boolean previous = syncing;
        syncing = true;
        try {
            AStagesUtils.addStages(AHolder.player(player), stages, false, false, false);
        } finally {
            syncing = previous;
        }
    }

    private static Set<String> permanent(Set<String> stages) {
        Set<String> result = new HashSet<>(stages);
        AStageManager.TEMPORARY_INSTANCE.getStages(stages).forEach(stage -> result.remove(stage.getStage()));
        return result;
    }
}
