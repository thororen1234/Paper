package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerScoreboard/onScoreChanged(ScoreHolder, Objective, Score)/access server", "after ServerScoreboard/onScoreChanged(ScoreHolder, Objective, Score)/access broadcastAll", """
                    this.broadcastAll( // CraftBukkit
        """);
        source.replace("ServerScoreboard/onPlayerRemoved(ScoreHolder)/null_literal", """
                this.broadcastAll(new ClientboundResetScorePacket(scoreHolder.getScoreboardName(), null)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onPlayerScoreRemoved(ScoreHolder, Objective)/call getName", """
                    this.broadcastAll(new ClientboundResetScorePacket(scoreHolder.getScoreboardName(), objective.getName())); // CraftBukkit
        """);
        source.replace("after ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/int_literal", "tail ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/block [3/7]", """
                        this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective)); // CraftBukkit
        """);
        source.replace("after ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/call contains", "tail ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/block [6/7]", """
                        this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective)); // CraftBukkit
        """);
        source.replace("before ServerScoreboard/addPlayerToTeam(String, PlayerTeam)/access server", "after ServerScoreboard/addPlayerToTeam(String, PlayerTeam)/access ADD", """
                    this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, playerName, ClientboundSetPlayerTeamPacket.Action.ADD)); // CraftBukkit
        """);
        source.insert("before ServerScoreboard/removePlayerFromTeam(String, PlayerTeam)", """
            // Paper start - Multiple Entries with Scoreboards
            public boolean addPlayersToTeam(java.util.Collection<String> players, PlayerTeam team) {
                boolean anyAdded = false;
                for (String playerName : players) {
                    if (super.addPlayerToTeam(playerName, team)) {
                        anyAdded = true;
                    }
                }

                if (anyAdded) {
                    this.broadcastAll(ClientboundSetPlayerTeamPacket.createMultiplePlayerPacket(team, players, ClientboundSetPlayerTeamPacket.Action.ADD));
                    this.setDirty();
                    return true;
                } else {
                    return false;
                }
            }
            // Paper end - Multiple Entries with Scoreboards

        """);
        source.replace("before ServerScoreboard/removePlayerFromTeam(String, PlayerTeam)/access server", "after ServerScoreboard/removePlayerFromTeam(String, PlayerTeam)/access Action", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(playerTeam, username, ClientboundSetPlayerTeamPacket.Action.REMOVE)); // CraftBukkit
        """);
        source.insert("before ServerScoreboard/onObjectiveAdded(Objective)", """
            // Paper start - Multiple Entries with Scoreboards
            public void removePlayersFromTeam(java.util.Collection<String> players, PlayerTeam team) {
                for (String playerName : players) {
                    super.removePlayerFromTeam(playerName, team);
                }

                this.broadcastAll(ClientboundSetPlayerTeamPacket.createMultiplePlayerPacket(team, players, ClientboundSetPlayerTeamPacket.Action.REMOVE));
                this.setDirty();
            }
            // Paper end - Multiple Entries with Scoreboards

        """);
        source.replace("ServerScoreboard/onObjectiveChanged(Objective)/int_literal", """
                    this.broadcastAll(new ClientboundSetObjectivePacket(objective, 2)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onTeamAdded(PlayerTeam)/access server", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(playerTeam, true)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onTeamChanged(PlayerTeam)/access server", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(playerTeam, false)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onTeamRemoved(PlayerTeam)/access server", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(playerTeam)); // CraftBukkit
        """);
        source.insert("before ServerScoreboard/startTrackingObjective(Objective)/packet", """
                    if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("before ServerScoreboard/stopTrackingObjective(Objective)/packet", """
                    if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("before ServerScoreboard/Method", """
            // CraftBukkit start - Send to players
            private void broadcastAll(Packet<?> packet) {
                for (ServerPlayer serverPlayer : this.server.getPlayerList().players) {
                    if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() == this) {
                        serverPlayer.connection.send(packet);
                    }
                }
            }
            // CraftBukkit end

        """);
    }
}
