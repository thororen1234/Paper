package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        //? if >= 1.21.3 {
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
        //?} else {
        /*source.insert("after ServerScoreboard/removePlayerFromTeam(String, PlayerTeam)", """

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
        *///?}
    }
}
