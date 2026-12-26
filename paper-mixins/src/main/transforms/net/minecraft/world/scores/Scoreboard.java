package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Scoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Scoreboard/removePlayerTeam(PlayerTeam)/call onTeamRemoved", """
                team.getPlayers().clear(); // Paper - Clear scoreboard team entries on unregister
        """);
        source.replace("Scoreboard/packPlayerTeams()/call map", """
                return this.getPlayerTeams().stream().filter(p -> io.papermc.paper.configuration.GlobalConfiguration.get().scoreboards.saveEmptyScoreboardTeams || !p.getPlayers().isEmpty()).map(PlayerTeam::pack).toList(); // Paper - Don't save empty scoreboard teams to scoreboard.dat
        """);
    }
}
