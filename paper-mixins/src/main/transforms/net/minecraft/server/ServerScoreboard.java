package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerScoreboard/onScoreChanged(ScoreHolder, Objective, Score)/access broadcastAll", "            this.broadcastAll( // CraftBukkit\n");
        source.replace("ServerScoreboard/onPlayerRemoved(ScoreHolder)/call broadcastAll", """
                    this.broadcastAll(new ClientboundResetScorePacket(player.getScoreboardName(), null)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onPlayerScoreRemoved(ScoreHolder, Objective)/call getName", """
                    this.broadcastAll(new ClientboundResetScorePacket(player.getScoreboardName(), objective.getName())); // CraftBukkit
        """);
        source.replace("ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/call broadcastAll [1/2]", """
                        this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/setDisplayObjective(DisplaySlot, Objective)/call broadcastAll [2/2]", """
                        this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/addPlayerToTeam(String, PlayerTeam)/call broadcastAll", """
                    this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, player, ClientboundSetPlayerTeamPacket.Action.ADD)); // CraftBukkit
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
        source.replace("ServerScoreboard/removePlayerFromTeam(String, PlayerTeam)/call broadcastAll", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, player, ClientboundSetPlayerTeamPacket.Action.REMOVE)); // CraftBukkit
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
        source.replace("ServerScoreboard/onObjectiveChanged(Objective)/call broadcastAll", """
                    this.broadcastAll(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_CHANGE)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onTeamAdded(PlayerTeam)/call broadcastAll", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true)); // CraftBukkit
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after ServerScoreboard/onTeamAdded(PlayerTeam)/call setDirty", """
                    if (this == this.server.getScoreboard()) this.server.invalidateConsoleCommandData(); // Paper - Console command view
            """);
        }
        source.replace("ServerScoreboard/onTeamChanged(PlayerTeam)/call broadcastAll", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, false)); // CraftBukkit
        """);
        source.replace("ServerScoreboard/onTeamRemoved(PlayerTeam)/call broadcastAll", """
                this.broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(team)); // CraftBukkit
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after ServerScoreboard/onTeamRemoved(PlayerTeam)/call setDirty", """
                    if (this == this.server.getScoreboard()) this.server.invalidateConsoleCommandData(); // Paper - Console command view
            """);
        }
        source.insert("before ServerScoreboard/startTrackingObjective(Objective)/packet", """
                    if (player.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("before ServerScoreboard/stopTrackingObjective(Objective)/packet", """
                    if (player.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("after ServerScoreboard/updateTeamWaypoints(PlayerTeam)", """
            // CraftBukkit start - Send to players
            private void broadcastAll(Packet<?> packet) {
                for (ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
                    if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() == this) {
                        serverPlayer.connection.send(packet);
                    }
                }
            }
            // CraftBukkit end
        """);
    }
}
